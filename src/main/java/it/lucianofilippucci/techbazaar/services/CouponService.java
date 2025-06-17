package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.CartEntity;
import it.lucianofilippucci.techbazaar.entities.CategoryEntity;
import it.lucianofilippucci.techbazaar.entities.CouponEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.helpers.ComposedResult;
import it.lucianofilippucci.techbazaar.helpers.CouponRequest;
import it.lucianofilippucci.techbazaar.helpers.GenerateUUID;
import it.lucianofilippucci.techbazaar.helpers.UnifiedAccessObject;
import it.lucianofilippucci.techbazaar.helpers.exceptions.CartException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.CategoryException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.repositories.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final UnifiedAccessObject unifiedAccessObject;


    public CouponService(CouponRepository couponRepository, UnifiedAccessObject unifiedAccessObject) {
        this.couponRepository = couponRepository;
        this.unifiedAccessObject = unifiedAccessObject;
    }

    @Transactional
    public ComposedResult<CouponRequest> createCoupon(CouponRequest request, String creator) {
        UserEntity user = null;
        UserEntity affectedStore = null;
        CategoryEntity category = null;

        try {
            user = this.unifiedAccessObject.getUser(creator);
            if(request.getAffectedStore() != null)
                affectedStore = this.unifiedAccessObject.getUser(request.getAffectedStore());
            if(request.getAffectedCategory() != null)
                category = this.unifiedAccessObject.getCategory(request.getAffectedCategory());

        } catch (UserNotExistsException e) {
            return new ComposedResult<CouponRequest>(null, false, 404, 1);
        } catch (CategoryException e) {
            return new ComposedResult<CouponRequest>(null, false, 404, 2);
        }

        CouponEntity coupon = new CouponEntity();
        coupon.setCreatedBy(user.getUsername());
        coupon.setCode(request.getCode());
        coupon.setCouponId(GenerateUUID.generateUUIDWithoutTimestamp());
        coupon.setDiscount(request.getDiscount());
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());
        coupon.setExpireAt(request.getExpireAt());
        coupon.setValid(request.isValid());
        if(affectedStore != null)
            coupon.setAffectedStore(affectedStore);
        if(category != null)
            coupon.setAffectedCategory(category);

        coupon = this.couponRepository.save(coupon);
        request.setCouponId(coupon.getCouponId());
        request.setExpireAt(coupon.getExpireAt());
        request.setCreatedAt(coupon.getCreatedAt());
        request.setUpdatedAt(coupon.getUpdatedAt());
        return new ComposedResult<CouponRequest>(request, true, 201, 0);
    }

    @Transactional
    public ComposedResult<List<CouponRequest>> getStoreCoupons(String store) {
        List<CouponEntity> coupons = this.couponRepository.findByCreatedBy(store);
        List<CouponRequest> couponRequests = new ArrayList<CouponRequest>();

        coupons.forEach(coupon -> {
            couponRequests.add(this.unifiedAccessObject.couponToRequest(coupon));
        });

        return new ComposedResult<>(couponRequests, true, 200, 0);
    }

    @Transactional
    public ComposedResult<CouponRequest> useCoupon(String username, String code) {
        UserEntity user = null;
        CartEntity cart = null;
        try {
            user = this.unifiedAccessObject.getUser(username);
            cart = this.unifiedAccessObject.getUserCart(user.getCartId());
        } catch (UserNotExistsException e) {
            return new ComposedResult<CouponRequest>(null, false, 404, 1);
        } catch (CartException e) {
            return new ComposedResult<>(null, false, 404, 2);
        }

        Optional<CouponEntity> tmp = this.couponRepository.findByCouponId(code);
        if(tmp.isEmpty())
            return new ComposedResult<>(null, false, 404, 5);
        CouponEntity coupon = tmp.get();
        if(coupon.isValid() && coupon.getExpireAt().isAfter(LocalDateTime.now())) {
            cart.getCoupons().add(coupon.getCouponId());
            this.unifiedAccessObject.saveCart(cart);
            return new ComposedResult<>(this.unifiedAccessObject.couponToRequest(coupon), true, 200, 0);
        }
        return new ComposedResult<>(null, false, 400, 90);
    }

    @Transactional
    public ComposedResult<Boolean> removeFromCart(String username, String code) {
        UserEntity user = null;
        CartEntity cart = null;
        try {
            user = this.unifiedAccessObject.getUser(username);
            cart = this.unifiedAccessObject.getUserCart(user.getCartId());
            for(String coupon : cart.getCoupons()) {
                CartEntity finalCart = cart;
                this.couponRepository.findByCouponId(coupon).ifPresent(couponEntity -> {
                    if(couponEntity.getCouponId().equals(code)) {
                        finalCart.getCoupons().remove(couponEntity.getCouponId());
                    }
                });
            }
            return new ComposedResult<>(true, true, 200, 0);
        } catch (UserNotExistsException e ) {
            return new ComposedResult<>(null, false, 404, 1);
        } catch (CartException e) {
            return new ComposedResult<>(null, false, 404, 2);
        }
    }

    @Transactional
    public ComposedResult<Boolean> disableCoupon(String username, String coupon) {
        try {
            UserEntity user = this.unifiedAccessObject.getUser(username);
            Optional<CouponEntity> tmp = this.couponRepository.findByCouponId(coupon);
            if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 1);
            CouponEntity couponEntity = tmp.get();
            if(couponEntity.getCreatedBy().equals(user.getUsername())) {
                couponEntity.setValid(false);
                this.couponRepository.save(couponEntity);
                return new ComposedResult<>(null, true, 200, 0);
            } else
                return new ComposedResult<>(null, false, 401, 1);
        } catch (UserNotExistsException e ) {
            return new ComposedResult<>(null, false, 404, 1);
        }
    }

}
