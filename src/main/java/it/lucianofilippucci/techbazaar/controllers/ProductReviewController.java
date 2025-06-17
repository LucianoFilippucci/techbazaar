package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.ProductReviewEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductReviewRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.exceptions.*;
import it.lucianofilippucci.techbazaar.services.ProductReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/v1/product/reviews")
public class ProductReviewController {

    private final ProductReviewService productReviewService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;

    public ProductReviewController(ProductReviewService productReviewService, JwtUtil jwtUtil, AuthContext authContext) {
        this.productReviewService = productReviewService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @GetMapping("/{product-id}")
    public ResponseEntity<HttpResponse<List<ProductReviewRequest>>> getProductReviews(@PathVariable("product-id") Long productId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        List<ProductReviewRequest> reviews = new ArrayList<>();

        try {
            reviews = this.productReviewService.getProductReviews(productId);
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<List<ProductReviewRequest>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(reviews)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{product-id}/new")
    public ResponseEntity<HttpResponse<ProductReviewRequest>> createProductReview(@RequestBody ProductReviewRequest review, @PathVariable("product-id") Long productId) {
        HttpStatus status = HttpStatus.CREATED;
        int errorCode = 0;
        ProductReviewRequest response = null;

        try {
            response = this.productReviewService.createProductReview(review, productId, this.jwtUtil.getUserIdFromAccessToken(this.authContext.getJwt()));
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<ProductReviewRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(response)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/{review-id}")
    public ResponseEntity<HttpResponse<Boolean>> deleteProductReview(@PathVariable("review-id") String reviewId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.productReviewService.deleteReview(reviewId, this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 2;
        } catch (UnauthorizedAccess e) {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = 3;
        }
        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(errorCode == 0)
                .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/{review-id}/liked")
    public ResponseEntity<HttpResponse<Boolean>> isReviewLiked(@PathVariable("review-id") String reviewId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        boolean response = false;
        try {
            response = this.productReviewService.isReviewLiked(reviewId, this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 2;
        }
        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(response)
                        .build()
        );
    }

    // Works as both like and unlike. It returns the new status.
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/{review-id}/like")
    public ResponseEntity<HttpResponse<Boolean>> likeProductReview(@PathVariable("review-id") String reviewId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        boolean response = false;

        try {
            response = this.productReviewService.likeReview(reviewId, this.jwtUtil.getUserIdFromAccessToken(this.authContext.getJwt()));
        } catch (UsernameNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (ProductReviewException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 2;
        }
        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(response)
                        .build()
        );
    }
}
