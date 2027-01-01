package com.madbyf.auth.common.utils.service;

import java.util.Locale;
import org.springframework.stereotype.Component;

/** Normalizes contact values: email is lowercased, phone is canonical E.164-like +countrycode. */
@Component
public class ContactNormalizer {

    public String normalize(String value) {
        if (value == null) {
            return null;
        }
        String stripped = value.strip();
        if (stripped.contains("@")) {
            return stripped.toLowerCase(Locale.ROOT);
        }
        String digits = stripped.replaceAll("[^0-9+]", "");
        if (digits.startsWith("+")) {
            return digits;
        }
        if (!digits.isBlank()) {
            return "+" + digits;
        }
        return stripped;
    }
}
