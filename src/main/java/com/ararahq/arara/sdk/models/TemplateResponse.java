package com.ararahq.arara.sdk.models;

import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Complete details of a WhatsApp template.
 */
@Value
@Builder
@Jacksonized
public class TemplateResponse {
    UUID id;
    String name;
    String formattedName;
    String category;
    String originalCategory;
    String language;
    String providerName;
    String providerTemplateId;
    String providerStatus;
    String rejectionReason;

    /** False when no number of the account can send it; see unavailableReason. */
    boolean availableForSending;
    String unavailableReason;
    UUID wabaId;
    /** Numbers this template can be sent from. */
    List<Number> numbers;
    String bodyPreview;
    JsonNode structureJson;

    Map<String, Object> usageGuide;
    Map<String, String> variablesSchema;

    Instant createdAt;
    Instant updatedAt;

    /** A number the template can be sent from. */
    @Value
    @Builder
    @Jacksonized
    public static class Number {
        UUID id;
        String phoneNumber;
        String label;
        boolean isDefault;
    }
}
