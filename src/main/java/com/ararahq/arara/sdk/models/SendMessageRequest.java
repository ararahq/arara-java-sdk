package com.ararahq.arara.sdk.models;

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

    /** Date/time for scheduling */
    @JsonProperty("scheduled_at")
    Instant scheduledAt;

    /** Sending mode (e.g., "LIVE", "TEST") */
    String mode;

    /** Optional parameter for Smart Links */
    String smartLinkParam;

    /** Optional URL for Smart Links */
    String smartLinkUrl;

    /**
     * @deprecated Use 'templateVariables' array positionally (header in first position)
     */
    @Deprecated
    @JsonProperty("media_url")
    String mediaUrl;
}
