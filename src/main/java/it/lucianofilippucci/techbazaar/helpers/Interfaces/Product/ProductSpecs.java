package it.lucianofilippucci.techbazaar.helpers.Interfaces.Product;

import com.fasterxml.jackson.annotation.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SmartphoneSpecs.class, name = "smartphone"),
        @JsonSubTypes.Type(value = SmartWatchSpecs.class, name = "smartwatch"),
        @JsonSubTypes.Type(value = SmartRingSpecs.class, name = "smartring"),
        @JsonSubTypes.Type(value = ComputerSpecs.class, name = "computer"),
        @JsonSubTypes.Type(value = TabletSpecs.class, name = "tablet")
})
public class ProductSpecs {
    @Setter
    @Getter
    private String type;

    public ProductSpecs(String type) {
        this.type = type;
    }

    @JsonProperty("modelId")
    @Field(type = FieldType.Text)
    private String modelId;
    @JsonGetter
    public String getModelId() {return modelId;}
    @JsonSetter
    public void setModelId(String modelId) {this.modelId = modelId;}


    @JsonProperty("price")
    @Field(type = FieldType.Double)
    private BigDecimal price;
    @JsonGetter
    public BigDecimal getPrice() {return price;}
    @JsonSetter
    public void setPrice(BigDecimal price) {this.price = price;}

    @JsonProperty("iva")
    @Field(type = FieldType.Integer)
    private int iva;
    @JsonGetter
    public int getIva() {return iva;}
    @JsonSetter
    public void setIva(int iva) {this.iva = iva;}

    @JsonProperty("quantity")
    @Field(type = FieldType.Integer)
    private int quantity;
    @JsonGetter
    public int getQuantity() {return quantity;}
    @JsonSetter
    public void setQuantity(int quantity) {this.quantity = quantity;}

    @JsonProperty("sold")
    @Field(type = FieldType.Integer)
    private int sold;
    @JsonGetter
    public int getSold() {return sold;}
    @JsonSetter
    public void setSold(int sold) {this.sold = sold;}
}
