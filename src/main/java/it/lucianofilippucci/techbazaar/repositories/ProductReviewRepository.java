package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.ProductReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProductReviewRepository extends JpaRepository<ProductReviewEntity, String> {
    List<ProductReviewEntity> findByProductId(final Long productId);
}
