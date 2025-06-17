package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.entities.UserOrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserOrderRepository extends JpaRepository<UserOrderEntity, String> {

    List<UserOrderEntity> findAllByUser(UserEntity user, Pageable pageable);
}
