package com.itmonitoring.aiagentservice;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Component
public class AgentService {

    private static final Logger log = LoggerFactory.getLogger(AgentService.class);

    public record ModelAnswer(String diagnosis, String action, Double confidence) {}

    private final OllamaClient ollama;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public AgentService(OllamaClient ollama) {
        this.ollama = ollama;
    }

    private static final Pattern IP = Pattern.compile("\\b\\d{1,3}(\\.\\d{1,3}){3}\\b");

    public Decision decide(Incident incident) {
        String raw = ollama.ask(buildPrompt(incident));
        ActionType action = ActionType.NONE;
        String diagnosis = "No usable answer from the model";
        Double confidence = null;
        if (raw != null) {
            try {
                ModelAnswer answer = mapper.readValue(extractJson(raw), ModelAnswer.class);
                ActionType proposed = ActionType.fromModel(answer.action());
                action = EventPolicy.isAllowed(incident.event(), proposed) ? proposed : ActionType.NONE;
                if (answer.confidence() != null && Double.isFinite(answer.confidence())
                        && answer.confidence() >= 0.0 && answer.confidence() <= 1.0) {
                    confidence = answer.confidence();
                }
                diagnosis = answer.diagnosis() == null ? "" : answer.diagnosis();
                if (!grounded(diagnosis, incident)) {
                    diagnosis = incident.event() + " on " + incident.device() + " (model text discarded)";
                }
            } catch (RuntimeException e) {
                log.warn("Model answer was not valid JSON: {}", raw);
            }
        }
        String status = switch (action.risk()) {
            case NONE -> "NO_ACTION";
            case LOW -> "AUTO_APPROVED";
            case HIGH -> "PENDING_APPROVAL";
        };
        return new Decision(incident.id(), incident.device(), incident.event(), diagnosis, action, status, confidence);
    }

    private static String extractJson(String raw) {
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        return (start >= 0 && end > start) ? raw.substring(start, end + 1) : raw;
    }

    private static boolean grounded(String text, Incident incident) {
        String source = incident.toString();
        Matcher m = IP.matcher(text);
        while (m.find()) {
            if (!source.contains(m.group())) {
                return false;
            }
        }
        return true;
    }

    private String buildPrompt(Incident incident) {
        return """
                You are an IT operations assistant. Choose exactly one action using these rules. \
                BLOCK_IP: repeated failed logins or suspicious traffic from one address. \
                RESET_PORT: a single switch or router port is down. \
                RESTART_INTERFACE: an interface is down or flapping. \
                ISOLATE_DEVICE: only if the device itself is compromised or is spreading an attack. \
                NONE: the event is unknown, unclear, or not covered by the rules above. \
                Reply with JSON only: {"diagnosis":"short text","action":"BLOCK_IP or RESET_PORT or RESTART_INTERFACE or ISOLATE_DEVICE or NONE","confidence":0.0}. \
                Incident: \
                """ + mapper.writeValueAsString(incident);
    }
}
