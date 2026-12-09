package com.gdg.textalk.domain.ai.dto;

// STT 요청: 프론트가 녹음 오디오를 base64 로 인코딩해서 보냄
public record TranscribeRequest(
        String base64Audio,
        String mimeType    // 예: "audio/webm", "audio/mp3"
) {}
