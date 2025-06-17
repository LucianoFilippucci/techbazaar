package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
}
