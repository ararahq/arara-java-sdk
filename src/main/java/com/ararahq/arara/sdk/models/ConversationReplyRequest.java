package com.ararahq.arara.sdk.models;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;
import java.util.UUID;

/**
 * Payload for replying inside an open conversation window: body, mediaUrl or both.
 */
@Value
@Builder
@Jacksonized
public class ConversationReplyRequest {
    UUID conversationId;
    String body;
    String mediaUrl;
}
