package com.ararahq.arara.sdk.services;

import com.ararahq.arara.sdk.exceptions.AraraApiException;
import com.ararahq.arara.sdk.models.MediaUploadResponse;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MediaService against fake API")
class MediaServiceTest extends FakeApi {

    @Test
    @DisplayName("should upload the file as multipart with its content type")
    void shouldUpload() throws Exception {
        respond(200, "{\"url\":\"https://x.test/s\",\"directUrl\":\"https://x.test/d\"}");

        MediaUploadResponse media = arara.getMedia().upload(
                "%PDF-1".getBytes(StandardCharsets.UTF_8), "nota.pdf", "application/pdf");

        RecordedRequest request = take("POST", "/v1/media/upload");
        assertTrue(request.getHeader("Content-Type").startsWith("multipart/form-data; boundary="));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("name=\"file\"; filename=\"nota.pdf\""));
        assertTrue(body.contains("Content-Type: application/pdf"));
        assertTrue(body.contains("%PDF-1"));
        assertEquals("https://x.test/s", media.getUrl());
        assertEquals("https://x.test/d", media.getDirectUrl());
    }

    @Test
    @DisplayName("should keep the API refusal message")
    void shouldSurfaceRefusal() {
        respond(400, "{\"error\":\"Tipo de arquivo nao suportado\"}");

        AraraApiException error = assertThrows(AraraApiException.class,
                () -> arara.getMedia().upload(new byte[] {1}, "a.bin", "application/x-bin"));

        assertEquals("Tipo de arquivo nao suportado", error.getMessage());
    }
}
