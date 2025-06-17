package it.lucianofilippucci.techbazaar.repositories;

import it.lucianofilippucci.techbazaar.entities.UserReviewLikedEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserReviewLikedRepository extends MongoRepository<UserReviewLikedEntity, String> {
    Optional<UserReviewLikedEntity> findByUsername(String userId);
}
