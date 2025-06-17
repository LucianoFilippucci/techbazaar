package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.entities.ProductReviewEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.entities.UserReviewLikedEntity;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductReviewRequest;
import it.lucianofilippucci.techbazaar.helpers.GenerateUUID;
import it.lucianofilippucci.techbazaar.helpers.UnifiedAccessObject;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ReviewNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.repositories.ProductRepository;
import it.lucianofilippucci.techbazaar.repositories.ProductReviewRepository;
import it.lucianofilippucci.techbazaar.repositories.UserRepository;
import it.lucianofilippucci.techbazaar.repositories.UserReviewLikedRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
public class ProductReviewService {
    private final ProductReviewRepository productReviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserReviewLikedRepository likedUserRepository;

    public ProductReviewService(ProductReviewRepository productReviewRepository, ProductRepository productRepository, UserRepository userRepository, UserReviewLikedRepository likedUserRepository) {
        this.productReviewRepository = productReviewRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.likedUserRepository = likedUserRepository;
    }

    @Transactional
    public List<ProductReviewRequest> getProductReviews(Long productId) throws ProductNotFoundException {
        Optional<ProductEntity> tmp = this.productRepository.findById(productId);
        if (tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductEntity productEntity = tmp.get();
        List<ProductReviewRequest> productReviewRequests = new ArrayList<>();

        this.productReviewRepository.findByProductId(tmp.get().getId()).forEach(productReview -> {
            productReviewRequests.add(entityToDTO(productReview));
        });
        return productReviewRequests;
    }

    private ProductReviewRequest entityToDTO(ProductReviewEntity entity) {
        ProductReviewRequest request = new ProductReviewRequest();
        request.setBody(entity.getReviewBody());
        request.setTitle(entity.getReviewTitle());
        request.setReviewId(entity.getReviewId());
        request.setRating(entity.getRating());
        request.setUsername(entity.getUser().getUsername());
        request.setLikes(entity.getReviewLikes());
        request.setCreatedAt(entity.getCreatedAt());
        request.setUpdatedAt(entity.getUpdatedAt());
        return request;
    }

    @Transactional
    public ProductReviewRequest createProductReview(ProductReviewRequest productReviewRequest, Long productId, String userId) throws ProductNotFoundException, UserNotExistsException {
        Optional<ProductEntity> tmp = this.productRepository.findById(productId);
        if(tmp.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductEntity productEntity = tmp.get();
        ProductReviewEntity review = new ProductReviewEntity();

        Optional<UserEntity> userEntity = this.userRepository.findById(userId);
        if(userEntity.isEmpty()) throw new UserNotExistsException("User not found");

        review.setProduct(productEntity);
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());
        review.setReviewTitle(productReviewRequest.getTitle());
        review.setReviewBody(productReviewRequest.getBody());
        review.setReviewId(GenerateUUID.generateUUIDWithoutTimestamp());
        review.setRating(productReviewRequest.getRating());
        review.setUser(userEntity.get());
        review.setReviewLikes(0);
        review = this.productReviewRepository.save(review);
        productReviewRequest.setCreatedAt(review.getCreatedAt());
        productReviewRequest.setUpdatedAt(productReviewRequest.getUpdatedAt());
        productReviewRequest.setReviewId(review.getReviewId());
        productReviewRequest.setLikes(review.getReviewLikes());
        productReviewRequest.setUsername(userEntity.get().getUsername());
        return productReviewRequest;
    }

    @Transactional
    public void deleteReview(String reviewId, String username) throws ReviewNotFoundException, UnauthorizedAccess, UserNotExistsException {
        Optional<ProductReviewEntity> tmp = this.productReviewRepository.findById(reviewId);
        if(tmp.isEmpty()) throw new ReviewNotFoundException("Review not found");
        ProductReviewEntity review = tmp.get();
        Optional<UserEntity> tmpUser = this.userRepository.findById(username);
        if(tmpUser.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity userEntity = tmpUser.get();

        if(!userEntity.getUsername().equals(review.getUser().getUsername())) throw new UnauthorizedAccess("User not authorized");
        this.productReviewRepository.delete(review);
    }

    @Transactional
    public boolean isReviewLiked(String reviewId, String username) throws ReviewNotFoundException, UserNotExistsException {
        Optional<ProductReviewEntity> tmp = this.productReviewRepository.findById(reviewId);
        if(tmp.isEmpty()) throw new ReviewNotFoundException("Review not found");
        ProductReviewEntity review = tmp.get();
        Optional<UserEntity> tmpUser = this.userRepository.findById(username);
        if(tmpUser.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity userEntity = tmpUser.get();

        Optional<UserReviewLikedEntity> tmp2 = this.likedUserRepository.findById(userEntity.getUsername());
        if(tmp2.isEmpty()) throw new UserNotExistsException("Liked List not found");
        for(ProductReviewEntity t : tmp2.get().getProductReviews()) {
            if(t.getReviewId().equals(reviewId)) return true;
        }
        return false;
    }

    @Transactional
    public boolean likeReview(String reviewId, String username) throws ReviewNotFoundException, UserNotExistsException {
        Optional<ProductReviewEntity> tmp = this.productReviewRepository.findById(reviewId);
        if(tmp.isEmpty()) throw new ReviewNotFoundException("Review not found");
        ProductReviewEntity review = tmp.get();
        Optional<UserEntity> tmpUser = this.userRepository.findById(username);
        if(tmpUser.isEmpty()) throw new UserNotExistsException("User not found");
        UserEntity userEntity = tmpUser.get();
        Optional<UserReviewLikedEntity> tmp2 = this.likedUserRepository.findByUsername(userEntity.getUsername());
        if(tmp2.isEmpty()) throw new UserNotExistsException("User not found");
        UserReviewLikedEntity userReviewLikedEntity = tmp2.get();

        for(ProductReviewEntity t : tmp2.get().getProductReviews()) {
            if(t.getReviewId().equals(reviewId)) {
                tmp2.get().getProductReviews().remove(t);
                this.likedUserRepository.save(userReviewLikedEntity);
                return false;
            }
        }
        userReviewLikedEntity.getProductReviews().add(review);
        this.likedUserRepository.save(userReviewLikedEntity);
        return true;
    }
}
