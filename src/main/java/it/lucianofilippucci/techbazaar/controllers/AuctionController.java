package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.helpers.AuctionBid;
import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.services.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/auction")
public class AuctionController {

    private final AuctionService auctionService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;

    public AuctionController(AuctionService auctionService, JwtUtil jwtUtil, AuthContext authContext) {
        this.auctionService = auctionService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @PostMapping("/bid")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<AuctionBid>> placeBid(
            @RequestBody @Valid AuctionBid bid
            ) {
        ComposedResult<AuctionBid> result = this.auctionService.placeBid(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                bid
        );

        return ResponseEntity.ok(
                HttpResponse.<AuctionBid>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }
}
