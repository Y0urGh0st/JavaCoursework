package com.shop.onlineshop.service.impl;

import com.shop.onlineshop.dto.request.RegisterRequest;
import com.shop.onlineshop.dto.response.UserResponse;
import com.shop.onlineshop.entity.User;
import com.shop.onlineshop.exception.ConflictException;
import com.shop.onlineshop.exception.ResourceNotFoundException;
import com.shop.onlineshop.mapper.UserMapper;
import com.shop.onlineshop.repository.UserRepository;
import com.shop.onlineshop.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    @Value("${keycloak.server-url}")
    private String keycloakServerUrl;

    @Value("${keycloak.admin-realm}")
    private String adminRealm;

    @Value("${keycloak.target-realm}")
    private String targetRealm;

    @Value("${keycloak.admin-client-id}")
    private String adminClientId;

    @Value("${keycloak.admin-username}")
    private String adminUsername;

    @Value("${keycloak.admin-password}")
    private String adminPassword;

    @Value("${keycloak.default-role}")
    private String defaultRole;

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("User with this email already exists");
        }

        String adminAccessToken = getAdminAccessToken();
        String keycloakUserId = createKeycloakUser(adminAccessToken, request);
        assignRealmRole(adminAccessToken, keycloakUserId, defaultRole);

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .shippingAddress(request.getShippingAddress())
                .registeredAt(LocalDateTime.now())
                .build();

        return UserMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void changePassword(String email, String newPassword) {
        String adminAccessToken = getAdminAccessToken();
        String keycloakUserId = getKeycloakUserIdByEmail(adminAccessToken, email);
        resetKeycloakPassword(adminAccessToken, keycloakUserId, newPassword);
    }

    private String getKeycloakUserIdByEmail(String adminAccessToken, String email) {
        String url = keycloakServerUrl + "/admin/realms/" + targetRealm
                + "/users?search=" + email;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminAccessToken);

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<List> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                List.class
        );

        List<Map<String, Object>> users = response.getBody();
        if (users == null || users.isEmpty()) {
            throw new ResourceNotFoundException("Keycloak user not found with email: " + email);
        }

        return users.stream()
                .filter(user -> email.equalsIgnoreCase((String) user.get("email")))
                .map(user -> (String) user.get("id"))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Keycloak user not found with email: " + email));
    }

    private void resetKeycloakPassword(String adminAccessToken, String keycloakUserId, String newPassword) {
        String url = keycloakServerUrl + "/admin/realms/" + targetRealm
                + "/users/" + keycloakUserId + "/reset-password";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminAccessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "password");
        payload.put("value", newPassword);
        payload.put("temporary", false);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

        restTemplate.exchange(
                url,
                HttpMethod.PUT,
                requestEntity,
                Void.class
        );
    }

    private String getAdminAccessToken() {
        String tokenUrl = keycloakServerUrl
                + "/realms/" + adminRealm
                + "/protocol/openid-connect/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", adminClientId);
        form.add("username", adminUsername);
        form.add("password", adminPassword);

        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(form, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                tokenUrl,
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        Object accessToken = response.getBody() != null ? response.getBody().get("access_token") : null;

        if (accessToken == null) {
            throw new RuntimeException("Failed to obtain admin access token from Keycloak");
        }

        return accessToken.toString();
    }

    private String createKeycloakUser(String adminAccessToken, RegisterRequest request) {
        String usersUrl = keycloakServerUrl + "/admin/realms/" + targetRealm + "/users";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminAccessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", request.getPassword());
        credential.put("temporary", false);

        Map<String, Object> payload = new HashMap<>();
        payload.put("username", request.getEmail());
        payload.put("email", request.getEmail());
        payload.put("firstName", request.getFirstName());
        payload.put("lastName", request.getLastName());
        payload.put("enabled", true);
        payload.put("credentials", List.of(credential));
        payload.put("emailVerified", true);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(payload, headers);

        try {
            ResponseEntity<Void> response = restTemplate.exchange(
                    usersUrl,
                    HttpMethod.POST,
                    requestEntity,
                    Void.class
            );

            URI location = response.getHeaders().getLocation();
            if (location == null) {
                throw new RuntimeException("Keycloak user created, but user id was not returned");
            }

            String path = location.getPath();
            return path.substring(path.lastIndexOf('/') + 1);

        } catch (HttpClientErrorException.Conflict ex) {
            throw new ConflictException("User already exists in Keycloak");
        }
    }

    private void assignRealmRole(String adminAccessToken, String keycloakUserId, String roleName) {
        String roleUrl = keycloakServerUrl + "/admin/realms/" + targetRealm + "/roles/" + roleName;
        String mappingUrl = keycloakServerUrl + "/admin/realms/" + targetRealm
                + "/users/" + keycloakUserId + "/role-mappings/realm";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminAccessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Void> roleRequest = new HttpEntity<>(headers);

        ResponseEntity<Map> roleResponse = restTemplate.exchange(
                roleUrl,
                HttpMethod.GET,
                roleRequest,
                Map.class
        );

        Map<String, Object> roleRepresentation = roleResponse.getBody();
        if (roleRepresentation == null) {
            throw new RuntimeException("Keycloak role not found: " + roleName);
        }

        HttpEntity<List<Map<String, Object>>> mappingRequest =
                new HttpEntity<>(List.of(roleRepresentation), headers);

        restTemplate.exchange(
                mappingUrl,
                HttpMethod.POST,
                mappingRequest,
                Void.class
        );
    }
}