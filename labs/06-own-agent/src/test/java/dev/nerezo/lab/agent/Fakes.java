package dev.nerezo.lab.agent;

import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Test doubles: a scripted model that replays prepared replies and records every request. */
final class Fakes {

    private Fakes() {
    }

    /** A model that returns the given replies in order and keeps the requests it received. */
    static final class ScriptedModel implements ModelClient {
        final Deque<Message> replies;
        final List<MessageCreateParams> requests = new ArrayList<>();

        ScriptedModel(Message... replies) {
            this.replies = new ArrayDeque<>(List.of(replies));
        }

        @Override
        public Message create(MessageCreateParams params) {
            requests.add(params);
            if (replies.isEmpty()) {
                throw new IllegalStateException("the script has no more replies");
            }
            return replies.removeFirst();
        }
    }

    /** A reply that asks to call one tool. */
    static Message toolCall(String id, String tool, Map<String, Object> input) {
        return message("tool_use", Map.of("type", "tool_use", "id", id, "name", tool, "input", input));
    }

    /** A final reply with text. */
    static Message answer(String text) {
        return message("end_turn", Map.of("type", "text", "text", text));
    }

    /** Builds a reply from the same JSON shape the API sends, so the test reads like the wire format. */
    private static Message message(String stopReason, Map<String, Object> block) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("id", "msg_test");
        json.put("type", "message");
        json.put("role", "assistant");
        json.put("model", "claude-opus-5-6");
        json.put("content", List.of(block));
        json.put("stop_reason", stopReason);
        json.put("usage", Map.of("input_tokens", 10, "output_tokens", 5));
        return JsonValue.from(json).convert(Message.class);
    }
}
