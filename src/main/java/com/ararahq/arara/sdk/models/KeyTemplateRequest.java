package com.ararahq.arara.sdk.models;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * Send made with an API key that already has a number and a template bound to it.
 */
@Value
@Builder
@Jacksonized
public class KeyTemplateRequest {
    /** Recipient in E.164, e.g. +5511999998888. */
    String phone;
    /** Used as the only variable when {@code variables} is not given. */
    String name;
    List<String> variables;
}
