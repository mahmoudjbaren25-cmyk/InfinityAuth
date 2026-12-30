package com.infinityside.auth.security;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;

public class PasswordManager {
    private static final Argon2 ARGON2 = Argon2Factory.create(Argon2Factory.Argon2Types.ARGON2id);

    public static String hashPassword(String password) {
        char[] chars = password.toCharArray();
        try {
            return ARGON2.hash(3, 65536, 1, chars);
        } finally {
            ARGON2.wipeArray(chars);
        }
    }

    public static boolean verifyPassword(String hash, String password) {
        char[] chars = password.toCharArray();
        try {
            return ARGON2.verify(hash, chars);
        } finally {
            ARGON2.wipeArray(chars);
        }
    }
}
