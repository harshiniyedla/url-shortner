package com.linkvault.controller;

import com.linkvault.dto.AuthRequest;
import com.linkvault.dto.UserResponse;
import com.linkvault.service.AuthService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "User Authentication", description = "Operations for user registration and sign-in.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @Operation(
            summary = "Register a new user.",
            description = "Creates a new user account.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthRequest.class),
                            examples = @ExampleObject(
                                    name = "Signup request",
                                    value = "{\"username\":\"harshini\",\"password\":\"SecurePass123\"}"
                            )
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(
                                    name = "Created user",
                                    value = "{\"id\":1,\"username\":\"harshini\",\"status\":\"ACTIVE\",\"createdAt\":\"2026-12-05T10:00:00\"}"
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body.", content = @Content),
            @ApiResponse(responseCode = "409", description = "Username already exists.", content = @Content)
    })
    public ResponseEntity<UserResponse> signup(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.signup(request));
    }

    @PostMapping("/signin")
    @Operation(
            summary = "Sign in user.",
            description = "Validates username and password of an existing user.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthRequest.class),
                            examples = @ExampleObject(
                                    name = "Signin request",
                                    value = "{\"username\":\"harshini\",\"password\":\"SecurePass123\"}"
                            )
                    )
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Signin successful.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = UserResponse.class),
                            examples = @ExampleObject(
                                    name = "Signed-in user",
                                    value = "{\"id\":1,\"username\":\"harshini\",\"status\":\"ACTIVE\",\"createdAt\":\"2026-12-05T10:00:00\"}"
                            )
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Invalid request body.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Invalid username or password.", content = @Content),
            @ApiResponse(responseCode = "403", description = "Account is blocked.", content = @Content)
    })
    public ResponseEntity<UserResponse> signin(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.signin(request));
    }
}