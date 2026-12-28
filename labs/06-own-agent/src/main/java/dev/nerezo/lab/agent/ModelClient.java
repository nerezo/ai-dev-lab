package dev.nerezo.lab.agent;

import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;

/** One call to the model. A seam so tests can replace the API with a script. */
@FunctionalInterface
public interface ModelClient {

    /**
     * Sends the whole conversation so far and returns the model's next message.
     *
     * @param params the request
     * @return the model's reply
     */
    Message create(MessageCreateParams params);
}
