package com.projects.complaintManagementSystem.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projects.complaintManagementSystem.dto.response.auth.AuthResponse;
import com.projects.complaintManagementSystem.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccesssHandler implements AuthenticationSuccessHandler {

    private final UserService userService;
    private final ObjectMapper objectMapper;

    @Value("${app.oauth2.redirect-url:http://localhost:5173/oauth-success}")
    private String redirectUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String registrationId = token.getAuthorizedClientRegistrationId();

        ResponseEntity<AuthResponse> authResponse = userService.handleOAuth2LoginRequest(oAuth2User, registrationId);

//        response.setStatus(authResponse.getStatusCode().value()); // return ok (status code)
//        response.setContentType(MediaType.APPLICATION_JSON_VALUE);    // return josn in frontend
//        response.getWriter().write(objectMapper.writeValueAsString(authResponse.getBody()));

        String tokenBody = authResponse.getBody().getToken();

        response.sendRedirect(
                redirectUrl + "?token=" + tokenBody
        );
    }
}
