package it.lucianofilippucci.techbazaar.helpers;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

@Data
public class PlaceOrder {
    @JsonProperty("addressId")
    private Long addressId;
    @JsonGetter
    public Long getAddressId() {return addressId;}
    @JsonSetter
    public void setAddressId(Long addressId) {this.addressId = addressId;}

    @JsonProperty("notes")
    private String notes;
    @JsonGetter
    public String getNotes() {return notes;}
    @JsonSetter
    public void setNotes(String notes) {this.notes = notes;}

}
