package com.darum.employee_service.util;

import org.springframework.stereotype.Component;

@Component
public class EncryptionUtils {

    public static String maskEmail(String email){
        int atIndex = email.indexOf('@');
        String regex = "(.{2})(.*)(@.*)";
        String repeatedAsterisks = "*".repeat(atIndex - 2);
        return email.replaceAll(regex, "$1" + repeatedAsterisks + "$3");
    }
}
