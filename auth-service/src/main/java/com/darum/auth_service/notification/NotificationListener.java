package com.darum.auth_service.notification;

import com.darum.auth_service.event.EmployeeCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {
    private final NotificationMapper notificationMapper;
    private final NotificationService notificationService;

    @KafkaListener(topicPattern = "employee-creation-topic", groupId = "employee-group")
    public void handleEmployeeCreatedEvent(EmployeeCreatedEvent event) {
        log.info("Handling Employee Created Event");
        Notification notification = notificationMapper.mapToEntity(event);
        notificationService.createNotification(notification);
    }
}
