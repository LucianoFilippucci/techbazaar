package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.StoreOrder;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoreOrderRepository extends JpaRepository<StoreOrder, String> {
    List<StoreOrder> findByStore(UserEntity user, Pageable pageable);
}
