package com.eddiecwh.url_shortner.utility;

public class Base62Encoder {
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    public static String encode(Long id) {
        StringBuilder result = new StringBuilder();

        while (id > 0) {
            Long remainder = id % 62;
            result.append(CHARACTERS.charAt(remainder.intValue()));
            id = id/62;
        }

        return result.reverse().toString();
    }
}
