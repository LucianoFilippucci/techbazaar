package it.lucianofilippucci.techbazaar.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "user_address")
public class UserAddressEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "address_name", nullable = false, length = 50)
    private String addressName;
    @Column(name = "address", nullable = false, length = 255)
    private String address;
    @Column(name = "country", nullable = false, length = 50)
    private String country;
    @Column(name = "state", nullable = false, length = 50)
    private String state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "city", nullable = false, length = 255)
    private String city;
    @Column(name = "default_address", nullable = false, unique = true)
    private boolean defaultAddress;

    @OneToMany(mappedBy = "shippingAddress", cascade = CascadeType.ALL)
    private List<UserOrderEntity> order;

    @Override
    public String toString() {
        return this.address + ", " + this.city + ", " + this.country + ", " + this.state;
    }
}
