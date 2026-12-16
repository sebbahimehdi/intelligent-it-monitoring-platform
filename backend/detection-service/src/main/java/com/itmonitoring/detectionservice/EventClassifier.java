package com.itmonitoring.detectionservice;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class EventClassifier {

    private record Rule(Pattern pattern, String event, String severity) {}

    private static final List<Rule> RULES = List.of(
            new Rule(Pattern.compile("(?i)(interface|line protocol).*changed state to up"), "INTERFACE_UP", "INFO"),
            new Rule(Pattern.compile("(?i)(interface|line protocol).*changed state to (administratively )?down"), "INTERFACE_DOWN", null),
            new Rule(Pattern.compile("(?i)err-?disable"), "PORT_DOWN", null),
            new Rule(Pattern.compile("(?i)flap"), "LINK_FLAP", null),
            new Rule(Pattern.compile("(?i)(login failed|authentication fail|failed password|invalid user)"), "AUTH_FAILURE", null),
            new Rule(Pattern.compile("(?i)(cpuhog|cpu.*(high|threshold|exceed))"), "HIGH_CPU", null)
    );

    public NetworkEvent classify(NetworkEvent ev) {
        if (!"SYSLOG_MESSAGE".equals(ev.event()) || ev.message() == null) {
            return ev;
        }
        for (Rule rule : RULES) {
            if (rule.pattern().matcher(ev.message()).find()) {
                String severity = rule.severity() == null ? ev.severity() : rule.severity();
                return new NetworkEvent(ev.device(), rule.event(), severity,
                        ev.eventId(), ev.timestamp(), ev.source(), ev.message());
            }
        }
        return ev;
    }
}