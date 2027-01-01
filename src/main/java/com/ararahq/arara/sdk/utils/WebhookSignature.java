package com.ararahq.arara.sdk.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Verifies the signature of Arara webhook deliveries: {@code X-Arara-Signature: sha256=<hex>} is the
 * HMAC-SHA256 of {@code "<X-Arara-Timestamp>.<raw body>"} with the webhook secret.
 */
public final class WebhookSignature {
    /** Replay window suggested by the API. */
    public static final Duration DEFAULT_TOLERANCE = Duration.ofMinutes(5);

    private static final String ALGORITHM = "HmacSHA256";
    private static final String PREFIX = "sha256=";
    private static final Pattern EPOCH_SECONDS = Pattern.compile("\\d{1,12}");

    private WebhookSignature() {
    }

    /**
     * Verifies a delivery with the default tolerance. Call it before parsing the body.
     *
     * @param rawBody         Request body exactly as received; re-serialized JSON does not match.
     * @param signatureHeader Value of {@code X-Arara-Signature}.
     * @param timestampHeader Value of {@code X-Arara-Timestamp} (unix seconds).
     * @param secret          Webhook secret as shown in the panel, including {@code whsec_}.
     * @return true only when the signature matches and the timestamp is within the tolerance.
     */
    public static boolean verify(byte[] rawBody, String signatureHeader, String timestampHeader, String secret) {
        return verify(rawBody, signatureHeader, timestampHeader, secret, DEFAULT_TOLERANCE, Instant.now());
    }

    static boolean verify(byte[] rawBody, String signatureHeader, String timestampHeader, String secret,
                          Duration tolerance, Instant now) {
        if (rawBody == null || signatureHeader == null || timestampHeader == null
                || secret == null || secret.isEmpty() || !EPOCH_SECONDS.matcher(timestampHeader).matches()) {
            return false;
        }
        Duration age = Duration.between(Instant.ofEpochSecond(Long.parseLong(timestampHeader)), now).abs();
        if (age.compareTo(tolerance) > 0) {
            return false;
        }
        String expected = PREFIX + HexFormat.of().formatHex(hmac(secret, timestampHeader, rawBody));
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                signatureHeader.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] hmac(String secret, String timestamp, byte[] body) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM));
            mac.update((timestamp + ".").getBytes(StandardCharsets.UTF_8));
            return mac.doFinal(body);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(ALGORITHM + " is not available", e);
        }
    }
}
