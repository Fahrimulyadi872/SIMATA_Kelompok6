package util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Kata sandi disimpan sebagai hash PBKDF2 (salt:hash), bukan teks asli. */
public final class PasswordUtil {
    private static final int ITERASI = 65_536;

    private PasswordUtil() {
    }

    public static String hash(String kataSandi) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder enc = Base64.getEncoder();
        return enc.encodeToString(salt) + ":" + enc.encodeToString(turunkan(kataSandi, salt));
    }

    public static boolean cocok(String kataSandi, String tersimpan) {
        String[] bagian = tersimpan.split(":");
        if (bagian.length != 2) {
            return false;
        }
        Base64.Decoder dec = Base64.getDecoder();
        return MessageDigest.isEqual(dec.decode(bagian[1]), turunkan(kataSandi, dec.decode(bagian[0])));
    }

    private static byte[] turunkan(String kataSandi, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(kataSandi.toCharArray(), salt, ITERASI, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia", e);
        }
    }
}
