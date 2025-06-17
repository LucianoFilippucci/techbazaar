package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductInCartResponse;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class UserOrderDetails {
    @JsonProperty("order_total")
    private BigDecimal orderTotal;
    @JsonGetter
    public String getOrderTotal() {return orderTotal.toString();}
    @JsonSetter
    public void setOrderTotal(BigDecimal orderTotal) {this.orderTotal = orderTotal;}

    @JsonProperty("products")
    private List<ProductInCartResponse> products = new ArrayList<ProductInCartResponse>();
}
