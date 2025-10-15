package com.darum.auth_service.notification;

import com.darum.auth_service.event.EmployeeCreatedEvent;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public Notification mapToEntity(EmployeeCreatedEvent event){
        Notification notification = new Notification();
        notification.setMessage("Employee "+ event.getEmployeeId()+ " has been registered");
        return notification;
    }
}
