package it.lucianofilippucci.techbazaar.entities;

import com.mongodb.annotations.Sealed;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "coupons")
public class CouponEntity {

    @Id
    @Column(name = "coupon_id", nullable = false, unique = true)
    private String couponId;

    @Column(name = "discount", nullable = false)
    private int discount;

    @Column(name = "valid", nullable = false)
    private boolean valid;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "expire_at", nullable = false)
    private LocalDateTime expireAt;

    @ManyToOne
    @JoinColumn(name = "affected_store")
    private UserEntity affectedStore;

    @ManyToOne
    @JoinColumn(name = "affected_category")
    private CategoryEntity affectedCategory;

    @Column(name = "created_by")
    private String createdBy;

}
