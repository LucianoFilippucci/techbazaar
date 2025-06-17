package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AuctionBid {

    @JsonProperty("auction-id")
    private String auctionId;
    @JsonGetter
    public String getAuctionId() {return auctionId;}
    @JsonSetter
    public void setAuctionId(String auctionId) {this.auctionId = auctionId;}

    @JsonProperty("bid-time")
    private LocalDateTime bidTime;
    @JsonGetter
    public LocalDateTime getBidTime() {return bidTime;}
    @JsonSetter
    public void setBidTime(LocalDateTime bidTime) {this.bidTime = bidTime;}

    @JsonProperty("bid-value")
    private BigDecimal bidValue;
    @JsonGetter
    public BigDecimal getBidValue() {return bidValue;}
    @JsonSetter
    public void setBidValue(BigDecimal bidValue) {this.bidValue = bidValue;}

    @JsonProperty("bid-id")
    private String bidId;
    @JsonGetter
    public String getBidId() {return bidId;}
    @JsonSetter
    public void setBidId(String bidId) {this.bidId = bidId;}

    @JsonProperty("user")
    private String user;
    @JsonGetter
    public String getUser() {return user;}
    @JsonSetter
    public void setUser(String user) {this.user = user;}

    @JsonProperty("status")
    private BidStatus status;
    @JsonGetter
    public BidStatus getStatus() {return status;}
    @JsonSetter
    public void setStatus(BidStatus status) {this.status = status;}
}
