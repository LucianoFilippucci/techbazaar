package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.CategoryEntity;
import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.elasticsearch.ProductDocument;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import it.lucianofilippucci.techbazaar.repositories.ProductRepository;
import it.lucianofilippucci.techbazaar.services.ProductService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    private final ProductService productService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;


    public ProductController(ProductService productService, JwtUtil jwtUtil, AuthContext authContext) {
        this.productService = productService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
    }

    @GetMapping("/categories")
    public ResponseEntity<HttpResponse<List<CategoryEntity>>> getCategories() {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        List<CategoryEntity> categories = new ArrayList<>();

        return ResponseEntity.ok(
                HttpResponse.<List<CategoryEntity>>builder()
                        .timestamp(LocalDateTime.now())
                        .statusCode(HttpStatus.OK.value())
                        .errorCode(0)
                        .data(this.productService.getAllCategories())
                        .build()
        );
    }

    @PreAuthorize("hasRole('STORE')")
    @PostMapping("/new")
    public ResponseEntity<HttpResponse<Boolean>> createProduct(@RequestBody ProductRequest product) {
        HttpStatus status = this.productService.createProduct(
                product,
                this.jwtUtil.getUserIdFromAccessToken(this.authContext.getJwt())) ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(status == HttpStatus.CREATED ? 0 : -1)
                        .build()
        );
    }

    @GetMapping("/{product-id}")
    public ResponseEntity<HttpResponse<ProductRequest>> getProduct(@PathVariable("product-id") Long productId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        ProductRequest productRequest = null;

        try {
            productRequest = this.productService.getProduct(productId);
        } catch(ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        }

        return ResponseEntity.status(status).body(
                HttpResponse.<ProductRequest>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .data(productRequest)
                        .build()
        );
    }

    @PreAuthorize("hasRole('STORE')")
    @DeleteMapping("/{product-id}")
    public ResponseEntity<HttpResponse<Boolean>> deleteProduct(@PathVariable("product-id") Long productId) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.productService.deleteProduct(productId, this.jwtUtil.getUsernameFromAccessToken(this.authContext.getJwt()));
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (UnauthorizedAccess e) {
            status = HttpStatus.FORBIDDEN;
            errorCode = 2;
        }

        return ResponseEntity.status(status).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

    @PreAuthorize("hasRole('STORE')")
    @PutMapping("/")
    public ResponseEntity<HttpResponse<Boolean>> updateProduct(@RequestBody ProductRequest product) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;

        try {
            this.productService.updateProduct(product, this.jwtUtil.getUsernameFromAccessToken(authContext.getJwt()));
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (UnauthorizedAccess e) {
            status = HttpStatus.FORBIDDEN;
            errorCode = 2;
        }

        return ResponseEntity.status(status).body(
                HttpResponse.<Boolean>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .data(status == HttpStatus.OK)
                        .build()
        );
    }

    @GetMapping("/search")
    public ResponseEntity<HttpResponse<List<ProductDocument>>> getCategoriesBySearch(
            @RequestParam("query") String query,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "sort", defaultValue = "name.keyword") String sort,
            @RequestParam(value = "direction", defaultValue = "asc") String sortDirection
            ) {
        HttpStatus status = HttpStatus.OK;
        int errorCode = 0;
        List<ProductDocument> productDocuments = new ArrayList<>();

        Sort.Direction dir = Sort.Direction.fromOptionalString(sortDirection).orElse(Sort.Direction.ASC);
        Pageable pageable = PageRequest.of(page, limit, Sort.by(dir, sort));

        try {
            productDocuments = this.productService.searchProduct(query,pageable);
        } catch (IOException e) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            System.out.println("ELASTIC SEARCH ERROR: " + e.getMessage());
            errorCode = 1;
        }
        return ResponseEntity.status(status).body(
                HttpResponse.<List<ProductDocument>>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(productDocuments)
                        .build()
        );
    }
}
