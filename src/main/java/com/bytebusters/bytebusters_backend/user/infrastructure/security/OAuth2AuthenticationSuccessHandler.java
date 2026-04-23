package com.bytebusters.bytebusters_backend.user.infrastructure.security;

import com.bytebusters.bytebusters_backend.config.OAuth2Properties;
import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.service.AuthApplicationService;
import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final AuthApplicationService authApplicationService;
    private final OAuth2Properties oAuth2Properties;

    public OAuth2AuthenticationSuccessHandler(
            AuthApplicationService authApplicationService,
            OAuth2Properties oAuth2Properties
    ) {
        this.authApplicationService = authApplicationService;
        this.oAuth2Properties = oAuth2Properties;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        AuthProvider authProvider = AuthProvider.valueOf(getRequiredAttribute(oAuth2User, "appAuthProvider"));
        String providerUserId = getRequiredAttribute(oAuth2User, "appProviderUserId");
        String email = getRequiredAttribute(oAuth2User, "appEmail");
        String firstName = oAuth2User.getAttribute("appFirstName");
        String lastName = oAuth2User.getAttribute("appLastName");

        AuthResponse authResponse = authApplicationService.loginWithOAuth(
                authProvider,
                providerUserId,
                email,
                firstName,
                lastName
        );

        String targetUrl = UriComponentsBuilder.fromUriString(oAuth2Properties.authorizedRedirectUri())
                .queryParam("token", authResponse.token())
                .queryParam("tokenType", authResponse.tokenType())
                .queryParam("expiresIn", authResponse.expiresIn())
                .queryParam("action", authResponse.action())
                .build()
                .toUriString();

        clearAuthenticationAttributes(request);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private String getRequiredAttribute(OAuth2User oAuth2User, String attributeName) {
        String value = oAuth2User.getAttribute(attributeName);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("No se encontro el atributo OAuth2 requerido: " + attributeName);
        }
        return value;
    }
}
