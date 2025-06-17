package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.CouponRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.services.CouponService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/coupons")
public class CouponController {

    private final CouponService couponService;
    private final AuthContext authContext;
    private final JwtUtil jwtUtil;

    public CouponController(CouponService couponService, AuthContext authContext, JwtUtil jwtUtil) {
        this.couponService = couponService;
        this.authContext = authContext;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/new")
    @PreAuthorize("hasRole('STORE')")
    public ResponseEntity<HttpResponse<CouponRequest>> newCoupon(@Valid @RequestBody CouponRequest couponRequest) {
        ComposedResult<CouponRequest> response = this.couponService.createCoupon(couponRequest, this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));

        return ResponseEntity.status(response.getStatusCode()).body(
                HttpResponse.<CouponRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(response.getStatusCode())
                        .errorCode(response.getErrorCode())
                        .data(response.getResult())
                        .build()
        );
    }

    @GetMapping("/get/store")
    @PreAuthorize("hasRole('STORE')")
    public ResponseEntity<HttpResponse<List<CouponRequest>>> getCoupon() {
        ComposedResult<List<CouponRequest>> response = this.couponService.getStoreCoupons(this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));
        return ResponseEntity.status(response.getStatusCode()).body(
                HttpResponse.<List<CouponRequest>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(response.getErrorCode())
                        .statusCode(response.getStatusCode())
                        .data(response.getResult())
                        .build()
        );
    }


    @PostMapping("/{coupon}/use")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<CouponRequest>> useCoupon(@PathVariable("coupon") String coupon) {
        ComposedResult<CouponRequest> response = this.couponService.useCoupon(this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),coupon);
        return ResponseEntity.status(response.getStatusCode()).body(
                HttpResponse.<CouponRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(response.getErrorCode())
                        .statusCode(response.getStatusCode())
                        .data(response.getResult())
                        .build()
        );
    }

    @DeleteMapping("/{coupon}/remove")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<Boolean>> removeCouponFromCart(@PathVariable("coupon") String coupon) {
        ComposedResult<Boolean> result = this.couponService.removeFromCart(this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),coupon);

        return ResponseEntity.status(result.getStatusCode()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @PatchMapping("/{coupon}/disable")
    @PreAuthorize("hasRole('STORE')")
    public ResponseEntity<HttpResponse<Boolean>> disableCoupon(@PathVariable("coupon") String coupon) {
        ComposedResult<Boolean> result = this.couponService.disableCoupon(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                coupon
        );
        return ResponseEntity.status(result.getStatusCode()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }
}
