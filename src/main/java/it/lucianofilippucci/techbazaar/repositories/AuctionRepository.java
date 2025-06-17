package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.AuctionEntity;
import it.lucianofilippucci.techbazaar.helpers.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuctionRepository extends JpaRepository<AuctionEntity, String> {

    List<AuctionEntity> findByStatus(AuctionStatus auctionStatus);
    Optional<AuctionEntity> findByAuctionId(String id);
}
