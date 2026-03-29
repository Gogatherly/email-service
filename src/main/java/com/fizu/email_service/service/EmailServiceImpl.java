package com.fizu.email_service.service;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService{

    @Override
    public void sendEmailVerification() {

    }
}
