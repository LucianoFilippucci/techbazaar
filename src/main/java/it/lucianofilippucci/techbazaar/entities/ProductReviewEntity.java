package it.lucianofilippucci.techbazaar.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "product_review", schema = "public")
public class ProductReviewEntity {

    @Id
    @Column(name = "review_id", nullable = false, unique = true)
    private String reviewId;

    @Column(name = "rating", nullable = false)
    private int rating = 0;

    @Column(name = "review_title", nullable = false, length = 50)
    private String reviewTitle;

    @Column(name = "review_body", nullable = false, length = 255)
    private String reviewBody;

    @Column(name = "review_likes", nullable = false)
    private int reviewLikes = 0;

    @Column(name = "review_created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "review_updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private UserEntity user;

}
