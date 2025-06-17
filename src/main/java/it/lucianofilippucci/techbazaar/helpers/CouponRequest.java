package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.entities.CategoryEntity;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CouponRequest {

    @JsonProperty("couponId")
    private String couponId;
    @JsonGetter
    public String getCouponId() {return couponId;}
    @JsonSetter
    public void setCouponId(String couponId) {this.couponId = couponId;}

    @JsonProperty("code")
    private String code;
    @JsonGetter
    public String getCode() {return code;}
    @JsonSetter
    public void setCode(String code) {this.code = code;}

    @JsonProperty("discount")
    private int discount;
    @JsonGetter
    public int getDiscount() {return discount;}
    @JsonSetter
    public void setDiscount(int discount) {this.discount = discount;}

    @JsonProperty("valid")
    private boolean valid;
    @JsonGetter
    public boolean isValid() {return valid;}
    @JsonSetter
    public void setValid(boolean valid) {this.valid = valid;}

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    @JsonGetter
    public LocalDateTime getCreatedAt() {return createdAt;}
    @JsonSetter
    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
    @JsonGetter
    public LocalDateTime getUpdatedAt() {return updatedAt;}
    @JsonSetter
    public void setUpdatedAt(LocalDateTime updatedAt) {this.updatedAt = updatedAt;}

    @JsonProperty("expire_at")
    private LocalDateTime expireAt;
    @JsonGetter
    public LocalDateTime getExpireAt() {return expireAt;}
    @JsonSetter
    public void setExpireAt(LocalDateTime expireAt) {this.expireAt = expireAt;}

    @JsonProperty("affected_category")
    private Long affectedCategory;
    @JsonGetter
    public Long getAffectedCategory() {return affectedCategory;}
    @JsonSetter
    public void setAffectedCategory(Long affectedCategory) {this.affectedCategory = affectedCategory;}

    @JsonProperty("affected_store")
    private String affectedStore;
    @JsonGetter
    public String getAffectedStore() {return affectedStore;}
    @JsonSetter
    public void setAffectedStore(String affectedStore) {this.affectedStore = affectedStore;}


    @JsonProperty("created_by")
    private String createdBy;
    @JsonGetter
    public String getCreatedBy() {return createdBy;}
    @JsonSetter
    public void setCreatedBy(String createdBy) {this.createdBy = createdBy;}

}
