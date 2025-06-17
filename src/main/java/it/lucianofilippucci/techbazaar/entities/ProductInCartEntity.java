package it.lucianofilippucci.techbazaar.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ProductInCartEntity {
    private Long productId;
    private int quantity;
    private BigDecimal price;
    private String modelId;
}
