package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

public class ProductVariantResponse {

    @JsonProperty("id")
    private Long id;
    @JsonGetter
    public Long getId() { return id; }
    @JsonSetter
    public void setId(Long id) { this.id = id; }

    @JsonProperty("price")
    private BigDecimal price;
    @JsonGetter
    public BigDecimal getPrice() { return this.price; }
    @JsonSetter
    public void setPrice(BigDecimal price) { this.price = price; }

    @JsonProperty("quantity")
    private int quantity;
    @JsonGetter
    public int getQuantity() { return this.quantity; }
    @JsonSetter
    public void setQuantity(int quantity) { this.quantity = quantity; }

    @JsonProperty("sold")
    private int sold;
    @JsonGetter
    public int getSold() { return this.sold; }
    @JsonSetter
    public void setSold(int sold) { this.sold = sold; }

    @JsonProperty("iva")
    private int iva;
    @JsonGetter
    public int getIva() { return this.iva; }
    @JsonSetter
    public void setIva(int iva) { this.iva = iva; }

    @JsonProperty("productSpecs")
    private ProductSpecs productSpecs;
    @JsonGetter
    public ProductSpecs getProductSpecs() { return this.productSpecs; }
    @JsonSetter
    public void setProductSpecs(ProductSpecs productSpecs) { this.productSpecs = productSpecs; }
}
