package com.gdg.textalk.domain.learning.dto;

public record TranscribeRequest(
        String base64Audio,
        String mimeType
) {}
