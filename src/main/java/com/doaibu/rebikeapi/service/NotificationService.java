package com.doaibu.rebikeapi.service;

import java.util.Map;

public interface NotificationService {
    void sendNotification(String token, String title, String body, Map<String, String> data);
}