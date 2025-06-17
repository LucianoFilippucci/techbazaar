package it.lucianofilippucci.techbazaar.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.util.List;

@Document(collection = "user_liked_review")
@Getter
@Setter
public class UserReviewLikedEntity {
    @MongoId
    private String username;

    private List<ProductReviewEntity> productReviews;

}
