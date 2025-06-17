package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.AuctionEntity;
import it.lucianofilippucci.techbazaar.entities.WishlistEntity;
import it.lucianofilippucci.techbazaar.helpers.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductRequest;
import it.lucianofilippucci.techbazaar.helpers.exceptions.AuctionException;
import it.lucianofilippucci.techbazaar.repositories.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WishlistService {
    private final WishlistRepository wishlistRepository;
    private final UnifiedAccessObject unifiedAccessObject;

    public WishlistService(WishlistRepository wishlistRepository, UnifiedAccessObject unifiedAccessObject) {
        this.wishlistRepository = wishlistRepository;
        this.unifiedAccessObject = unifiedAccessObject;
    }

    @Transactional
    public ComposedResult<Boolean> addProductToWishlist(String user, ProductRequest product, String wishlistId) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(user);
        if(tmp.isEmpty()) return new ComposedResult<>(false, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();

        for(ProductWishlist wishlist : wishlistEntity.getProducts()) {
            if(wishlist.getWishlistId().equals(wishlistId)) {
                wishlist.getProducts().add(product);
                this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(true, true, 200, 0);
            }
        }
        return new ComposedResult<>(false, false, 404, 2);
    }

    @Transactional
    public ComposedResult<Boolean> addAuctionToWishlist(String user, AuctionRequest auction, String wishlistId) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(user);
        if(tmp.isEmpty()) return new ComposedResult<>(false, false, 404, 1);

        try {
            AuctionEntity auctionEntity = this.unifiedAccessObject.getAuction(auction.getAuctionId());
            auctionEntity.getWishlistedBy().add(user);
        } catch (AuctionException e) {
            return new ComposedResult<>(false, false, 500, 500);
        }

        WishlistEntity wishlistEntity = tmp.get();
        for(AuctionWishlist auctionWishlist : wishlistEntity.getAuctions()) {
            if(auctionWishlist.getWishlistId().equals(wishlistId)) {
                auctionWishlist.getAuctions().add(auction);
                this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(true, true, 200, 0);
            }
        }
        return new ComposedResult<>(false, false, 404, 2);
    }

    @Transactional
    public ComposedResult<Boolean> removeProductFromWishlist(String user, ProductRequest product, String wishlistId) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(user);
        if(tmp.isEmpty()) return new ComposedResult<>(false, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();
        for(ProductWishlist wishlist : wishlistEntity.getProducts()) {
            if(wishlist.getWishlistId().equals(wishlistId)) {
                wishlist.getProducts().remove(product);
                this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(true, true, 200, 0);
            }
        }
        return new ComposedResult<>(false, false, 404, 2);
    }

    @Transactional
    public ComposedResult<Boolean> removeAuctionFromWishlist(String user, AuctionRequest auction, String wishlistId) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(user);
        if(tmp.isEmpty()) return new ComposedResult<>(false, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();
        for(AuctionWishlist auctionWishlist : wishlistEntity.getAuctions()) {
            if(auctionWishlist.getWishlistId().equals(wishlistId)) {
                auctionWishlist.getAuctions().remove(auction);
                this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(true, true, 200, 0);
            }
        }
        return new ComposedResult<>(false, false, 404, 2);

    }

    @Transactional
    public ComposedResult<String> newWishlist(String user, String type, String name, WishlistPrivacy privacy) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(user);
        if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();

        switch(type) {
            case "product": {
                for(ProductWishlist wishlist : wishlistEntity.getProducts()) {
                    if(wishlist.getWishlistName().equals(name)) {
                        return new ComposedResult<>(null, false, 400, 2);
                    }
                }
                ProductWishlist newList = new ProductWishlist();
                newList.setWishlistName(name);
                newList.setWishlistId(GenerateUUID.generateUUIDWithoutTimestamp());
                newList.setPrivacy(privacy);
                newList.setProducts(new ArrayList<>());
                wishlistEntity.getProducts().add(newList);
                wishlistEntity = this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(newList.getWishlistId(), true, 201, 0);
            }
            case "auction": {
                for(AuctionWishlist auctionList : wishlistEntity.getAuctions()) {
                    if(auctionList.getWishlistName().equals(name)) {
                        return new ComposedResult<>(null, false, 400, 2);
                    }
                }

                AuctionWishlist newList = new AuctionWishlist();
                newList.setPrivacy(privacy);
                newList.setWishlistName(name);
                newList.setAuctions(new ArrayList<>());
                newList.setWishlistId(GenerateUUID.generateUUIDWithoutTimestamp());
                wishlistEntity.getAuctions().add(newList);
                wishlistEntity = this.wishlistRepository.save(wishlistEntity);
                return new ComposedResult<>(newList.getWishlistId(), true, 201, 0);
            }
            default:
                return new ComposedResult<>(null, false, 400, 5);
        }
    }

    @Transactional
    public ComposedResult<List<ProductWishlist>> getAllUserProductWishlist(String username) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(username);
        if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();
        return new ComposedResult<>(wishlistEntity.getProducts(), true, 200, 0);
    }

    @Transactional
    public ComposedResult<List<AuctionWishlist>> getAllUserAuctionWishlist(String username) {
        Optional<WishlistEntity> tmp =  this.wishlistRepository.findByUser(username);
        if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 1);
        WishlistEntity wishlistEntity = tmp.get();
        return new ComposedResult<>(wishlistEntity.getAuctions(), true, 200, 0);
    }
}
