package it.lucianofilippucci.techbazaar.helpers;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class GenerateUUID {
    public static String generateUUID() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyyHHmmssSSS");
        String timestamp = now.format(formatter);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return timestamp + uuid;
    }

    public static String generateUUIDWithoutTimestamp() {
        return UUID.randomUUID().toString();
    }
}
