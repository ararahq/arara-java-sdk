package com.ararahq.arara.sdk.models;

import java.util.Map;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;
import java.time.Instant;
import java.util.List;

/**
 * Payload for sending a message by WhatsApp, SMS or e-mail.
 * Send exactly one content: templateName, body (or html), interactive, location or reaction.
 */
@Value
@Builder
@Jacksonized
public class SendMessageRequest {
    /** The recipient's number (e.g., "whatsapp:+5511999998888"), or the address on the e-mail channel */
    String receiver;

    /** "whatsapp" (default), "sms" or "email". SMS and e-mail only take body (e-mail also subject and html). */
    String channel;

    /** E-mail subject */
    String subject;

    /** E-mail HTML content, instead of body */
    String html;

    /** E-mail reply-to address */
    String replyToEmail;

    /** Optional sender number */
    String sender;

    /** Name of the pre-approved template in Meta */
    String templateName;

    /**
     * Template variables. Accepts "variables" or "templateVariables" in
     * deserialization
     */
    @JsonAlias({ "variables", "templateVariables" })
    List<String> templateVariables;

    /** Free text (used if templateName is null) */
    String body;

    /** Buttons, list, flow or charge card; see the API docs for the shape of each "type". */
    Map<String, Object> interactive;

    Location location;

    Reaction reaction;

    /** Order details of an order template */
    Map<String, Object> charge;

    /** Id (ara_msg_...) of the message being answered */
    String replyTo;

    /** Date/time for scheduling (templates only) */
    @JsonProperty("scheduled_at")
    Instant scheduledAt;

    /** Sending mode (e.g., "LIVE", "TEST") */
    String mode;

    /** Optional parameter for Smart Links */
    String smartLinkParam;

    /** Optional URL for Smart Links */
    String smartLinkUrl;

    /** Public URL of a file (see the media upload). On free text, body is the caption. */
    @JsonProperty("media_url")
    String mediaUrl;

    /** A location message. */
    @Value
    @Builder
    @Jacksonized
    public static class Location {
        double latitude;
        double longitude;
        String name;
        String address;
    }

    /** A reaction to an earlier message of the account. */
    @Value
    @Builder
    @Jacksonized
    public static class Reaction {
        String emoji;
        String messageId;
    }
}
