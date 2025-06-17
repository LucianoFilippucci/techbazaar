package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.AuctionEntity;
import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.helpers.*;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import it.lucianofilippucci.techbazaar.helpers.MailTemplates.MailtrapMailTemplates;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.NotificationType;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.UserNotification;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UserNotExistsException;
import it.lucianofilippucci.techbazaar.repositories.AuctionRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class AuctionService {
    private final AuctionRepository auctionRepository;
    private final UnifiedAccessObject unifiedAccessObject;
    private final NotificationService notificationService;


    public AuctionService(it.lucianofilippucci.techbazaar.repositories.AuctionRepository auctionRepository, UnifiedAccessObject unifiedAccessObject, NotificationService notificationService) {
        this.auctionRepository = auctionRepository;
        this.unifiedAccessObject = unifiedAccessObject;
        this.notificationService = notificationService;
    }

    @Transactional
    public ComposedResult<AuctionRequest> newAuction(AuctionRequest request, String storeName) {
        try {
            UserEntity store = this.unifiedAccessObject.getUser(storeName);
            ProductEntity product = this.unifiedAccessObject.getProduct(request.getProductId());
            for(ProductSpecs spec : product.getTechnicalDetails()) {
                if(spec.getModelId().equals(request.getModelId())) {
                    AuctionEntity auction = new AuctionEntity();
                    auction.setAuctionId(GenerateUUID.generateUUIDWithoutTimestamp());
                    auction.setProduct(product);
                    auction.setModelId(spec.getModelId());
                    auction.setStatus(request.getStartDate().isAfter(LocalDateTime.now()) ? AuctionStatus.NOT_STARTED : AuctionStatus.ACTIVE);
                    auction.setStartDate(request.getStartDate());
                    auction.setEndDate(request.getEndDate());
                    auction.setStore(store);
                    auction.setStartPrice(request.getStartingPrice());
                    auction.setFinalPrice(BigDecimal.ZERO);
                    auction.setBids(new ArrayList<>());
                    auction.setWishlistedBy(new ArrayList<>());
                    auction = auctionRepository.save(auction);


                    request.setAuctionId(auction.getAuctionId());
                    request.setStatus(auction.getStatus());
                    return new ComposedResult<>(request, true, 201, 0);
                }
            }
            return new ComposedResult<>(null, false, 404, 4);
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 400, 1);
        } catch (ProductNotFoundException e) {
            return new ComposedResult<>(null, false, 400, 2);
        }
    }

    @Transactional
    public ComposedResult<AuctionBid> placeBid(String username, AuctionBid bid) {
        Optional<AuctionEntity> tmp = this.auctionRepository.findById(bid.getAuctionId());
        if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 4);
        AuctionEntity auction = tmp.get();
        if(auction.getEndDate().isAfter(LocalDateTime.now())) {
            bid.setBidTime(LocalDateTime.now());
            bid.setUser(username);
            bid.setBidId(GenerateUUID.generateUUIDWithoutTimestamp());
            auction.getBids().add(bid);
            auction = auctionRepository.save(auction);
            bid.setStatus(BidStatus.ACCEPTED);
            return new ComposedResult<>(bid, true, 201, 0);
        } else {
            bid.setStatus(BidStatus.DENIED);
            return new ComposedResult<>(bid, false, 400, 5);
        }
    }



    @Scheduled(fixedRate = 60000)
    protected void checkAuctions() {
        List<AuctionEntity> activeAuctions = auctionRepository.findByStatus(AuctionStatus.ACTIVE);
        List<AuctionEntity> notActiveAuctions = auctionRepository.findByStatus(AuctionStatus.NOT_STARTED);

        if(!activeAuctions.isEmpty()) {
            for(AuctionEntity auction : activeAuctions) {
                if(LocalDateTime.now().isAfter(auction.getEndDate())) {
                    setWinnerAndNotify(auction);
                }
            }
        }

        if(!notActiveAuctions.isEmpty()) {
            for(AuctionEntity auction : notActiveAuctions) {
                if(LocalDateTime.now().isAfter(auction.getStartDate())) {
                    auction.setStatus(AuctionStatus.ACTIVE);
                    auction = this.auctionRepository.save(auction);
                    UserNotification notification = new UserNotification();
                    notification.setFrom("Techbazaar");
                    notification.setMessage("Auction with id " + auction.getAuctionId() + " is now Live!");
                    notification.setType(NotificationType.SYSTEM_NOTIFICATION);
                    for(String user: auction.getWishlistedBy()) {
                        try {
                            UserEntity userEntity = this.unifiedAccessObject.getUser(user);
                            this.notificationService.sendNotification(
                                    notification,
                                    user,
                                    true,
                                    userEntity.getEmail(),
                                    MailtrapMailTemplates.getAuctionEndTemplate(
                                            "Auction Started!",
                                            userEntity.getEmail(),
                                            auction.getAuctionId(),
                                            "Hi, The auction is officially stared and will end at " + auction.getEndDate()
                                    )
                                    );
                        } catch (UserNotExistsException e) {}
                    }
                }
            }
        }
    }

    private void setWinnerAndNotify(AuctionEntity auction) {
        auction.setStatus(AuctionStatus.CLOSED);
        UserEntity winnerUser = null;
        Set<String> uniqueUsers = new HashSet<>();
        for(AuctionBid bid : auction.getBids()) {
            uniqueUsers.add(bid.getUser());
        }
        AuctionBid winnerBid = auction.getBids().get(auction.getBids().size() - 1);

        for(String user : uniqueUsers) {
            UserNotification notification = new UserNotification();
            notification.setFrom("Techbazaar");
            String mailSubject = "";
            String mailBody = "";
            if(user.equals(winnerBid.getUser())) {
                notification.setMessage("Congratulations " + winnerBid.getUser() + " You won the auction  " + "http://localhost:8080/auctions/" + auction.getAuctionId());
                notification.setType(NotificationType.SYSTEM_NOTIFICATION);
                mailSubject = "You Won!";
                mailBody = "Hi, we're glad to annouce that you won the auction";
            } else  {
                notification.setMessage("Sorry but you didn't win the auction  " + "http://localhost:8080/auctions/" + auction.getAuctionId());
                mailSubject = "You didn't win";
                mailSubject = "Hi, Unfortunately you didn't win the auction";

                notification.setType(NotificationType.SYSTEM_NOTIFICATION);
            }

            try {
                UserEntity userEntity = this.unifiedAccessObject.getUser(user);
                if(userEntity.getUsername().equals(winnerBid.getUser())) {
                    winnerUser = userEntity;
                }
                this.notificationService.sendNotification(
                        notification,
                        user,
                        true,
                        userEntity.getEmail(),
                        MailtrapMailTemplates.getAuctionEndTemplate(mailSubject, userEntity.getEmail(), auction.getAuctionId(), mailBody)
                        );
            } catch (UserNotExistsException e) {}


        }

        auction.setWinner(winnerUser);
        auction.setFinalPrice(winnerBid.getBidValue());
        auctionRepository.save(auction);
    }

}
