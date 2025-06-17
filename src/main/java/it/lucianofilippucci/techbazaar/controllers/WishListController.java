package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.helpers.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductRequest;
import it.lucianofilippucci.techbazaar.services.WishlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping(("/api/v1/user/wishlist"))
public class WishListController {
    private final WishlistService wishlistService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;

    public WishListController(WishlistService wishlistService, JwtUtil jwtUtil, AuthContext authContext) {
        this.wishlistService = wishlistService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @PostMapping("/product/add")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<Boolean>> addProductToWishlist(
            @RequestParam("wishlist-id") String wishlistId,
            @RequestBody @Valid ProductRequest product) {

        ComposedResult<Boolean> result = this.wishlistService.addProductToWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                product,
                wishlistId
        );

        return ResponseEntity.ok(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @PostMapping("/auction/add")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<Boolean>> addAuctionToWishlist(
            @RequestParam("wishlist-id") String wishlistId,
            @RequestBody @Valid AuctionRequest auction) {

        ComposedResult<Boolean> result = this.wishlistService.addAuctionToWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                auction,
                wishlistId
        );

        return ResponseEntity.ok(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @PostMapping("/product/new-list")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<String>> newList(
            @RequestParam("type") String type,
            @RequestParam("privacy")WishlistPrivacy privacy,
            @RequestParam("name") String name
            ) {
        ComposedResult<String> result = this.wishlistService.newWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                type,
                name,
                privacy
        );

        return ResponseEntity.ok(
                HttpResponse.<String>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @GetMapping("/product/all")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<List<ProductWishlist>>> getAllProductWishlists() {
        ComposedResult<List<ProductWishlist>> rsult = this.wishlistService.getAllUserProductWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt())
        );
        return ResponseEntity.ok(
                HttpResponse.<List<ProductWishlist>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(rsult.getErrorCode())
                        .statusCode(rsult.getStatusCode())
                        .data(rsult.getResult())
                        .build()
        );
    }

    @GetMapping("/auction/all")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<List<AuctionWishlist>>> getAllAuctionWishlists() {
        ComposedResult<List<AuctionWishlist>> result = this.wishlistService.getAllUserAuctionWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt())
        );
        return ResponseEntity.ok(
                HttpResponse.<List<AuctionWishlist>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );

    }

    @DeleteMapping("/product")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<Boolean>> deleteProductFromWishlist(
            @RequestBody @Valid ProductRequest product,
            @RequestParam("wishlist-id") String wishlistId
    ) {
        ComposedResult<Boolean> result = this.wishlistService.removeProductFromWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                product,
                wishlistId
        );

        return ResponseEntity.ok(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @DeleteMapping("/auction")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<Boolean>> deleteAuctionFromWishlist(
            @RequestBody @Valid AuctionRequest auction,
            @RequestParam("wishlist-id") String wishlistId
    ) {
        ComposedResult<Boolean> result = this.wishlistService.removeAuctionFromWishlist(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                auction,
                wishlistId
        );

        return ResponseEntity.ok(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }
}
