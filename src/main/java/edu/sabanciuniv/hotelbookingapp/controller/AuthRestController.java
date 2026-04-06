package edu.sabanciuniv.hotelbookingapp.controller;

import edu.sabanciuniv.hotelbookingapp.exception.UsernameAlreadyExistsException;
import edu.sabanciuniv.hotelbookingapp.model.dto.UserRegistrationDTO;
import edu.sabanciuniv.hotelbookingapp.model.enums.RoleType;
import edu.sabanciuniv.hotelbookingapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthRestController {

    private final UserService userService;

    // ✅ Get current logged in user role
    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("");

        Map<String, String> response = new HashMap<>();
        response.put("username", authentication.getName());
        response.put("role", role);

        return ResponseEntity.ok(response);
    }

    // ✅ Register Customer via REST
    @PostMapping("/register/customer")
    public ResponseEntity<Map<String, String>> registerCustomer(
            @RequestBody UserRegistrationDTO registrationDTO) {

        Map<String, String> response = new HashMap<>();
        try {
            registrationDTO.setRoleType(RoleType.CUSTOMER);
            userService.saveUser(registrationDTO);
            response.put("message", "Customer registered successfully");
            return ResponseEntity.ok(response);
        } catch (UsernameAlreadyExistsException e) {
            response.put("error", "This email is already registered");
            return ResponseEntity.status(409).body(response);
        } catch (Exception e) {
            response.put("error", "Registration failed");
            return ResponseEntity.status(500).body(response);
        }
    }

    // ✅ Register Manager via REST
    @PostMapping("/register/manager")
    public ResponseEntity<Map<String, String>> registerManager(
            @RequestBody UserRegistrationDTO registrationDTO) {

        Map<String, String> response = new HashMap<>();
        try {
            registrationDTO.setRoleType(RoleType.HOTEL_MANAGER);
            userService.saveUser(registrationDTO);
            response.put("message", "Manager registered successfully");
            return ResponseEntity.ok(response);
        } catch (UsernameAlreadyExistsException e) {
            response.put("error", "This email is already registered");
            return ResponseEntity.status(409).body(response);
        } catch (Exception e) {
            response.put("error", "Registration failed");
            return ResponseEntity.status(500).body(response);
        }
    }
}