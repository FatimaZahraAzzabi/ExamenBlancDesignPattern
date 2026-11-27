package net.fz.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthenticationService {

    private record Account(byte[] salt, byte[] hash, Set<Role> roles) { }

    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public void register(String name, char[] password, Role... roles) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        Account account = new Account(salt, hash(password, salt), Set.of(roles));
        if (accounts.putIfAbsent(name, account) != null) {
            throw new IllegalArgumentException("Compte déjà existant : " + name);
        }
    }

    public void login(String name, char[] password) {
        SecurityContext.logout();
        Account account = accounts.get(name);
        if (account == null
                || !MessageDigest.isEqual(account.hash(), hash(password, account.salt()))) {
            throw new SecurityException("Identifiants invalides");
        }
        SecurityContext.set(new User(name, account.roles()));
    }

    private static byte[] hash(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, 65_536, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
