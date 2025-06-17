package it.lucianofilippucci.techbazaar.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductTypes.*;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "product")

public class ProductEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDate updatedAt;

    @ManyToOne
    @JoinColumn(name = "category")
    private CategoryEntity category;

    @ManyToOne
    @JoinColumn(name = "sub_category")
    private SubCategoryEntity subCategory;

    @Column(name = "technical_details", columnDefinition = "jsonb")
    @Type(JsonBinaryType.class)
    @JdbcTypeCode(SqlTypes.JSON)
    private List<ProductSpecs> technicalDetails;


    @ManyToOne
    @JoinColumn(name = "store_id")
    private UserEntity store;


    @OneToMany(mappedBy = "product", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProductReviewEntity> reviews = new ArrayList<>();




//    @Transient
//    private ProductSpecs technicalDetails;

//    @PostLoad
//    public void loadTechnicalDetails() {
//        if(this.technicalDetailsJson != null) {
//            try {
//                ObjectMapper mapper = new ObjectMapper();
//
////                if(this.subCategory.getName().equals("Smartphone")) {
////                    this.technicalDetails = mapper.readValue(technicalDetailsJson, SmartphoneSpecs.class);
////                } else if(this.subCategory.getName().equals("Tablet")) {
////                    this.technicalDetails = mapper.readValue(technicalDetailsJson, TabletSpecs.class);
////                } else if(this.subCategory.getName().equals("Smartwatch")) {
////                    this.technicalDetails = mapper.readValue(technicalDetailsJson, SmartWatchSpecs.class);
////                } else if(this.subCategory.getName().equals("SmartRing")) {
////                    this.technicalDetails = mapper.readValue(this.technicalDetailsJson, SmartRingSpecs.class);
////                } else if(this.category.getName().equals("Computer")) {
////                    this.technicalDetails = mapper.readValue(technicalDetailsJson, ComputerSpecs.class);
////                }
//                this.technicalDetails = mapper.readValue(technicalDetailsJson, ProductSpecs.class);
//
//            }catch (Exception e) {
//                throw new RuntimeException("Technical details could not be loaded: " + e.getMessage());
//            }
//        }
//    }
//
//    @PrePersist
//    @PreUpdate
//    public void serializeSpecs() {
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            String test = mapper.writeValueAsString(this.technicalDetails);
//            this.technicalDetailsJson = mapper.writeValueAsString(this.technicalDetails);
//        } catch (Exception e) {
//            throw new RuntimeException("Technical details could not be serialized: " + e.getMessage());
//        }
//    }
}
