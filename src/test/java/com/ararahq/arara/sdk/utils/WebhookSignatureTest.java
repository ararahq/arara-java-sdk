package com.ararahq.arara.sdk.utils;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookSignatureTest {
    private static final String SECRET = "whsec_test_0123456789abcdefghijklmnopqrstuvwxyzABCDE";
    private static final String TIMESTAMP = "1767225600";
    private static final byte[] BODY = ("{\"event\":\"webhook.test\",\"apiVersion\":\"2026-05-13\",\"data\":{\"test\":true},"
            + "\"timestamp\":\"2026-01-01T00:00:00Z\",\"organizationId\":\"00000000-0000-0000-0000-000000000001\"}")
            .getBytes(StandardCharsets.UTF_8);
    private static final String SIGNATURE = "sha256=a3a88f2af4a4be4858ab9f1adde72cbbfd69bc5adfe10615eef32cb475dc5589";
    private static final Instant SENT_AT = Instant.ofEpochSecond(1767225600L);
    private static final Duration TOLERANCE = WebhookSignature.DEFAULT_TOLERANCE;

    private static boolean verify(byte[] body, String signature, String timestamp, String secret, Instant now) {
        return WebhookSignature.verify(body, signature, timestamp, secret, TOLERANCE, now);
    }

    @Test
    void shouldAcceptThePublishedTestVector() {
        assertTrue(verify(BODY, SIGNATURE, TIMESTAMP, SECRET, SENT_AT));
        assertTrue(verify(BODY, SIGNATURE, TIMESTAMP, SECRET, SENT_AT.plus(TOLERANCE)));
    }

    @Test
    void shouldRejectAnythingThatDoesNotMatch() {
        assertFalse(verify("{}".getBytes(StandardCharsets.UTF_8), SIGNATURE, TIMESTAMP, SECRET, SENT_AT));
        assertFalse(verify(BODY, SIGNATURE, TIMESTAMP, "whsec_other", SENT_AT));
        assertFalse(verify(BODY, SIGNATURE, "1767225601", SECRET, SENT_AT));
        assertFalse(verify(BODY, SIGNATURE.substring("sha256=".length()) + "0", TIMESTAMP, SECRET, SENT_AT));
    }

    @Test
    void shouldRejectOutsideTheToleranceWindow() {
        assertFalse(verify(BODY, SIGNATURE, TIMESTAMP, SECRET, SENT_AT.plus(TOLERANCE).plusSeconds(1)));
        assertFalse(verify(BODY, SIGNATURE, TIMESTAMP, SECRET, SENT_AT.minus(TOLERANCE).minusSeconds(1)));
        assertFalse(WebhookSignature.verify(BODY, SIGNATURE, TIMESTAMP, SECRET));
    }

    @Test
    void shouldRejectMissingOrMalformedInput() {
        assertFalse(verify(null, SIGNATURE, TIMESTAMP, SECRET, SENT_AT));
        assertFalse(verify(BODY, null, TIMESTAMP, SECRET, SENT_AT));
        assertFalse(verify(BODY, SIGNATURE, null, SECRET, SENT_AT));
        assertFalse(verify(BODY, SIGNATURE, "abc", SECRET, SENT_AT));
        assertFalse(verify(BODY, SIGNATURE, TIMESTAMP, "", SENT_AT));
    }
}
