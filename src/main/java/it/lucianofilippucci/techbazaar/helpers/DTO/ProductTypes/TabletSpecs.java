package it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes;

import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TabletSpecs extends ProductSpecs {

    public TabletSpecs() {
        super("tablet");
    }


    private String ram;
    private String rom;
    private String cpu;
    private String color;
    private String os;
    private int height;
    private int width;
    private int depth;
}
