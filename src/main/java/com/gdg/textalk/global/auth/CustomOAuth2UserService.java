package com.gdg.textalk.global.auth;

import com.gdg.textalk.domain.user.domain.User;
import com.gdg.textalk.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();

        String email = (String) attributes.get("email");
        String name = (String) attributes.get("name");
        String picture = (String) attributes.get("picture");

        User user = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User created = new User(email, name, picture);
                    created.requireTerms();
                    return userRepository.save(created);
                });

        return new DefaultOAuth2User(
                List.of(() -> "ROLE_USER"),
                Map.of(
                        "userId", user.getId(),
                        "email", email,
                        "name", name == null ? "" : name),
                "email");
    }
}
