package it.lucianofilippucci.techbazaar.entities;

import it.lucianofilippucci.techbazaar.helpers.AuctionWishlist;
import it.lucianofilippucci.techbazaar.helpers.ProductWishlist;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Document(collection = "user_wishlist")
public class WishlistEntity {

    @MongoId
    private ObjectId id;

    private String user;
    private List<ProductWishlist> products;
    private List<AuctionWishlist> auctions;

}
