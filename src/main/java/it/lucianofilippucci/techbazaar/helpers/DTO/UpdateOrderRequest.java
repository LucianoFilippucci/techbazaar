package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.OrderStatusEnum;
import lombok.Data;

@Data
public class UpdateOrderRequest {

    @JsonProperty("orderId")
    private String orderId;
    @JsonGetter
    public String getOrderId() {return orderId;}
    @JsonSetter
    public void setOrderId(String orderId) {this.orderId = orderId;}

    @JsonProperty("trackingCode")
    private String trackingCode;
    @JsonGetter
    public String getTrackingCode() {return trackingCode;}
    @JsonSetter
    public void setTrackingCode(String trackingCode) {this.trackingCode = trackingCode;}

    @JsonProperty("express")
    private String express;
    @JsonGetter
    public String getExpress() {return express;}
    @JsonSetter
    public void setExpress(String express) {this.express = express;}

    @JsonProperty("addressId")
    private Long addressId;
    @JsonGetter
    public Long getAddressId() {return addressId;}
    @JsonSetter
    public void setAddressId(Long addressId) {this.addressId = addressId;}

    @JsonProperty("note")
    private String note;
    @JsonGetter
    public String getNote() {return note;}
    @JsonSetter
    public void setNote(String note) {this.note = note;}

    @JsonProperty("status")
    private OrderStatusEnum status;
    @JsonGetter
    public OrderStatusEnum getStatus() {return status;}
    @JsonSetter
    public void setStatus(OrderStatusEnum status) {this.status = status;}
}
