package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.DTO.UserRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.LoginResponse;
import it.lucianofilippucci.techbazaar.helpers.exceptions.LoginRequiredException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.USerSessionNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/user/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signing")
    public ResponseEntity<HttpResponse<LoginResponse>> authenticateUser(@RequestBody UserRequest userRequest) {
        int statusCode = HttpStatus.OK.value();
        String message = "";
        LoginResponse loginResponse = null;

        try {
            loginResponse = this.userService.performLogin(userRequest.getUsername(), userRequest.getPassword());
            return ResponseEntity.ok(
                    HttpResponse.<LoginResponse>builder()
                            .timestamp(LocalDateTime.now())
                            .statusCode(HttpStatus.OK.value())
                            .errorCode(0)
                            .data(loginResponse)
                            .build()
            );
        } catch (UserNotExistsException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<HttpResponse<LoginResponse>> registerUser(@RequestBody UserRequest userRequest) {
        if(this.userService.newUser(userRequest)) {
            LoginResponse loginResponse = this.userService.performLogin(userRequest.getUsername(), userRequest.getPassword());
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    HttpResponse.<LoginResponse>builder()
                            .timestamp(LocalDateTime.now())
                            .statusCode(HttpStatus.CREATED.value())
                            .errorCode(0)
                            .data(loginResponse)
                            .build()
            );
        }
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<HttpResponse<LoginResponse>> refreshToken(@RequestBody String refreshToken) {
        try {
            LoginResponse loginResponse = this.userService.refreshToken(refreshToken);
            return ResponseEntity.ok(
                    HttpResponse.<LoginResponse>builder()
                            .timestamp(LocalDateTime.now())
                            .statusCode(HttpStatus.OK.value())
                            .errorCode(0)
                            .data(loginResponse)
                            .build()
            );
        } catch (UserNotExistsException e) {
            return ResponseEntity.notFound().build();
        } catch (LoginRequiredException | USerSessionNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
