package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.UserAddressEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserAddressRepository extends JpaRepository<UserAddressEntity, Long> {
//    List<UserAddressEntity> findByUserId(String userId);

    UserAddressEntity findByDefaultAddressIsTrue();

    UserAddressEntity findByDefaultAddressIsTrueAndUser(UserEntity user);
}
