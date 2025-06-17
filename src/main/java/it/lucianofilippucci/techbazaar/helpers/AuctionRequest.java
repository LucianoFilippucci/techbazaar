package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AuctionRequest {

    @JsonProperty("auction_id")
    private String auctionId;
    @JsonGetter
    public String getAuctionId() {return auctionId;}
    @JsonSetter
    public void setAuctionId(String auctionId) {this.auctionId = auctionId;}

    @JsonProperty("product_id")
    private Long productId;
    @JsonGetter
    public Long getProductId() {return productId;}
    @JsonSetter
    public void setProductId(Long productId) {this.productId = productId;}

    @JsonProperty("model_id")
    private String modelId;
    @JsonGetter
    public String getModelId() {return modelId;}
    @JsonSetter
    public void setModelId(String modelId) {this.modelId = modelId;}

    @JsonProperty("start_date")
    private LocalDateTime startDate;
    @JsonGetter
    public LocalDateTime getStartDate() {return startDate;}
    @JsonSetter
    public void setStartDate(LocalDateTime startDate) {this.startDate = startDate;}

    @JsonProperty("end_date")
    private LocalDateTime endDate;
    @JsonGetter
    public LocalDateTime getEndDate() {return endDate;}
    @JsonSetter
    public void setEndDate(LocalDateTime endDate) {this.endDate = endDate;}

    @JsonProperty("status")
    private AuctionStatus status;
    @JsonGetter
    public AuctionStatus getStatus() {return status;}
    @JsonSetter
    public void setStatus(AuctionStatus status) {this.status = status;}

    @JsonProperty("starting_price")
    private BigDecimal startingPrice;
    @JsonGetter
    public BigDecimal getStartingPrice() {return startingPrice;}
    @JsonSetter
    public void setStartingPrice(BigDecimal startingPrice) { this.startingPrice = startingPrice;}

    @JsonProperty("winner")
    private String winner;
    @JsonGetter
    public String getWinner() {return winner;}
    @JsonSetter
    public void setWinner(String winner) {this.winner = winner;}

    @JsonProperty("store")
    private String store;
    @JsonGetter
    public String getStore() {return store;}
    @JsonSetter
    public void setStore(String store) {this.store = store;}


}
