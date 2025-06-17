package it.lucianofilippucci.techbazaar.entities;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "store_order_details")
@Getter
@Setter
public class StoreOrderDetails {
    @MongoId
    private String id;

    private String orderId;
    private List<ProductInCartEntity> productInCart;
    private BigDecimal totalPrice;

    private String storeId;
    private LocalDateTime orderDate;
    private String userAddress;
}
