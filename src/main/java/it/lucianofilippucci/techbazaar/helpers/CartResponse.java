package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.DTO.CartMessage;
import it.lucianofilippucci.techbazaar.helpers.DTO.CartMessageType;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductInCartResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CartResponse {
    @JsonProperty("products")
    private List<ProductInCartResponse> products;
    @JsonGetter
    public List<ProductInCartResponse> getProducts() {return products;}
    @JsonSetter
    public void setProducts(List<ProductInCartResponse> products) {this.products = products;}

    @JsonProperty("itemsCount")
    private int itemsCount;
    @JsonGetter
    public int getItemsCount() {return itemsCount;}
    @JsonSetter
    public void setItemsCount(int itemsCount) {this.itemsCount = itemsCount;}

    @JsonProperty("cartTotal")
    private BigDecimal cartTotal;
    @JsonGetter
    public BigDecimal getCartTotal() {return cartTotal;}
    @JsonSetter
    public void setCartTotal(BigDecimal cartTotal) {this.cartTotal = cartTotal;}

    @JsonProperty("cartCoupons")
    private List<CouponRequest> cartCoupons;
    @JsonGetter
    public List<CouponRequest> getCartCoupons() {return cartCoupons;}
    @JsonSetter
    public void setCartCoupons(List<CouponRequest> cartCoupons) {this.cartCoupons = cartCoupons;}

    @JsonProperty("cartDiscountedTotal")
    private BigDecimal cartDiscountedTotal;
    @JsonGetter
    public BigDecimal getCartDiscountedTotal() {return cartDiscountedTotal;}
    @JsonSetter
    public void setCartDiscountTotal(BigDecimal cartDiscountTotal) {this.cartDiscountedTotal = cartDiscountTotal;}

    @JsonProperty("cartMessages")
    private List<CartMessage> cartMessages;
    @JsonGetter
    public List<CartMessage> getCartMessages() {return cartMessages;}
    @JsonSetter
    public void setCartMessages(List<CartMessage> cartMessages) {this.cartMessages = cartMessages;}

}
