package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.*;
import it.lucianofilippucci.techbazaar.helpers.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.CartMessage;
import it.lucianofilippucci.techbazaar.helpers.DTO.CartMessageType;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductInCartResponse;
import it.lucianofilippucci.techbazaar.helpers.DTO.UpdateCartRequest;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import it.lucianofilippucci.techbazaar.helpers.exceptions.CartException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.CouponException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.repositories.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final UnifiedAccessObject unifiedAccessObject;

    public CartService(CartRepository cartRepository, UnifiedAccessObject unifiedAccessObject) {
        this.cartRepository = cartRepository;
        this.unifiedAccessObject = unifiedAccessObject;
    }

    @Transactional
    public CartEntity saveCart(CartEntity cart) {
        return cartRepository.save(cart);
    }

    @Transactional
    public ComposedResult<CartResponse> updateCart(UpdateCartRequest request, String user) {
        UserEntity userEntity = null;
        ProductEntity product = null;


        try {
            userEntity = this.unifiedAccessObject.getUser(user);
            if(!(request.getUpdateType() == CartUpdateType.CLEAR_CART))
                product = this.unifiedAccessObject.getProduct(request.getProductId());
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 1);
        } catch (ProductNotFoundException e) {
            return new ComposedResult<>(null, true, 405, 2);
        }

        Optional<CartEntity> tmp = this.cartRepository.findById(userEntity.getCartId());
        if(tmp.isEmpty()) return new ComposedResult<>(null, false, 500, 3);
        CartEntity cart = tmp.get();

        switch (request.getUpdateType()) {
            case ADD_PRODUCT -> {
                try {
                    ProductInCartEntity pic = new ProductInCartEntity(
                            product.getId(),
                            request.getQty(),
                            this.getModelSpecs(request.getModelId(), product).getPrice(),
                            request.getModelId()
                    );
                    cart.getProductsInCart().add(pic);
                    return new ComposedResult<>(
                            this.evaluateCart(this.cartRepository.save(cart)),
                            true,
                            201,
                            0
                    );
                } catch (ProductNotFoundException e) {
                    return new ComposedResult<>(null, true, 404, 21);
                }
            }
            case REMOVE_PRODUCT -> {
                return this.removeElement(product.getId(), cart);
            }
            case EDIT_PRODUCT_QUANTITY -> {
                for(ProductInCartEntity pic : cart.getProductsInCart()) {
                    if(pic.getProductId().equals(product.getId())) {
                        if(pic.getQuantity() + request.getQty() <= 0) return this.removeElement(product.getId(), cart);
                        pic.setQuantity(pic.getQuantity() + request.getQty());
                        return new ComposedResult<>(
                                this.evaluateCart(this.cartRepository.save(cart)),
                                true,
                                200,
                                0
                        );
                    }
                }
            }
            case CLEAR_CART -> {
                cart.getProductsInCart().clear();
                return new ComposedResult<>(
                        this.evaluateCart(this.cartRepository.save(cart)),
                        true,
                        200,
                        0
                );
            }
        }
        return new ComposedResult<>(null, false, 500, 500);
    }

    private ComposedResult<CartResponse> removeElement(Long productId, CartEntity cart) {
        for(ProductInCartEntity pic : cart.getProductsInCart()) {
            if(pic.getProductId().equals(productId)) {
                cart.getProductsInCart().remove(pic);
                return new ComposedResult<>(
                        this.evaluateCart(this.cartRepository.save(cart)),
                        true,
                        200,
                        0
                );
            }
        }
        return new ComposedResult<>(evaluateCart(cart), false, 200, 22);
    }

    @Transactional
    public ComposedResult<CartResponse> getCart(String user) {
        Optional<CartEntity> tmp = this.cartRepository.findByUsername(user);
        return tmp.map(cartEntity -> new ComposedResult<>(
                this.evaluateCart(cartEntity),
                true,
                200,
                0
        )).orElseGet(() -> new ComposedResult<>(null, false, 404, 2));
    }

    private ProductSpecs getModelSpecs(String modelId, ProductEntity product) throws ProductNotFoundException {
        for(ProductSpecs spec : product.getTechnicalDetails()) {
            if(spec.getModelId().equals(modelId)) return spec;
        }
        throw new ProductNotFoundException("model not found.");
    }


    private CartResponse evaluateCart(CartEntity cart) {
        CartResponse cartResponse = new CartResponse();
        List<CouponRequest> coupons = new ArrayList<>();
        List<CouponEntity> couponEntities = new ArrayList<>();

        for(String coupon : cart.getCoupons()) {
            try {
                CouponEntity t = this.unifiedAccessObject.getUserCoupon(coupon);
                if(t.isValid()) {
                    if(t.getExpireAt().isAfter(LocalDateTime.now())) {
                        coupons.add(this.unifiedAccessObject.couponToRequest(t));
                        couponEntities.add(t);
                    } else {
                        t.setValid(false);
                        this.unifiedAccessObject.saveCoupon(t);
                        cart.getCoupons().remove(coupon);
                    }
                }

            } catch (CouponException e) {
                cart.getCoupons().remove(coupon);
            }
        }

        cartResponse.setCartCoupons(coupons);
        BigDecimal totalPrice = BigDecimal.ZERO;
        int itemCount = 0;
        

        List<ProductInCartResponse> productsInCartResponse = new ArrayList<>();
        for(ProductInCartEntity productInCart : cart.getProductsInCart()){
            ProductInCartResponse picr = new ProductInCartResponse();
            ProductEntity product = null;
            try {
                product = this.unifiedAccessObject.getProduct(productInCart.getProductId());
            } catch (ProductNotFoundException e) {
                CartMessage message = CartMessage.builder()
                        .messageType(CartMessageType.NOT_AVAILABLE_ANYMORE)
                        .build();
                cartResponse.getCartMessages().add(message);
                cart.getProductsInCart().remove(productInCart);
                continue;
            }

            for(ProductSpecs spec : product.getTechnicalDetails()) {
                if(spec.getModelId().equals(productInCart.getModelId())) {

                    switch (productInCart.getPrice().compareTo(spec.getPrice())) {
                        case -1: {
                            CartMessage message = CartMessage.builder()
                                    .oldPrice(productInCart.getPrice())
                                    .newPrice(spec.getPrice())
                                    .messageType(CartMessageType.PRICE_AUGMENTED)
                                    .build();
                            cartResponse.getCartMessages().add(message);
                            break;
                        }
                        case 0: {
                            break;
                        }
                        case 1: {
                            CartMessage mesasge = CartMessage.builder()
                                    .oldPrice(productInCart.getPrice())
                                    .newPrice(spec.getPrice())
                                    .messageType(CartMessageType.PRICE_REDUCED)
                                    .build();
                            cartResponse.getCartMessages().add(mesasge);
                        }
                    }

                    BigDecimal basePrice = spec.getPrice();

                    for(CouponEntity coupon : couponEntities) {
                        if(coupon.getAffectedCategory() != null && coupon.getAffectedCategory().getId().equals(product.getCategory().getId())) {
                            basePrice = basePrice.subtract(basePrice.multiply(new BigDecimal(coupon.getDiscount()).divide(new BigDecimal(100))));
                        } else if(coupon.getAffectedStore() != null && coupon.getAffectedStore().equals(product.getStore())) {
                            basePrice = basePrice.subtract(basePrice.multiply(new BigDecimal(coupon.getDiscount() / 100)));
                        }
                    }

                    picr.setModel(spec);
                    picr.setUnitaryPrice(basePrice);
                    picr.setQuantity(productInCart.getQuantity());
                    itemCount += productInCart.getQuantity();
                    picr.setProductId(product.getId());
                    picr.setProductName(product.getName());
                    picr.setSellerName(product.getStore().getUsername());
                    totalPrice = totalPrice.add(basePrice.multiply(new BigDecimal(productInCart.getQuantity())));
                }
            }

            productsInCartResponse.add(picr);
        };
        cartResponse.setCartTotal(totalPrice);
        cartResponse.setItemsCount(itemCount);
        cartResponse.setProducts(productsInCartResponse);
        return cartResponse;
    }


    @Transactional
    public CartEntity getFullCartEntity(String user) throws CartException {
        Optional<CartEntity> tmp = this.cartRepository.findByUsername(user);
        if(tmp.isEmpty()) throw new CartException("cart not found.");
        return tmp.get();
    }
}
