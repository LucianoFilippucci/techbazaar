package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.OrderStatusEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class OrderResponse {
    @JsonProperty("orderId")
    private String orderId;
    @JsonGetter
    public String getOrderId() {return orderId;}

    @JsonProperty("orderTotal")
    private BigDecimal orderTotal;
    @JsonGetter
    public BigDecimal getOrderTotal() {return orderTotal;}
    @JsonSetter
    public void setOrderTotal(BigDecimal orderTotal) {this.orderTotal = orderTotal;}

    @JsonProperty("createdAt")
    private LocalDateTime createdAt;
    @JsonGetter
    public LocalDateTime getCreatedAt() {return createdAt;}
    @JsonSetter
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    @JsonProperty("updatedAt")
    private LocalDateTime updatedAt;
    @JsonGetter
    public LocalDateTime getUpdatedAt() {return updatedAt;}
    @JsonSetter
    public void setUpdatedAt(LocalDateTime updatedAt) {this.updatedAt = updatedAt;}

    @JsonProperty("status")
    private OrderStatusEnum status;
    @JsonGetter
    public OrderStatusEnum getStatus() {return status;}
    @JsonSetter
    public void setStatus(OrderStatusEnum status) {this.status = status;}

    @JsonProperty("notes")
    private String notes;
    @JsonGetter
    public String getNotes() {return notes;}
    @JsonSetter
    public void setNotes(String notes) {this.notes = notes;}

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

    @JsonProperty("address")
    private String address;
    @JsonGetter
    public String getAddress() {return address;}
    @JsonSetter
    public void setAddress(String address) {this.address = address;}


    @JsonProperty("products")
    private List<ProductInCartResponse> products = new ArrayList<>();
    @JsonGetter
    public List<ProductInCartResponse> getProducts() {return products;}
    @JsonSetter
    public void setProducts(List<ProductInCartResponse> products) {this.products = products;}

}
