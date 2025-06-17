package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.CouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<CouponEntity, String> {

    List<CouponEntity> findByCreatedBy(String createdBy);
    Optional<CouponEntity> findByCode(String couponCode);

    Optional<CouponEntity> findByCouponId(String couponId);
}
