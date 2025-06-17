package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComputerSpecs extends ProductSpecs {

    public ComputerSpecs() {
        super("computer");
    }

    private String cpu;
    private String ram;
    private String hdd;
    private String ssd;
    private String os;
    private String color;
    private String manufacturer;
    private String model;
    private String gpu;
}
