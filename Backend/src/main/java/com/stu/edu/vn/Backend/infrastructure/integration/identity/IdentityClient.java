package com.stu.edu.vn.Backend.infrastructure.integration.identity;

import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.Credential;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.RoleRepresentation;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.TokenExchangeResponse;
import com.stu.edu.vn.Backend.infrastructure.integration.identity.dto.UserCreationParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = "identity-client")
public interface IdentityClient {

    @PostMapping(
            value = "/realms/${idp.realm}/protocol/openid-connect/token",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    TokenExchangeResponse exchangeToken(@RequestBody Map<String, ?> param);
    @PostMapping(
            value = "/realms/${idp.realm}/protocol/openid-connect/logout",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    void logout(@RequestBody Map<String, ?> param);
    @PostMapping(value = "/admin/realms/${idp.realm}/users", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> createUser(@RequestHeader("Authorization") String token, @RequestBody UserCreationParam param);

    @GetMapping(value = "/admin/realms/${idp.realm}/users/{userId}")
    UserCreationParam getUser(@RequestHeader("Authorization") String token, @PathVariable("userId") String userId);

    @DeleteMapping(value = "/admin/realms/${idp.realm}/users/{userId}")
    ResponseEntity<?> deleteUser(@RequestHeader("Authorization") String token, @PathVariable("userId") String userId);

    @PutMapping(value = "/admin/realms/${idp.realm}/users/{userId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> updateUser(@RequestHeader("Authorization") String token, @PathVariable("userId") String userId, @RequestBody UserCreationParam param);

    @GetMapping(value = "/admin/realms/${idp.realm}/roles/{roleName}")
    RoleRepresentation getRoleByName(@RequestHeader("Authorization") String token, @PathVariable("roleName") String roleName);

    @PostMapping(value ="/admin/realms/${idp.realm}/users/{userId}/role-mappings/realm", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> assignRole(
            @RequestHeader("Authorization") String token,
            @PathVariable("userId") String userId,
            @RequestBody List<RoleRepresentation> roles
    );

    @GetMapping(value = "/admin/realms/${idp.realm}/users/{userId}/role-mappings/realm")
    List<RoleRepresentation> getUserRoles(
            @RequestHeader("Authorization") String token,
            @PathVariable("userId") String userId
    );

    @DeleteMapping(value ="/admin/realms/${idp.realm}/users/{userId}/role-mappings/realm", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> removeRole(
            @RequestHeader("Authorization") String token,
            @PathVariable("userId") String userId,
            @RequestBody List<RoleRepresentation> roles
    );
    @PutMapping(value = "/admin/realms/${idp.realm}/users/{userId}/reset-password")
    ResponseEntity<?> changePassword(
            @RequestHeader("Authorization") String token,
            @PathVariable("userId") String userId,
            @RequestBody Credential credential
    );

    @PutMapping(value = "/admin/realms/${idp.realm}/users/{userId}/execute-actions-email", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<?> executeActionsEmail(
            @RequestHeader("Authorization") String token,
            @PathVariable("userId") String userId,
            @RequestBody List<String> actions
    );

}
