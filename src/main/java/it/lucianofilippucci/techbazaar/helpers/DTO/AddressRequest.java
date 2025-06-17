package it.lucianofilippucci.techbazaar.helpers.DTO;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddressRequest {
    @JsonProperty("addressId")
    private Long addressId;
    @JsonGetter
    public Long getAddressId() {return addressId;}
    @JsonSetter
    public void setAddressId(Long addressId) {this.addressId = addressId;}

    @JsonProperty("addressName")
    private String addressName;
    @JsonGetter
    public String getAddressName() {return addressName;}
    @JsonSetter
    public void setAddressName(String addressName) {this.addressName = addressName;}

    @JsonProperty("address")
    private String address;
    @JsonGetter
    public String getAddress() {return address;}
    @JsonSetter
    public void setAddress(String address) {this.address = address;}

    @JsonProperty("country")
    private String country;
    @JsonGetter
    public String getCountry() {return country;}
    @JsonSetter
    public void setCountry(String country) {this.country = country;}

    @JsonProperty("state")
    private String state;
    @JsonGetter
    public String getState() {return state;}
    @JsonSetter
    public void setState(String state) {this.state = state;}

    @JsonProperty("city")
    private String city;
    @JsonGetter
    public String getCity() {return city;}
    @JsonSetter
    public void setCity(String city) {this.city = city;}

    @JsonProperty("default")
    private boolean isDefault;
    @JsonGetter
    public boolean isDefault() {return isDefault;}
    @JsonSetter
    public void setDefault(boolean isDefault) {this.isDefault = isDefault;}
}
