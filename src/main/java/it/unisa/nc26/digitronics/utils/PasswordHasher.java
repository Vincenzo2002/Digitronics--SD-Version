package it.unisa.nc26.digitronics.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Calcola e verifica gli hash delle password con PBKDF2 (HMAC-SHA256), un salt casuale
 * per ogni password e 600.000 iterazioni, come raccomandato da OWASP.
 *
 * <p>L'hash è salvato nel formato {@code pbkdf2_sha256$iterazioni$salt$hash},
 * con salt e hash in Base64.</p>
 */
public final class PasswordHasher {

    /** Prefisso che identifica l'algoritmo nell'hash salvato. */
    static final String PREFISSO = "pbkdf2_sha256";

    /** Numero di iterazioni usato per i nuovi hash. */
    static final int ITERAZIONI = 600_000;

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int LUNGHEZZA_SALT = 16;
    private static final int LUNGHEZZA_HASH_BIT = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    /**
     * Calcola l'hash di una password con un nuovo salt casuale.
     *
     * @param password password in chiaro
     * @return hash nel formato {@code pbkdf2_sha256$iterazioni$salt$hash}
     */
    public static String hash(String password) {
        byte[] salt = new byte[LUNGHEZZA_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERAZIONI);
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFISSO + "$" + ITERAZIONI + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(hash);
    }

    /**
     * Verifica che una password corrisponda a un hash salvato.
     *
     * @param password    password in chiaro
     * @param hashSalvato hash letto dal database
     * @return {@code true} se la password è corretta, {@code false} se è errata
     *         o se l'hash non è nel formato atteso
     */
    public static boolean verifica(String password, String hashSalvato) {
        if (password == null || hashSalvato == null) {
            return false;
        }
        String[] parti = hashSalvato.split("\\$");
        if (parti.length != 4 || !PREFISSO.equals(parti[0])) {
            return false;
        }
        try {
            int iterazioni = Integer.parseInt(parti[1]);
            Base64.Decoder base64 = Base64.getDecoder();
            byte[] salt = base64.decode(parti[2]);
            byte[] atteso = base64.decode(parti[3]);
            // Confronto a tempo costante, per non rivelare quanti byte coincidono
            return MessageDigest.isEqual(atteso, pbkdf2(password, salt, iterazioni));
        } catch (IllegalArgumentException e) {
            // Iterazioni non numeriche o non positive, oppure Base64 non valido
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterazioni) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterazioni, LUNGHEZZA_HASH_BIT);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritmo " + ALGORITMO + " non disponibile", e);
        } finally {
            spec.clearPassword();
        }
    }
}
