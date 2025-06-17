package it.lucianofilippucci.techbazaar.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users", schema = "public")
public class UserEntity {


    @Id
    @Column(name = "username", nullable = false, unique = true, length = 255)
    private String username;

    @Column(name = "email", nullable = false, unique = false, length = 255)
    private String email;

    @Column(name = "password", nullable = false, unique = false, length = 255)
    @JsonIgnore
    private String password;

    @Column(name = "provider", length = 255)
    @JsonIgnore
    private String provider;

    @Column(name = "provider_id", length = 255)
    @JsonIgnore
    private String providerId;

    @Column(name = "cart_id", nullable = false, length = 255)
    @JsonIgnore
    private String cartId;

    @Column(name = "partita_iva", nullable = true, length = 11)
    private String partitaIva;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @JsonIgnore
    private Set<RolesEntity> roles;


    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<UserSessionEntity> sessions;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<UserAddressEntity> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<OTPEntity> otps = new ArrayList<>();

    @OneToMany(mappedBy = "store", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @JsonIgnore
    private List<ProductEntity> products = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ProductReviewEntity> productReviews = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<UserOrderEntity> userOrders = new ArrayList<>();


    @OneToMany(mappedBy = "store", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<StoreOrder> storeOrderDetails = new ArrayList<>();

    @OneToMany(mappedBy = "affectedStore", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<CouponEntity> coupons = new ArrayList<>();

    @OneToMany(mappedBy = "store", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<AuctionEntity> auctions = new ArrayList<>();

    @OneToMany(mappedBy = "winner", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<AuctionEntity> auctionWon= new ArrayList<>();
}
