package com.madbyf.auth.common.utils.service;

import java.util.Locale;
import org.springframework.stereotype.Component;

/** Normalizes usernames. Normalization is a permanent contract. */
@Component
public class UsernameNormalizer {

    public String normalize(String username) {
        return username == null ? null : username.strip().toLowerCase(Locale.ROOT);
    }
}
