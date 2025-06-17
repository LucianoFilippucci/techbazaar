package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.math.BigDecimal;


public class SmartWatchSpecs extends ProductSpecs {

    public SmartWatchSpecs() {
        super("smartwatch");
    }



    @JsonProperty("model")
    @Field(type = FieldType.Text)
    private String model; // 45mm, 40mm etc...
    @JsonGetter
    public String getModel() {return model;}
    @JsonSetter
    public void setModel(String model) {this.model = model;}

    @JsonProperty("color")
    @Field(type = FieldType.Text)
    private String color;
    @JsonGetter
    public String getColor() {return color; }
    @JsonSetter
    public void setColor(String color) {this.color = color;}

    @JsonProperty("cellular")
    @Field(type = FieldType.Boolean)
    private boolean cellular;
    @JsonGetter
    public boolean isCellular() {return cellular;}
    @JsonSetter
    public void setCellular(boolean cellular) {this.cellular = cellular;}

    @JsonProperty("os")
    @Field(type = FieldType.Text)
    private String os;
    @JsonGetter
    public String getOs() {return os;}
    @JsonSetter
    public void setOs(String os) {this.os = os;}

}
