package com.darum.employee_service.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import static org.springframework.kafka.support.KafkaHeaders.TOPIC;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeProducer {
    private final KafkaTemplate<String, EmployeeCreatedEvent> employeeCreatedEventKafkaTemplate;

    public void sendEmployeeCreatedEvent(EmployeeCreatedEvent event) {
        log.info("Sending employee created event: {}", event);
        Message<EmployeeCreatedEvent> message = MessageBuilder
                .withPayload(event)
                .setHeader("event-type", event.getClass().getSimpleName())
                .setHeader(TOPIC, "employee-creation-topic")
                .build();
        employeeCreatedEventKafkaTemplate.send(message);
    }
}
