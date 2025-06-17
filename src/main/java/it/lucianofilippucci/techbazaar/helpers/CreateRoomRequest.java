package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.entities.Notification.MessageModel;
import lombok.Data;

@Data
public class CreateRoomRequest {
    @JsonProperty("storeId")
    private String storeId;
    @JsonGetter
    public String getStoreId() {return storeId;}
    @JsonSetter
    public void setStoreId(String storeId) {this.storeId = storeId;}

    @JsonProperty("productId")
    private Long productId;
    @JsonGetter
    public Long getProductId() {return productId;}
    @JsonSetter
    public void setProductId(Long productId) {this.productId = productId;}

    @JsonProperty("orderId")
    private String orderId;
    @JsonGetter
    public String getOrderId() {return orderId;}
    @JsonSetter
    public void setOrderId(String orderId) {this.orderId = orderId;}

    @JsonProperty("orderRelated")
    private Boolean orderRelated;
    @JsonGetter
    public Boolean getOrderRelated() {return orderRelated;}
    @JsonSetter
    public void setOrderRelated(Boolean orderRelated) {this.orderRelated = orderRelated;}


    @JsonProperty("message")
    private MessageModel message;
    @JsonGetter
    public MessageModel getMessage() {return message;}
    @JsonSetter
    public void setMessage(MessageModel message) {this.message = message;}

}
