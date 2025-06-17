package it.lucianofilippucci.techbazaar.helpers.DTO;


import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.CartUpdateType;
import lombok.Data;

@Data
public class UpdateCartRequest {
    @JsonProperty("updateType")
    private CartUpdateType updateType;
    @JsonGetter
    public CartUpdateType getUpdateType() {return updateType;}
    @JsonSetter
    public void setUpdateType(CartUpdateType updateType) {this.updateType = updateType;}

    @JsonProperty("productId")
    private Long productId;
    @JsonGetter
    public Long getProductId() {return productId;}
    @JsonSetter
    public void setProductId(Long productId) {this.productId = productId;}

    @JsonProperty("modelId")
    private String modelId;
    @JsonGetter
    public String getModelId() {return modelId;}
    @JsonSetter
    public void setModelId(String modelId) {this.modelId = modelId;}


    @JsonProperty("qty")
    private Integer qty;
    @JsonGetter
    public Integer getQty() {return qty;}
    @JsonSetter
    public void setQty(Integer qty) {this.qty = qty;}

}
