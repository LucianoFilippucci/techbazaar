package it.lucianofilippucci.techbazaar.helpers.elasticsearch;

import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;

import java.util.List;

public class ProductMapper {
    public static ProductDocument toDocument(ProductEntity productEntity) {
        List<ProductSpecs> spec = productEntity.getTechnicalDetails();

        return ProductDocument.builder()
                .id(productEntity.getId())
                .name(productEntity.getName())
                .description(productEntity.getDescription())
                .type(productEntity.getCategory().getName().toLowerCase())
                .category(productEntity.getCategory().getName())
                .models(productEntity.getTechnicalDetails())
                .date(productEntity.getCreatedAt())
                .build();
    }
}
