package it.lucianofilippucci.techbazaar.entities.Notification;

import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "rooms")
@Getter
@Setter
public class RoomEntity {
    @MongoId
    private ObjectId _id;

    private String roomId;
    private String storeName;
    private String userName;

    private LocalDateTime createdAt;
    private LocalDateTime updateAt;


    private String orderId;

    private List<MessageModel> messages = new ArrayList<>();

}
