package it.lucianofilippucci.techbazaar.entities;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Document(collection = "user_cart")
public class CartEntity {

    @MongoId
    @Indexed(unique = true)
    private String cartId;

    @Indexed(unique = true)
    private String username;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> coupons;

    private List<ProductInCartEntity> productsInCart = new ArrayList<>();

}
