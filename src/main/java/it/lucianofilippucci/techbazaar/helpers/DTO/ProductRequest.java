package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.entities.CategoryEntity;
import it.lucianofilippucci.techbazaar.entities.SubCategoryEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes.ProductVariantResponse;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProductRequest {
    @JsonProperty("productId")
    private Long productId;
    @JsonGetter
    public Long getProductId() { return this.productId; }
    @JsonSetter
    public void setProductId(Long productId) { this.productId = productId; }

    @JsonProperty("productName")
    private String productName;
    @JsonGetter
    public String getProductName() { return this.productName; }
    @JsonSetter
    public void setProductName(String productName) { this.productName = productName; }

    @JsonProperty("productDescription")
    private String productDescription;
    @JsonGetter
    public String getProductDescription() { return this.productDescription; }
    @JsonSetter
    public void setProductDescription(String productDescription) { this.productDescription = productDescription; }

    @JsonProperty("createdAt")
    private LocalDate createdAt;
    @JsonGetter
    public LocalDate getCreatedAt() { return this.createdAt; }
    @JsonSetter
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    @JsonProperty("updatedAt")
    private LocalDate updatedAt;
    @JsonGetter
    public LocalDate getUpdatedAt() { return this.updatedAt; }
    @JsonSetter
    public void setUpdatedAt(LocalDate updatedAt) { this.updatedAt = updatedAt; }

    @JsonProperty("category")
    private Long category;
    @JsonGetter
    public Long getCategory() { return this.category; }
    @JsonSetter
    public void setCategory(Long category) { this.category = category; }

    @JsonProperty("subCategory")
    private Long subCategory;
    @JsonGetter
    public Long getSubCategory() { return this.subCategory; }
    @JsonSetter
    public void setSubCategory(Long subCategory) { this.subCategory = subCategory; }

    @JsonProperty("productVariants")
    private List<ProductSpecs> productVariants;
    @JsonGetter
    public List<ProductSpecs> getProductVariants() { return this.productVariants; }
    @JsonSetter
    public void setProductVariants(List<ProductSpecs> productVariants) { this.productVariants = productVariants; }
}
