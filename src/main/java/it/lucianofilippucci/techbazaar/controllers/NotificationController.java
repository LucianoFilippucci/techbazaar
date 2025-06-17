package it.lucianofilippucci.techbazaar.controllers;

import it.lucianofilippucci.techbazaar.configuration.security.authentication.AuthContext;
import it.lucianofilippucci.techbazaar.configuration.security.authentication.JwtUtil;
import it.lucianofilippucci.techbazaar.entities.Notification.MessageModel;
import it.lucianofilippucci.techbazaar.entities.Notification.RoomEntity;
import it.lucianofilippucci.techbazaar.helpers.CreateRoomRequest;
import it.lucianofilippucci.techbazaar.helpers.HttpResponse;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.NotificationType;
import it.lucianofilippucci.techbazaar.helpers.NotificationSystem.UserNotification;
import it.lucianofilippucci.techbazaar.helpers.exceptions.ProductNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.RoomNotFoundException;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UnauthorizedAccess;
import it.lucianofilippucci.techbazaar.helpers.exceptions.UsernameNotFoundException;
import it.lucianofilippucci.techbazaar.services.NotificationService;
import it.lucianofilippucci.techbazaar.services.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/api/v1/user/notification")
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;
    private final AuthContext authContext;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationController(NotificationService notificationService, JwtUtil jwtUtil, AuthContext authContext, SimpMessagingTemplate messagingTemplate) {
        this.notificationService = notificationService;
        this.jwtUtil = jwtUtil;
        this.authContext = authContext;
        this.messagingTemplate = messagingTemplate;
    }

    @PreAuthorize("hasRole('USER')")
    @PostMapping("/room/create")
    public ResponseEntity<HttpResponse<String>> generateRoom(@RequestBody CreateRoomRequest request) {
        HttpStatus status = HttpStatus.CREATED;
        int errorCode = 0;
        String roomId = "";

        try {
            roomId = this.notificationService.createRoom(request, jwtUtil.getUsernameFromAccessToken(authContext.getJwt()));
        } catch (UsernameNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 2;
        }

        return ResponseEntity.status(status.value()).body(
                HttpResponse.<String>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(roomId)
                        .build()
        );
    }

    @GetMapping("/room/")
    public ResponseEntity<HttpResponse<RoomEntity>> getRoom(@RequestParam String roomId) {
        HttpStatus status = HttpStatus.OK;
        RoomEntity roomEntity = null;
        int errorCode = 0;

        try {
            roomEntity = this.notificationService.getRoom(roomId, this.jwtUtil.getUsernameFromAccessToken(authContext.getJwt()));
        } catch (UsernameNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 1;
        } catch (ProductNotFoundException e) {
            status = HttpStatus.NOT_FOUND;
            errorCode = 2;
        } catch (UnauthorizedAccess e) {
            status = HttpStatus.UNAUTHORIZED;
            errorCode = 3;
        }
        return ResponseEntity.status(status.value()).body(
                HttpResponse.<RoomEntity>builder()
                        .timestamp(LocalDateTime.now())
                        .errorCode(errorCode)
                        .statusCode(status.value())
                        .data(roomEntity)
                        .build()
        );
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload MessageModel messageModel, @AuthenticationPrincipal UsernamePasswordAuthenticationToken user) {
            this.notificationService.sendMessage(messageModel);
    }

}
