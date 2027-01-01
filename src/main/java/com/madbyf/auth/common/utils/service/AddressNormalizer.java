package com.madbyf.auth.common.utils.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Builds the deterministic normalized address key. */
@Component
public class AddressNormalizer {

    public String key(UUID geographicalUnitId, String postalCode, String city, String line1, String line2) {
        String canonical = String.join(
                "|",
                String.valueOf(geographicalUnitId),
                normalize(postalCode),
                normalize(city),
                normalize(line1),
                normalize(line2));
        return sha256(canonical);
    }

    public String normalize(String value) {
        return value == null ? "" : value.strip().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
