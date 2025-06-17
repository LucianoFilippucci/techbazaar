package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Getter
@Setter
public class SmartRingSpecs extends ProductSpecs {

    public SmartRingSpecs() {
        super("smartring");
    }

    @Field(type = FieldType.Text)
    private String color;
    @Field(type = FieldType.Integer)
    private int ringSize;
}
