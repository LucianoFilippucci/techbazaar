package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.CustomWebAuthenticationDetails;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.UserAddressEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.AddressRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.exceptions.*;
import it.lucianofilippucci.techbazaar.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;

    public UserController(UserService userService, JwtUtil jwtUtil, AuthContext authContext) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @GetMapping("/test")
    public String testPublic() { return "test"; }

    @PreAuthorize("hasRole('STORE')")
    @GetMapping("/test/private")
    public String testPrivate() {
        System.out.println(this.jwtUtil.getUserIdFromAccessToken(authContext.getJwt()));
        return "test";
    }

    // Upgrade To Store
    @PreAuthorize("hasRole('USER')")
    @PostMapping("/upgrade")
    public ResponseEntity<HttpResponse<Boolean>> upgradeToStore(@RequestBody String pIva) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        try {
            this.userService.upgradeToStore(pIva, jwtUtil.getUsernameFromAccessToken(authContext.getJwt()));
        } catch( UsernameNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
        } catch (IllegalArgumentException e) {
            status = HttpStatus.BAD_REQUEST;
        } catch (AlreadyAStoreException e) {
            status = HttpStatus.CONFLICT;
        } catch (RuntimeException e) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(status.value())
                        .errorCode(errorCode)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/address/new")
    public ResponseEntity<HttpResponse<AddressRequest>> newAddress(@RequestBody AddressRequest address) {
        String jwt = authContext.getJwt();
        HttpStatus status = HttpStatus.CREATED;

        try {
            address = this.userService.newAddress(address, jwt);
        } catch (UserNotExistsException e ) {
            status = HttpStatus.NOT_FOUND;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<AddressRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(status.value())
                        .data(status == HttpStatus.CREATED ? address : null)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/address")
    public ResponseEntity<HttpResponse<List<AddressRequest>>> getAddressList() {
        List<AddressRequest> addressList = new ArrayList<>();
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        try {
            addressList = this.userService.getAddressList(authContext.getJwt());
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;

        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<List<AddressRequest>>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(status.value())
                        .errorCode(errorCode)
                        .data(addressList)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PutMapping("/address/update/{address-id}")
    public ResponseEntity<HttpResponse<AddressRequest>> updateAddress(@RequestBody AddressRequest address, @PathVariable("address-id") Long addressId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            address = this.userService.updateAddress(addressId, address, authContext.getJwt());
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 401;
        } catch (AddressNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 402;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<AddressRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(status == HttpStatus.OK ? address : null)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("/address/{address-id}")
    public ResponseEntity<HttpResponse<Boolean>> deleteAddress(@PathVariable("address-id") Long addressId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.userService.deleteAddress(addressId, authContext.getJwt());
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 401;
        } catch (AddressNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 402;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PatchMapping("/address/{address-id}")
    public ResponseEntity<HttpResponse<Boolean>> setDefaultAddress(@PathVariable("address-id") Long addressId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.userService.setDefaultAddress(addressId, authContext.getJwt());
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 401;
        } catch (AddressNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 402;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("email/change/request")
    public ResponseEntity<HttpResponse<Boolean>> requestEmailChange() {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.userService.requestMailChange(jwtUtil.getUserIdFromAccessToken(authContext.getJwt()));
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 401;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/email/change")
    public ResponseEntity<HttpResponse<Boolean>> requestEmailChange(@RequestParam("otp") String otp, @RequestBody String newEmail) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.userService.changeEmail(
                    jwtUtil.getUserIdFromAccessToken(authContext.getJwt()),
                    newEmail,
                    otp
            );
        } catch (UserNotExistsException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 401;
        } catch (OTPNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 402;
        } catch (OTPExpiredException e) {
            status = HttpStatus.BAD_REQUEST;
            errorCode = 301;
        }
        return ResponseEntity.status(status.value()).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

}
