package com.gdg.textalk.global.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.oauth2.redirect-uri}")
    private String redirectUri;

    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            org.springframework.security.core.AuthenticationException exception) throws IOException {
        boolean denied = exception instanceof org.springframework.security.oauth2.core.OAuth2AuthenticationException oauth
                && "access_denied".equals(oauth.getError().getErrorCode());
        String target = UriComponentsBuilder
                .fromUriString(FrontendAuthorizationRequests.callback(request, redirectUri))
                .replaceQuery(null).fragment(null)
                .queryParam("error", denied ? "access_denied" : "oauth_failed")
                .build().toUriString();
        getRedirectStrategy().sendRedirect(request, response, target);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        Long userId = ((Number) oAuth2User.getAttributes().get("userId")).longValue();

        String token = jwtTokenProvider.createToken(userId);

        String targetUrl = UriComponentsBuilder.fromUriString(FrontendAuthorizationRequests.callback(request, redirectUri))
                .queryParam("token", token)
                .encode(StandardCharsets.UTF_8)
                .build()
                .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
