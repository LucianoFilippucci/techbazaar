package it.lucianofilippucci.techbazaar.entities;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import it.lucianofilippucci.techbazaar.helpers.AuctionBid;
import it.lucianofilippucci.techbazaar.helpers.AuctionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "auction")
public class AuctionEntity {
    @Id
    @Column(name = "id", nullable = false, unique = true)
    private String auctionId;

    @Column(name = "start_price", nullable = false)
    private BigDecimal startPrice;

    @Column(name = "final_price", nullable = false)
    private BigDecimal finalPrice;

    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDateTime endDate;

    @Column(name = "status", nullable = false)
    private AuctionStatus status;

    @Column(name = "model_id", nullable = false)
    private String modelId;

    @Column(name = "version")
    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    @ManyToOne
    @JoinColumn(name = "store_id", nullable = false)
    private UserEntity store;

    @ManyToOne
    @JoinColumn(name = "winner_id")
    private UserEntity winner;


    @Column(name = "bids", columnDefinition = "jsonb")
    @Type(JsonBinaryType.class)
    @JdbcTypeCode(SqlTypes.JSON)
    private List<AuctionBid> bids;

    @Column(name = "wishlists", columnDefinition = "jsonb")
    @Type(JsonBinaryType.class)
    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> wishlistedBy;
}
