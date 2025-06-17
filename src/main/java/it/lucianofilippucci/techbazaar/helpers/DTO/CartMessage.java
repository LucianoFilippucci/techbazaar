package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

import java.math.BigDecimal;

@Data
@Builder
public class CartMessage {
    @JsonProperty("productId")
    private Long productId;
    @JsonGetter
    public Long getProductId() {return productId;}
    @JsonSetter
    public void setProductId(Long productId) {this.productId = productId;}

    @JsonProperty("productName")
    private String productName;
    @JsonGetter
    public String getProductName() {return productName;}
    @JsonSetter
    public void setProductName(String productName) {this.productName = productName;}

    @JsonProperty("messageType")
    private CartMessageType messageType;
    @JsonGetter
    public CartMessageType getMessageType() {return messageType;}
    @JsonSetter
    public void setMessageType(CartMessageType messageType) {this.messageType = messageType;}

    @JsonProperty("oldPrice")
    private BigDecimal oldPrice;
    @JsonGetter
    public BigDecimal getOldPrice() {return oldPrice;}
    @JsonSetter
    public void setOldPrice(BigDecimal oldPrice) {this.oldPrice = oldPrice;}

    @JsonProperty("newPrice")
    private BigDecimal newPrice;
    @JsonGetter
    public BigDecimal getNewPrice() {return newPrice;}
    @JsonSetter
    public void setNewPrice(BigDecimal newPrice) {this.newPrice = newPrice;}


}
