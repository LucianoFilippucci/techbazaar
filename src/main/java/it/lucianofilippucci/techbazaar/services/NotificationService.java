package it.lucianofilippucci.techbazaar.services;

import io.mailtrap.model.request.emails.MailtrapMail;
import it.lucianofilippucci.techbazaar.entities.Notification.MessageModel;
import it.lucianofilippucci.techbazaar.entities.Notification.RoomEntity;
import it.lucianofilippucci.techbazaar.entities.ProductEntity;
import it.lucianofilippucci.techbazaar.entities.UserEntity;
import it.lucianofilippucci.techbazaar.helpers.CreateRoomRequest;
import it.lucianofilippucci.techbazaar.helpers.GenerateUUID;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.NotificationType;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.UserNotification;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.RoomNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UsernameNotFoundException;
import it.lucianofilippucci.techbazaar.repositories.ProductRepository;
import it.lucianofilippucci.techbazaar.repositories.RoomRepository;
import it.lucianofilippucci.techbazaar.repositories.UserRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.text.html.Option;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    private final UserService userService;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final MailerService mailerService;

    public NotificationService(UserService userService, RoomRepository roomRepository, UserRepository userRepository, ProductRepository productRepository, SimpMessagingTemplate messagingTemplate, MailerService mailerService) {
        this.userService = userService;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.messagingTemplate = messagingTemplate;
        this.mailerService = mailerService;
    }

    @Transactional
    public String createRoom(CreateRoomRequest request, String requesterId) throws UsernameNotFoundException, ProductNotFoundException {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(requesterId);
        if(tmp.isEmpty()) throw new UsernameNotFoundException("User not found");
        UserEntity user = tmp.get();

        tmp = this.userRepository.findById(request.getStoreId());
        if(tmp.isEmpty()) throw new UsernameNotFoundException("Store not found");
        UserEntity store = tmp.get();

        Optional<ProductEntity> tmp2 = this.productRepository.findById(request.getProductId());
        if(tmp2.isEmpty()) throw new ProductNotFoundException("Product not found");
        ProductEntity product = tmp2.get();


        RoomEntity room = new RoomEntity();
        room.setCreatedAt(LocalDateTime.now());
        room.setRoomId(GenerateUUID.generateUUIDWithoutTimestamp());
        room.setUpdateAt(LocalDateTime.now());
        room.setUserName(user.getUsername());
        room.setStoreName(store.getUsername());

        MessageModel message = request.getMessage();
        message.setRead(false);
        message.setSentAt(LocalDateTime.now());
        message.setMessageId(GenerateUUID.generateUUIDWithoutTimestamp());


        if(request.getOrderRelated())
            room.setOrderId(request.getOrderId());

        room.setMessages(List.of(message));
        this.roomRepository.save(room);

        return room.getRoomId();
    }

    @Transactional
    public RoomEntity getRoom(String roomId, String userId) throws UsernameNotFoundException, RoomNotFoundException, UnauthorizedAccess {
        Optional<UserEntity> tmp = this.userRepository.findByUsername(userId);
        if(tmp.isEmpty()) throw new UsernameNotFoundException("User not found");
        UserEntity user = tmp.get();
        Optional<RoomEntity> tmp2 = this.roomRepository.findByRoomId(roomId);
        if(tmp2.isEmpty()) throw new RoomNotFoundException("Room not found");
        RoomEntity room = tmp2.get();

        if(!userId.equals(room.getUserName()) || !userId.equals(room.getStoreName()))
            throw new UnauthorizedAccess("You are not authorized to view this room");
        return room;
    }

    @Transactional
    public void sendMessage(MessageModel model) throws RoomNotFoundException,UnauthorizedAccess, UsernameNotFoundException {
        Optional<RoomEntity> tmp = this.roomRepository.findByRoomId(model.getRoomId());
        UserNotification notification = new UserNotification();
        String message = "";
        int error = 0;
        notification.setType(NotificationType.CHAT_NOTIFICATION);

        if(tmp.isEmpty()) {
            notification.setType(NotificationType.ERROR_NOTIFICATION);
            notification.setMessage("Room not found");
            notification.setCode(1);
            this.sendNotification(notification, model.getSender(), false, "", null);
            return;
        }

        RoomEntity room = tmp.get();

        Optional<UserEntity> tmp2 = this.userRepository.findById(room.getStoreName());
        if (tmp2.isEmpty()) {
            notification.setType(NotificationType.ERROR_NOTIFICATION);
            notification.setMessage("Store not found");
            notification.setCode(2);
            this.sendNotification(notification, model.getSender(), false, "", null);
            return;
        }

        Optional<UserEntity> tmp3 = this.userRepository.findById(room.getUserName());
        if (tmp3.isEmpty()) {
            notification.setType(NotificationType.ERROR_NOTIFICATION);
            notification.setMessage("User not found");
            notification.setCode(3);
            return;
        }

        if (!model.getSender().equals(room.getUserName()) && !model.getSender().equals(room.getStoreName())) {
            notification.setType(NotificationType.ERROR_NOTIFICATION);
            notification.setMessage("You are not authorized to view this room");
            notification.setCode(4);
            this.sendNotification(notification, model.getSender(), false, "", null);
            return;
        }

        model.setMessageId(GenerateUUID.generateUUIDWithoutTimestamp());
        model.setSentAt(LocalDateTime.now());
        room.getMessages().add(model);
//        room.setStoreName(tmp2.get().getUsername());
//        room.setUserName(tmp3.get().getUsername());


        String sendTo = model.getSender().equals(room.getUserName()) ? tmp3.get().getUsername() : tmp2.get().getUsername();
        messagingTemplate.convertAndSend("/topic/chat/" + room.getRoomId(), model);
        notification.setMessage(sendTo.equals(tmp3.get().getUsername()) ? "Your message has been sent" : "You received a Notification");
        notification.setCode(0);
        room.setRoomId(room.getRoomId());
        this.sendNotification(notification, sendTo, false, tmp3.get().getEmail(), null);
        this.roomRepository.save(room);
        return;
    }

    public void sendNotification(UserNotification notification, String sendTo, boolean sendMail, String receiverMail, MailtrapMail mail) {
        messagingTemplate.convertAndSendToUser(
                sendTo,
                "/queue/notifications",
                notification
        );

        if(sendMail) {
            this.mailerService.sendNotification(sendTo, receiverMail, mail);
        }
    }
}
