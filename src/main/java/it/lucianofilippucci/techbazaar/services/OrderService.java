package it.lucianofilippucci.techbazaar.services;

import it.lucianofilippucci.techbazaar.entities.*;
import it.lucianofilippucci.techbazaar.helpers.*;
import it.lucianofilippucci.techbazaar.helpers.DTO.OrderResponse;
import it.lucianofilippucci.techbazaar.helpers.DTO.ProductInCartResponse;
import it.lucianofilippucci.techbazaar.helpers.DTO.UpdateCartRequest;
import it.lucianofilippucci.techbazaar.helpers.DTO.UpdateOrderRequest;
import it.lucianofilippucci.techbazaar.helpers.Interfaces.Product.ProductSpecs;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.NotificationType;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.UserNotification;
import it.lucianofilippucci.techbazaar.helpers.exceptions.*;
import it.lucianofilippucci.techbazaar.repositories.StoreOrderRepository;
import it.lucianofilippucci.techbazaar.repositories.UserAddressRepository;
import it.lucianofilippucci.techbazaar.repositories.UserOrderRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class OrderService {

    private final StoreOrderRepository storeOrderRepository;
    private final UserOrderRepository userOrderRepository;
    private final UnifiedAccessObject unifiedAccessObject;
    private final CartService cartService;
    private final UserAddressRepository userAddressRepository;
    private final NotificationService notificationService;

    public OrderService(StoreOrderRepository storeOrderRepository, UserOrderRepository userOrderRepository, UnifiedAccessObject unifiedAccessObject, CartService cartService, UserAddressRepository userAddressRepository, NotificationService notificationService) {
        this.storeOrderRepository = storeOrderRepository;
        this.userOrderRepository = userOrderRepository;
        this.unifiedAccessObject = unifiedAccessObject;
        this.cartService = cartService;
        this.userAddressRepository = userAddressRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ComposedResult<OrderResponse> newOrder(String user, Long addressId, String notes) {
        UserEntity userEntity = null;
        CartEntity cart = null;
        Map<UserEntity, StoreOrderDetails> storeDetailsMap = new HashMap<>();

        BigDecimal userTotalPrice = BigDecimal.ZERO;

        List<ProductEntity> productList = new ArrayList<>();



        try {
            userEntity = this.unifiedAccessObject.getUser(user);
            cart = this.cartService.getFullCartEntity(user);
            if(cart == null)
                return new ComposedResult<>(null, true, 200, 0);

        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 1);
        } catch (CartException e ) {
            return new ComposedResult<>(null, false, 404, 2);
        }

        String orderId = GenerateUUID.generateUUIDWithoutTimestamp();

        UserOrderEntity order = new UserOrderEntity();
        UserOrderDetails userOrderDetails = new UserOrderDetails();
        order.setUser(userEntity);
        order.setOrderId(orderId);

        for(ProductInCartEntity pic : cart.getProductsInCart()) {
            try {
                ProductEntity product = this.unifiedAccessObject.getProduct(pic.getProductId());
                productList.add(product);
                if(storeDetailsMap.containsKey(product.getStore())) {
                    StoreOrderDetails storeDetails = storeDetailsMap.get(product.getStore());
                    storeDetails.getProductInCart().add(pic);
                    storeDetails.setTotalPrice(storeDetails.getTotalPrice().add(pic.getPrice().multiply(BigDecimal.valueOf(pic.getQuantity()))));
                } else {
                    StoreOrderDetails storeDetails = new StoreOrderDetails();
                    storeDetails.setOrderDate(LocalDateTime.now());
                    storeDetails.setStoreId(product.getStore().getUsername());
                    storeDetails.setTotalPrice(pic.getPrice().multiply(BigDecimal.valueOf(pic.getQuantity())));
                    storeDetails.setProductInCart(List.of(pic));
                    storeDetails.setId(GenerateUUID.generateUUIDWithoutTimestamp());
                    storeDetailsMap.put(product.getStore(), storeDetails);

                }

                userTotalPrice = userTotalPrice.add(pic.getPrice().multiply(BigDecimal.valueOf(pic.getQuantity())));
                userOrderDetails.getProducts().add(this.entityToResponse(pic, product));

                for(ProductSpecs spec : product.getTechnicalDetails()) {
                    if(spec.getModelId().equals(pic.getModelId())) {
                        spec.setQuantity(spec.getQuantity() - pic.getQuantity());
                        spec.setSold(spec.getSold() + pic.getQuantity());
                        product.setUpdatedAt(LocalDate.now());
                        productList.add(product);
                    }

                }
            } catch (ProductNotFoundException e) {
                return new ComposedResult<>(null, false, 404, 3);
            }
        }

        userOrderDetails.setOrderTotal(userTotalPrice);
        order.setStatus(OrderStatusEnum.PREPARING);
        order.setOrderDetails(userOrderDetails);
        order.setOrderTotal(userTotalPrice);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setTrackingCode("");
        UserAddressEntity userAddressEntity = null;
        if(addressId == -1)
            userAddressEntity = this.userAddressRepository.findByDefaultAddressIsTrueAndUser(userEntity);
        else {
            try {
                Optional<UserAddressEntity> tmp = this.userAddressRepository.findById(addressId);
                if (tmp.isEmpty()) throw new AddressNotExistsException("Address not found");
                userAddressEntity = tmp.get();
            } catch (AddressNotExistsException e) {
                return new ComposedResult<>(null, false, 404, 3);
            }
        }
        order.setShippingAddress(userAddressEntity);
        order.setExpress("");
        order.setNote(notes);
        order = this.userOrderRepository.saveAndFlush(order);
        UserOrderEntity finalOrder = order;
        storeDetailsMap.forEach((UserEntity store, StoreOrderDetails details) -> {
            StoreOrder storeOrder = new StoreOrder();
            storeOrder.setOrderId(GenerateUUID.generateUUIDWithoutTimestamp());
            storeOrder.setUserOrder(finalOrder);
            storeOrder.setCreatedAt(LocalDateTime.now());
            storeOrder.setUpdatedAt(LocalDateTime.now());
            storeOrder.setOrderDetails(details);
            storeOrder.setOrderTotal(details.getTotalPrice());
            storeOrder.setStore(store);
            this.storeOrderRepository.saveAndFlush(storeOrder);
        });

        this.unifiedAccessObject.saveAllProducts(productList);
        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setOrderId(orderId);
        orderResponse.setOrderTotal(userTotalPrice);
        UpdateCartRequest qq = new UpdateCartRequest();
        qq.setUpdateType(CartUpdateType.CLEAR_CART);
        try {
            this.cartService.updateCart(qq, user);
        } catch (CartException e ) {
            return new ComposedResult<>(orderResponse, true, 500, 400);
        }

        return new ComposedResult<>(orderResponse, true, 201, 0);
    }

    ProductInCartResponse entityToResponse(ProductInCartEntity productInCartEntity, ProductEntity productEntity) {
        ProductInCartResponse productInCartResponse = new ProductInCartResponse();
        productInCartResponse.setProductId(productInCartEntity.getProductId());
        productInCartResponse.setUnitaryPrice(productInCartEntity.getPrice());
        productInCartResponse.setQuantity(productInCartEntity.getQuantity());
        productInCartResponse.setProductName(productEntity.getName());
        AtomicReference<ProductSpecs> modelSpecs = new AtomicReference<>();

        productEntity.getTechnicalDetails().forEach(detail -> {
            if(detail.getModelId().equals(productInCartEntity.getModelId()))
                modelSpecs.set(detail);
        });
        productInCartResponse.setModel(modelSpecs.get());
        productInCartResponse.setSellerName(productInCartResponse.getSellerName());
        return productInCartResponse;
    }

    @Transactional
    public ComposedResult<List<OrderResponse>> getUserOrders(String username, Pageable pageable) {
        try {
            UserEntity user = this.unifiedAccessObject.getUser(username);

            List<UserOrderEntity> orders = this.userOrderRepository.findAllByUser(user, pageable);
            List<OrderResponse> orderResponses = new ArrayList<>();
            for(UserOrderEntity order : orders) {
                OrderResponse orderResponse = new OrderResponse();
                orderResponse.setOrderId(order.getOrderId());
                orderResponse.setOrderTotal(order.getOrderTotal());
                orderResponse.setAddress(order.getShippingAddress().toString());
                orderResponse.setNotes(order.getNote());
                orderResponse.setStatus(order.getStatus());
                orderResponse.setExpress(order.getExpress());
                orderResponse.setCreatedAt(order.getCreatedAt());
                orderResponse.setUpdatedAt(order.getUpdatedAt());
                orderResponse.setTrackingCode(order.getTrackingCode());
                orderResponse.setProducts(order.getOrderDetails().getProducts());
                orderResponses.add(orderResponse);
            }

            return new ComposedResult<>(
                    orderResponses,
                    true,
                    200,
                    0
            );
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 3);
        }
    }

    @Transactional
    public ComposedResult<List<StoreOrder>> getStoreOrders(String username, Pageable pageable) {
        try {
            UserEntity user = this.unifiedAccessObject.getUser(username);
            return new ComposedResult<List<StoreOrder>>(
                    this.storeOrderRepository.findByStore(user, pageable),
                    true,
                    200,
                    0
            );
        }catch (UserNotExistsException e){
            return new ComposedResult<>(null, false, 404, 3);
        }
    }

    @Transactional
    public ComposedResult<StoreOrder> getStoreOrder(String username, String orderId) {
        try {
            UserEntity store = this.unifiedAccessObject.getUser(username);
            Optional<StoreOrder> tmp =  this.storeOrderRepository.findById(orderId);
            if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 5);
            return new ComposedResult<>(
                    tmp.get(),
                    true,
                    200,
                    0
            );
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 3);
        }
    }

    @Transactional
    public ComposedResult<UserOrderEntity> getUserOrder(String username, String orderId) {
        try {
            UserEntity user = this.unifiedAccessObject.getUser(username);
            Optional<UserOrderEntity> tmp =  this.userOrderRepository.findById(orderId);
            if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 5);
            return new ComposedResult<>(
                    tmp.get(),
                    true,
                    200,
                    0
            );
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 3);
        }
    }

    @Transactional
    public ComposedResult<Boolean> updateUserOrder(UpdateOrderRequest request) {
        try {
            //UserEntity user = this.unifiedAccessObject.getUser(username);
            Optional<UserOrderEntity> tmp =  this.userOrderRepository.findById(request.getOrderId());
            if(tmp.isEmpty()) return new ComposedResult<>(null, false, 404, 5);
            UserOrderEntity order = tmp.get();

            UserNotification notification = new UserNotification();
            notification.setFrom("System");


            if(!order.getStatus().equals(request.getStatus())) {
                if(request.getStatus().equals(OrderStatusEnum.SHIPPED)) {
                    order.setStatus(OrderStatusEnum.SHIPPED);
                    order.setTrackingCode(order.getTrackingCode());
                    order.setExpress(order.getExpress());
                    notification.setType(NotificationType.SYSTEM_NOTIFICATION);
                    notification.setMessage("Order " + order.getOrderId() + " has been shipped");
                    notification.setCode(0);
                    this.notificationService.sendNotification(notification, order.getUser().getUsername(), true, order.getUser().getEmail());
                } else if(request.getStatus().equals(OrderStatusEnum.CANCELLED)) {
                    order.setStatus(OrderStatusEnum.CANCELLED);
                    this.notificationService.sendNotification(notification, order.getUser().getUsername(), true, order.getUser().getEmail());
                }
            }
            return new ComposedResult<>(true, true, 200, 0);
        } catch (UserNotExistsException e) {
            return new ComposedResult<>(null, false, 404, 3);
        }
    }
}
