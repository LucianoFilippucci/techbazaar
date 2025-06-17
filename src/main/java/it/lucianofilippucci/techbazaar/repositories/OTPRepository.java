package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.OTPEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OTPRepository extends JpaRepository<OTPEntity, Long> {
    Optional<OTPEntity> findByOtpAndUser(Integer otp, UserEntity user);
}
