package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SmartphoneSpecs extends ProductSpecs {

    public SmartphoneSpecs() {
        super("smartphone");
    }

    private String cpu;
    private int ram;
    private int rom;
    private String color;
    private String brand;
    private String model;
    private int width;
    private int height;
    private int depth;
    private String mainCamera;
    private String frontCamera;
    private String additionalCamera;
    private String connectivity;
    private String os;
}
