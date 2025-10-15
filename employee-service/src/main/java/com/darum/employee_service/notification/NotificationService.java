package com.darum.employee_service.notification;

import com.darum.employee_service.event.EmployeeCreatedEvent;
import com.darum.employee_service.event.EmployeeProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final EmployeeProducer employeeProducer;

    public void sendNotification(EmployeeCreatedEvent event){
        employeeProducer.sendEmployeeCreatedEvent(event);
    }
}
