package com.itmonitoring.monitoring.syslog;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

@Component
public class UdpSyslogReceiver {

    private static final Logger log = LoggerFactory.getLogger(UdpSyslogReceiver.class);
    private static final int MAX_UDP_PAYLOAD = 65_507;
    private static final long RETRY_DELAY_MILLIS = 3_000;

    private final boolean enabled;
    private final int port;
    private final SyslogMessageHandler handler;
    private volatile boolean running;
    private volatile DatagramSocket socket;
    private Thread receiverThread;

    public UdpSyslogReceiver(
            @Value("${monitoring.syslog.enabled:false}") boolean enabled,
            @Value("${monitoring.syslog.port:5140}") int port,
            SyslogMessageHandler handler
    ) {
        this.enabled = enabled;
        this.port = port;
        this.handler = handler;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void start() {
        if (!enabled) {
            log.info("UDP Syslog receiver is disabled");
            return;
        }
        if (port < 1 || port > 65_535) {
            log.error("UDP Syslog receiver is disabled because port {} is outside 1-65535", port);
            return;
        }
        if (receiverThread != null) {
            return;
        }

        running = true;
        receiverThread = new Thread(this::receiveLoop, "udp-syslog-receiver");
        receiverThread.setDaemon(true);
        receiverThread.start();
    }

    @PreDestroy
    public synchronized void stop() {
        running = false;
        DatagramSocket activeSocket = socket;
        if (activeSocket != null) {
            activeSocket.close();
        }
        if (receiverThread != null) {
            receiverThread.interrupt();
            receiverThread = null;
        }
    }

    private void receiveLoop() {
        while (running) {
            try (DatagramSocket receiver = new DatagramSocket(null)) {
                receiver.bind(new InetSocketAddress(port));
                socket = receiver;
                log.info("UDP Syslog receiver listening on port {}", port);

                byte[] buffer = new byte[MAX_UDP_PAYLOAD];
                while (running) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    receiver.receive(packet);
                    String rawMessage = new String(packet.getData(), packet.getOffset(), packet.getLength(),
                            StandardCharsets.UTF_8).strip();
                    String sourceIp = packet.getAddress().getHostAddress();
                    try {
                        handler.handle(rawMessage, sourceIp);
                    } catch (RuntimeException exception) {
                        log.error("Failed to process Syslog datagram from {}; receiver will continue", sourceIp, exception);
                    }
                }
            } catch (SocketException exception) {
                if (running) {
                    log.error("Could not keep UDP Syslog socket on port {}; retrying", port, exception);
                }
            } catch (IOException exception) {
                if (running) {
                    log.warn("UDP Syslog receive failed on port {}; retrying", port, exception);
                }
            } finally {
                socket = null;
            }

            if (running && !pauseBeforeRetry()) {
                return;
            }
        }
    }

    private boolean pauseBeforeRetry() {
        try {
            Thread.sleep(RETRY_DELAY_MILLIS);
            return running;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
