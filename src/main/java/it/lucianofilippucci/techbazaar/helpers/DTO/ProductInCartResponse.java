package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductInCartResponse {
    @JsonProperty("productId")
    private Long productId;
    @JsonGetter
    public Long getProductId() {return productId;}
    @JsonSetter
    public void setProductId(Long productId) {this.productId = productId;}

    @JsonProperty("model")
    private ProductSpecs model;
    @JsonGetter
    public ProductSpecs getModel() {return model;}
    @JsonSetter
    public void setModel(ProductSpecs model) {this.model = model;}


    @JsonProperty("unitary-price")
    private BigDecimal unitaryPrice;
    @JsonGetter
    public BigDecimal getUnitaryPrice() {return unitaryPrice;}
    @JsonSetter
    public void setUnitaryPrice(BigDecimal unitaryPrice) {this.unitaryPrice = unitaryPrice;}

    @JsonProperty("quantity")
    private Integer quantity;
    @JsonGetter
    public Integer getQuantity() {return quantity;}
    @JsonSetter
    public void setQuantity(Integer quantity) {this.quantity = quantity;}

    @JsonProperty("total-price")
    private BigDecimal totalPrice;
    @JsonGetter
    public BigDecimal getTotalPrice() {return totalPrice;}
    @JsonSetter
    public void setTotalPrice(BigDecimal totalPrice) {this.totalPrice = totalPrice;}

    @JsonProperty("product-name")
    private String productName;
    @JsonGetter
    public String getProductName() {return productName;}
    @JsonSetter
    public void setProductName(String productName) {this.productName = productName;}

    @JsonProperty("seller-name")
    private String sellerName;
    @JsonGetter
    public String getSellerName() {return sellerName;}
    @JsonSetter
    public void setSellerName(String sellerName) {this.sellerName = sellerName;}
}
