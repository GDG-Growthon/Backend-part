package com.gdg.textalk.domain.ai.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

public class GeminiDto {


    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Request(
            SystemInstruction system_instruction,
            List<Content> contents,
            GenerationConfig generationConfig
    ) {}

    public record SystemInstruction(List<Part> parts) {
        public static SystemInstruction of(String text) {
            return new SystemInstruction(List.of(new Part(text)));
        }
    }

    public record Content(String role, List<Part> parts) {
        public static Content userText(String text) {
            return new Content("user", List.of(new Part(text)));
        }
    }

    public record Part(String text) {}

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record GenerationConfig(
            String responseMimeType,
            Map<String, Object> responseSchema
    ) {}


    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Response(List<Candidate> candidates) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Candidate(ContentOut content) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ContentOut(List<Part> parts) {}
}
