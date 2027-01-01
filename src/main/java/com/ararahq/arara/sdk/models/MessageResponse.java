package com.ararahq.arara.sdk.models;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;
import java.math.BigDecimal;

/**
 * Represents the status and metadata of a sent message.
 */
@Value
@Builder
@Jacksonized
public class MessageResponse {
    String id;
    String status;
    String mode;
    String sender;
    String receiver;
    String body;
    /** Cost of the message; null when not billed yet. */
    BigDecimal cost;
    /** Rejection or failure reason, when present. */
    String reason;
    /** WHATSAPP, SMS or EMAIL. */
    String channel;
    /** Error code of the provider, when the send failed there. */
    String providerErrorCode;
    /** Null while the message is only queued or held. */
    Times times;

    /** Instants of the message; each is null until it happens. */
    @Value
    @Builder
    @Jacksonized
    public static class Times {
        Instant createdAt;
        Instant sentAt;
        Instant deliveredAt;
        Instant readAt;
        Instant failedAt;
        Instant receivedAt;
    }
}
