package com.gdg.textalk.global.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

public final class FrontendAuthorizationRequests implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
    private static final String LOCAL = FrontendAuthorizationRequests.class.getName() + ".local";
    private final HttpSessionOAuth2AuthorizationRequestRepository delegate =
            new HttpSessionOAuth2AuthorizationRequestRepository();

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        return delegate.loadAuthorizationRequest(request);
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest value,
            HttpServletRequest request, HttpServletResponse response) {
        if (value != null && "local".equals(request.getParameter("client"))) {
            value = OAuth2AuthorizationRequest.from(value)
                    .attributes(attrs -> attrs.put(LOCAL, Boolean.TRUE)).build();
        }
        delegate.saveAuthorizationRequest(value, request, response);
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(
            HttpServletRequest request, HttpServletResponse response) {
        OAuth2AuthorizationRequest saved = delegate.removeAuthorizationRequest(request, response);
        if (saved != null && Boolean.TRUE.equals(saved.getAttribute(LOCAL))) {
            request.setAttribute(LOCAL, Boolean.TRUE);
        }
        return saved;
    }

    static String callback(HttpServletRequest request, String production) {
        return Boolean.TRUE.equals(request.getAttribute(LOCAL))
                ? "http://localhost:5173/oauth/callback" : production;
    }
}
