package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductRequest;
import lombok.Data;

import java.util.List;

@Data
public class ProductWishlist {
    @JsonProperty("wishlist_id")
    private String wishlistId;
    @JsonGetter
    public String getWishlistId() {return wishlistId;}
    @JsonSetter
    public void setWishlistId(String wishlistId) {this.wishlistId = wishlistId;}

    @JsonProperty("privacy")
    private WishlistPrivacy privacy;
    @JsonGetter
    public WishlistPrivacy getPrivacy() {return privacy;}
    @JsonProperty
    public void setPrivacy(WishlistPrivacy privacy) { this.privacy = privacy;}

    @JsonProperty("products")
    private List<ProductRequest> products;
    @JsonGetter
    public List<ProductRequest> getProducts() {return products;}
    @JsonSetter
    public void setProducts(List<ProductRequest> products) {this.products = products;}

    @JsonProperty("wishlist_name")
    private String wishlistName;
    @JsonGetter
    public String getWishlistName() {return wishlistName;}
    @JsonSetter
    public void setWishlistName(String wishlistName) {this.wishlistName = wishlistName;}
}
