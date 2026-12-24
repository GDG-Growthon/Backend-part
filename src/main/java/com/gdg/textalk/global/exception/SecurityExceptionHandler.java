package com.gdg.textalk.global.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class SecurityExceptionHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void handleUnauthorized(
            HttpServletResponse response
    ) throws IOException {

        response.setHeader("WWW-Authenticate", "Bearer");

        writeErrorResponse(
                response,
                ErrorCode.UNAUTHORIZED
        );
    }

    public void handleAccessDenied(
            HttpServletResponse response
    ) throws IOException {

        writeErrorResponse(
                response,
                ErrorCode.ACCESS_DENIED
        );
    }

    private void writeErrorResponse(
            HttpServletResponse response,
            ErrorCode errorCode
    ) throws IOException {

        response.setStatus(errorCode.getStatus().value());

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        ErrorResponse errorResponse =
                ErrorResponse.from(errorCode);

        objectMapper.writeValue(
                response.getWriter(),
                errorResponse
        );
    }
}
