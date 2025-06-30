package com.doaibu.rebikeapi.service;

public interface EmailService {
    void sendEmail(String to, String subject, String text);
}