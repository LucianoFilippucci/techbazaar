package it.lucianofilippucci.techbazaar.entities;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import it.lucianofilippucci.techbazaar.helpers.UserOrderDetails;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "store_order")
public class StoreOrder {
    @Id
    @Column(name = "order_id", nullable = false, unique = true)
    private String orderId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "order_total", nullable = false, precision = 10, scale = 2)
    private BigDecimal orderTotal;

    @ManyToOne
    @JoinColumn(name = "user_order_id", nullable = false)
    private UserOrderEntity userOrder;

    @Column(name = "products_list", columnDefinition = "jsonb")
    @Type(JsonBinaryType.class)
    @JdbcTypeCode(SqlTypes.JSON)
    private StoreOrderDetails orderDetails;


    @ManyToOne
    @JoinColumn(name = "store", nullable = false)
    private UserEntity store;
}
