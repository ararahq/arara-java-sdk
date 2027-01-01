package com.ararahq.arara.sdk.models;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/**
 * Public addresses of an uploaded file.
 */
@Value
@Builder
@Jacksonized
public class MediaUploadResponse {
    /** Short link, ready to use as {@code mediaUrl}. */
    String url;
    String directUrl;
}
