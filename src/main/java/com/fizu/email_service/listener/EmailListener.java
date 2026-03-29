package com.fizu.email_service.listener;

import org.springframework.kafka.annotation.KafkaListener;

public class EmailListener {
    @KafkaListener(
            topics = "${app.kafka.topic.email-verification}",
            groupId = "${app.kafka.group.email-verification}",
            concurrency = "4"
    )
    public void verificationListener(){

    }
}
