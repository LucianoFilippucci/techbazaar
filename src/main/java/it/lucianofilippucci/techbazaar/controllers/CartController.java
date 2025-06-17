package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.helpers.CartResponse;
import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.DTO.UpdateCartRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.services.CartService;
import it.lucianofilippucci.techbazaar.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/user/cart")
public class CartController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;
    private final CartService cartService;


    public CartController(UserService userService, JwtUtil jwtUtil, AuthContext authContext, CartService cartService) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
        this.cartService = cartService;
    }


    @PreAuthorize("hasRole('USER')")
    @GetMapping("/")
    public ResponseEntity<HttpResponse<CartResponse>> getCart() {
        ComposedResult<CartResponse> result = this.cartService.getCart(this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));

        return ResponseEntity.status(result.getStatusCode()).body(
                HttpResponse.<CartResponse>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(result.getStatusCode())
                        .errorCode(result.getErrorCode())
                        .data(result.getResult())
                        .build()
        );

    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/update")
    public ResponseEntity<HttpResponse<CartResponse>> updateCart(@RequestBody UpdateCartRequest request) {
        ComposedResult<CartResponse> response = this.cartService.updateCart(request, this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));
        return ResponseEntity.status(response.getStatusCode()).body(
                HttpResponse.<CartResponse>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(response.getStatusCode())
                        .errorCode(response.getErrorCode())
                        .data(response.getResult())
                        .build()
        );
    }

}
