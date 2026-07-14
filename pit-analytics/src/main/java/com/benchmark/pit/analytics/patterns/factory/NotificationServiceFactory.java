package com.benchmark.pit.analytics.patterns.factory;
public final class NotificationServiceFactory implements ServiceFactory<String> {
    @Override public String create(String type) {
        if (type == null) return "DEFAULT";
        return switch (type.toUpperCase()) {
            case "EMAIL" -> "EmailNotification";
            case "SMS" -> "SmsNotification";
            case "PUSH" -> "PushNotification";
            default -> "UnknownNotification";
        };
    }
}
