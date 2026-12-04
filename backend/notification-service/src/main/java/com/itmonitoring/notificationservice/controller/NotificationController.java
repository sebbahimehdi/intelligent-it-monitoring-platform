package com.itmonitoring.notificationservice.controller;

import com.itmonitoring.notificationservice.dto.NotificationResponse;
import com.itmonitoring.notificationservice.dto.UnreadCountResponse;
import com.itmonitoring.notificationservice.service.NotificationNotFoundException;
import com.itmonitoring.notificationservice.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.data.domain.Sort.Direction.DESC;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Page<NotificationResponse> list(@PageableDefault(size = 20, sort = "createdAt", direction = DESC) Pageable pageable) {
        return notificationService.findAll(pageable);
    }

    @GetMapping("/unread-count")
    public UnreadCountResponse unreadCount() {
        return new UnreadCountResponse(notificationService.unreadCount());
    }

    @GetMapping("/{id}")
    public NotificationResponse findById(@PathVariable long id) {
        return notificationService.findById(id);
    }

    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable long id) {
        return notificationService.markRead(id);
    }

    @ExceptionHandler(NotificationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NotificationNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }
}
