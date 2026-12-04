package com.itmonitoring.monitoring.syslog;

import org.junit.jupiter.api.Test;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.atLeast;

class UdpSyslogReceiverTest {

    @Test
    void continuesReceivingAfterAHandlerFailure() throws Exception {
        int port;
        try (DatagramSocket probe = new DatagramSocket(0)) {
            port = probe.getLocalPort();
        }

        SyslogMessageHandler handler = mock(SyslogMessageHandler.class);
        AtomicInteger calls = new AtomicInteger();
        CountDownLatch processedAfterFailure = new CountDownLatch(1);
        doAnswer(invocation -> {
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException("simulated per-message failure");
            }
            processedAfterFailure.countDown();
            return null;
        }).when(handler).handle(anyString(), anyString());

        UdpSyslogReceiver receiver = new UdpSyslogReceiver(true, port, handler);
        receiver.start();
        try (DatagramSocket sender = new DatagramSocket()) {
            InetSocketAddress destination = new InetSocketAddress(InetAddress.getLoopbackAddress(), port);
            byte[] bytes = "<13>Dec  1 12:00:00 Router-01 sshd: test".getBytes(StandardCharsets.UTF_8);
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            while (calls.get() == 0 && System.nanoTime() < deadline) {
                sender.send(new DatagramPacket(bytes, bytes.length, destination));
                Thread.sleep(50);
            }
            assertTrue(calls.get() > 0, "receiver did not process the first datagram");

            sender.send(new DatagramPacket(bytes, bytes.length, destination));
            assertTrue(processedAfterFailure.await(3, TimeUnit.SECONDS),
                    "receiver stopped after the first message handler failure");
            verify(handler, atLeast(2)).handle(anyString(), anyString());
        } finally {
            receiver.stop();
        }
    }
}
