package it.lucianofilippucci.techbazaar.helpers;

import it.lucianofilippucci.techbazaar.entities.*;
import it.lucianofilippucci.techbazaar.helpers.elasticsearch.ProductMapper;
import it.lucianofilippucci.techbazaar.helpers.exceptions.*;
import it.lucianofilippucci.techbazaar.repositories.*;
import it.lucianofilippucci.techbazaar.repositories.elasticsearch.ProductSearchRepository;
import it.lucianofilippucci.techbazaar.services.AuctionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class UnifiedAccessObject {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final CartRepository cartRepository;
    private final CouponRepository couponRepository;
    private final WishlistRepository wishlistRepository;
    private final AuctionRepository auctionRepository;

    public UnifiedAccessObject(UserRepository userRepository, ProductRepository productRepository, ProductSearchRepository productSearchRepository, ProductCategoryRepository productCategoryRepository, CartRepository cartRepository, CouponRepository couponRepository, WishlistRepository wishlistRepository, AuctionRepository auctionRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.productSearchRepository = productSearchRepository;
        this.productCategoryRepository = productCategoryRepository;
        this.cartRepository = cartRepository;
        this.couponRepository = couponRepository;
        this.wishlistRepository = wishlistRepository;
        this.auctionRepository = auctionRepository;
    }

    public CouponRequest couponToRequest(CouponEntity coupon) {
        CouponRequest couponRequest = new CouponRequest();
        couponRequest.setCode(coupon.getCode());
        couponRequest.setDiscount(coupon.getDiscount());
        couponRequest.setExpireAt(coupon.getExpireAt());
        couponRequest.setCreatedAt(coupon.getCreatedAt());
        couponRequest.setUpdatedAt(coupon.getUpdatedAt());
        if(coupon.getAffectedStore() != null)
            couponRequest.setAffectedStore(coupon.getAffectedStore().getUsername());
        if(coupon.getAffectedCategory() != null)
            couponRequest.setAffectedCategory(coupon.getAffectedCategory().getId());
        couponRequest.setValid(coupon.isValid());
        couponRequest.setCouponId(coupon.getCouponId());
        couponRequest.setCreatedBy(coupon.getCreatedBy());
        return couponRequest;
    }

    public CouponEntity saveCoupon(CouponEntity coupon) {
        return this.couponRepository.save(coupon);
    }

    public CartEntity getUserCart(String cartId) {
        Optional<CartEntity> tmp = this.cartRepository.findById(cartId);
        if(tmp.isEmpty()) throw new CartException("Cart not foud");
        return tmp.get();
    }

    public CouponEntity getUserCoupon(String couponId) {
        Optional<CouponEntity> tmp = this.couponRepository.findById(couponId);
        if(tmp.isEmpty()) throw new CouponException("coupon not foud");
        return tmp.get();
    }

    public CartEntity saveCart(CartEntity cart) {
        return this.cartRepository.save(cart);
    }

    public void saveAllProducts(List<ProductEntity> productEntities) {
        this.productRepository.saveAll(productEntities);
        for(ProductEntity productEntity : productEntities) {
            this.productSearchRepository.save(ProductMapper.toDocument(productEntity));
        }
    }

    public UserEntity getUser(String storeId) throws UserNotExistsException {
        Optional<UserEntity> tmp = userRepository.findById(storeId);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        return tmp.get();
    }


    @Transactional
    public ProductEntity getProduct(Long productId) throws ProductNotFoundException {
        Optional<ProductEntity> tmp = productRepository.findById(productId);
        if(tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        return tmp.get();
    }

    @Transactional
    public CategoryEntity getCategory(Long id) throws CategoryException {
        Optional<CategoryEntity> tmp = productCategoryRepository.findById(id);
        if(tmp.isEmpty()) throw new CategoryException("Category not found");
        return tmp.get();
    }

    @Transactional
    public WishlistEntity getUserWishlist(String username) throws UserNotExistsException {
        Optional<WishlistEntity> tmp = this.wishlistRepository.findByUser(username);
        if(tmp.isEmpty()) throw new UserNotExistsException("User not found");
        return tmp.get();
    }

    @Transactional
    public AuctionEntity getAuction(String auctionId) throws AuctionException {
        Optional<AuctionEntity> tmp = this.auctionRepository.findByAuctionId(auctionId);
        if(tmp.isEmpty()) throw new AuctionException("Auction not found");
        return tmp.get();
    }

    @Transactional
    public AuctionEntity saveAuction(AuctionEntity auction) {
        return this.auctionRepository.save(auction);
    }
}
