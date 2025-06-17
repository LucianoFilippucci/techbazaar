package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.StoreOrder;
import it.lucianofilippucci.techbazaar.entities.UserOrderEntity;
import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.DTO.OrderResponse;
import it.lucianofilippucci.techbazaar.helpers.DTO.UpdateOrderRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.PlaceOrder;
import it.lucianofilippucci.techbazaar.services.OrderService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;


    public OrderController(OrderService orderService, JwtUtil jwtUtil, AuthContext authContext) {
        this.orderService = orderService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @PostMapping("/place")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<OrderResponse>> placeOrder(@RequestBody PlaceOrder placeOrder) {
        ComposedResult<OrderResponse> result =  this.orderService.newOrder(
                    this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                    placeOrder.getAddressId(),
                    placeOrder.getNotes()
            );

        return ResponseEntity.status(result.getStatusCode()).body(
                HttpResponse.<OrderResponse>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(result.getErrorCode())
                        .statusCode(result.getStatusCode())
                        .data(result.getResult())
                        .build()
        );
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<HttpResponse<List<OrderResponse>>> getAllOrders(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "sort", defaultValue = "createdAt") String sort,
            @RequestParam(value = "direction", defaultValue = "asc") String sortDirection
    ) {

        Sort.Direction dir = Sort.Direction.fromOptionalString(sortDirection).orElse(Sort.Direction.ASC);
        Pageable pageable = PageRequest.of(page, limit, Sort.by(dir, sort));

        ComposedResult<List<OrderResponse>> orders = this.orderService.getUserOrders(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                pageable
        );

        return ResponseEntity.status(orders.getStatusCode()).body(
                HttpResponse.<List<OrderResponse>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(orders.getErrorCode())
                        .statusCode(orders.getStatusCode())
                        .data(orders.getResult())
                        .build()
        );
    }

    @GetMapping("/store/all")
    @PreAuthorize("hasRole('STORE')")
    public ResponseEntity<HttpResponse<List<StoreOrder>>> getAllStoreOrders(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "sort", defaultValue = "created_at") String sort,
            @RequestParam(value = "direction", defaultValue = "asc") String sortDirection
    ) {
        Sort.Direction dir = Sort.Direction.fromOptionalString(sortDirection).orElse(Sort.Direction.ASC);
        Pageable pageable = PageRequest.of(page, limit, Sort.by(dir, sort));

        ComposedResult<List<StoreOrder>> orders = this.orderService.getStoreOrders(
                this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()),
                pageable
        );

        return ResponseEntity.status(orders.getStatusCode()).body(
                HttpResponse.<List<StoreOrder>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(orders.getErrorCode())
                        .statusCode(orders.getStatusCode())
                        .data(orders.getResult())
                        .build()
        );
    }

    @PreAuthorize("hasRole('STORE')")
    @PostMapping("/update")
    public ResponseEntity<HttpResponse<Boolean>> updateOrder(@RequestBody UpdateOrderRequest request) {
        ComposedResult<Boolean> result = this.orderService.updateUserOrder(request);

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
