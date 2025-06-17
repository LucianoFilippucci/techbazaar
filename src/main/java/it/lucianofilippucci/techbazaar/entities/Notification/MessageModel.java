package it.lucianofilippucci.techbazaar.entities.Notification;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageModel {
    @JsonProperty("messageId")
    private String messageId;
    @JsonGetter
    public String getMessageId() {return messageId;}
    @JsonSetter
    public void setMessageId(String messageId) {this.messageId = messageId;}

    @JsonProperty("sender")
    private String sender;
    @JsonGetter
    public String getSender() {return sender;}
    @JsonSetter
    public void setSender(String sender) {this.sender = sender;}

    @JsonProperty("sentAt")
    private LocalDateTime sentAt;
    @JsonGetter
    public LocalDateTime getSentAt() {return sentAt;}
    @JsonSetter
    public void setSentAt(LocalDateTime sentAt) {this.sentAt = sentAt;}

    @JsonProperty("read")
    private Boolean read;
    @JsonGetter
    public Boolean getRead() {return read;}
    @JsonSetter
    public void setRead(Boolean read) {this.read = read;}

    @JsonProperty("object")
    private String object;
    @JsonGetter
    public String getObject() {return object;}
    @JsonSetter
    public void setObject(String object) {this.object = object;}

    @JsonProperty("body")
    private String body;
    @JsonGetter
    public String getBody() {return body;}
    @JsonSetter
    public void setBody(String body) {this.body = body;}

    @JsonProperty("roomId")
    private String roomId;
    @JsonGetter
    public String getRoomId() {return roomId;}
    @JsonSetter
    public void setRoomId(String roomId) {this.roomId = roomId;}
}
