package com.bytebusters.bytebusters_backend.user.infrastructure.security;

import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private static final String GITHUB_EMAILS_URL = "https://api.github.com/user/emails";

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = delegate.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId();

        OAuth2UserProfile profile = switch (registrationId) {
            case "google" -> buildGoogleProfile(oAuth2User);
            case "github" -> buildGithubProfile(oAuth2User, userRequest.getAccessToken().getTokenValue());
            default -> throw new OAuth2AuthenticationException(
                    new OAuth2Error("unsupported_provider"),
                    "Proveedor OAuth2 no soportado: " + registrationId
            );
        };

        Map<String, Object> attributes = new HashMap<>(oAuth2User.getAttributes());
        attributes.put("appAuthProvider", profile.authProvider().name());
        attributes.put("appProviderUserId", profile.providerUserId());
        attributes.put("appEmail", profile.email());
        attributes.put("appFirstName", profile.firstName());
        attributes.put("appLastName", profile.lastName());

        return new DefaultOAuth2User(oAuth2User.getAuthorities(), attributes, "appEmail");
    }

    private OAuth2UserProfile buildGoogleProfile(OAuth2User oAuth2User) {
        return new OAuth2UserProfile(
                AuthProvider.GOOGLE,
                getRequiredAttribute(oAuth2User, "sub", "Google"),
                getRequiredAttribute(oAuth2User, "email", "Google"),
                stringAttribute(oAuth2User, "given_name"),
                stringAttribute(oAuth2User, "family_name")
        );
    }

    private OAuth2UserProfile buildGithubProfile(OAuth2User oAuth2User, String accessToken) {
        String providerUserId = String.valueOf(getRequiredRawAttribute(oAuth2User, "id", "GitHub"));
        String email = stringAttribute(oAuth2User, "email");
        if (!StringUtils.hasText(email)) {
            email = fetchGithubPrimaryEmail(accessToken);
        }
        if (!StringUtils.hasText(email)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_found"),
                    "GitHub no devolvio un correo electronico disponible"
            );
        }

        String name = stringAttribute(oAuth2User, "name");
        String login = stringAttribute(oAuth2User, "login");

        return new OAuth2UserProfile(
                AuthProvider.GITHUB,
                providerUserId,
                email,
                extractFirstName(name, login),
                extractLastName(name)
        );
    }

    private String fetchGithubPrimaryEmail(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                GITHUB_EMAILS_URL,
                HttpMethod.GET,
                requestEntity,
                new ParameterizedTypeReference<>() {
                }
        );

        List<Map<String, Object>> emails = response.getBody();
        if (emails == null) {
            return null;
        }

        return emails.stream()
                .filter(email -> Boolean.TRUE.equals(email.get("primary")))
                .filter(email -> Boolean.TRUE.equals(email.get("verified")))
                .map(email -> email.get("email"))
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .findFirst()
                .orElseGet(() -> emails.stream()
                        .map(email -> email.get("email"))
                        .filter(String.class::isInstance)
                        .map(String.class::cast)
                        .findFirst()
                        .orElse(null));
    }

    private Object getRequiredRawAttribute(OAuth2User oAuth2User, String attributeName, String providerName) {
        Object value = oAuth2User.getAttributes().get(attributeName);
        if (value == null) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("missing_attribute"),
                    "No se encontro el atributo requerido de " + providerName + ": " + attributeName
            );
        }
        return value;
    }

    private String getRequiredAttribute(OAuth2User oAuth2User, String attributeName, String providerName) {
        String value = stringAttribute(oAuth2User, attributeName);
        if (!StringUtils.hasText(value)) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("missing_attribute"),
                    "No se encontro el atributo requerido de " + providerName + ": " + attributeName
            );
        }
        return value;
    }

    private String stringAttribute(OAuth2User oAuth2User, String attributeName) {
        Object value = oAuth2User.getAttributes().get(attributeName);
        return value instanceof String stringValue ? stringValue : null;
    }

    private String extractFirstName(String fullName, String fallback) {
        if (StringUtils.hasText(fullName)) {
            return fullName.trim().split("\\s+")[0];
        }
        return StringUtils.hasText(fallback) ? fallback : "GitHub";
    }

    private String extractLastName(String fullName) {
        if (!StringUtils.hasText(fullName)) {
            return "User";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts.length > 1 ? String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length)) : "User";
    }
}
