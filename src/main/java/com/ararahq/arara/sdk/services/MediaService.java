package com.ararahq.arara.sdk.services;

import com.ararahq.arara.sdk.http.AraraHttpClient;
import com.ararahq.arara.sdk.models.MediaUploadResponse;
import com.ararahq.arara.sdk.utils.ValidationUtils;

/**
 * Uploads files to be sent as message media.
 */
public class MediaService {
    private final AraraHttpClient httpClient;

    public MediaService(AraraHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * Uploads a file. POST /v1/media/upload
     * Limits: image 5 MB; audio and video 16 MB; PDF, Office, txt and csv 100 MB.
     *
     * @param content     File bytes.
     * @param filename    File name.
     * @param contentType MIME type of the file, e.g. {@code application/pdf}.
     */
    public MediaUploadResponse upload(byte[] content, String filename, String contentType) {
        ValidationUtils.checkNotNull(content, "content");
        ValidationUtils.checkNotNull(filename, "filename");
        ValidationUtils.checkNotNull(contentType, "contentType");
        return httpClient.upload("/v1/media/upload", "file", content, filename, contentType,
                MediaUploadResponse.class);
    }
}
