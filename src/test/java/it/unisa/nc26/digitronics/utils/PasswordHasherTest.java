package it.unisa.nc26.digitronics.utils;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.crypto.SecretKeyFactory;
import java.security.NoSuchAlgorithmException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mockStatic;

/**
 * Test di unità di {@link PasswordHasher}: formato dell'hash, verifica della password
 * e rifiuto degli hash non validi o scritti con un altro algoritmo.
 */
class PasswordHasherTest {

    /** Hash di "password" calcolato una sola volta, perché PBKDF2 è volutamente lento. */
    private static final String HASH = PasswordHasher.hash("password");

    @Test
    void hash_contienePrefissoIterazioniSaltEHash() {
        String[] parti = HASH.split("\\$");

        assertEquals(4, parti.length);
        assertEquals(PasswordHasher.PREFISSO, parti[0]);
        assertEquals(String.valueOf(PasswordHasher.ITERAZIONI), parti[1]);
        assertEquals(24, parti[2].length());
        assertEquals(44, parti[3].length());
    }

    @Test
    void verifica_passwordCorretta_true() {
        assertTrue(PasswordHasher.verifica("password", HASH));
    }

    @Test
    void verifica_passwordErrata_false() {
        assertFalse(PasswordHasher.verifica("password2", HASH));
    }

    @Test
    void verifica_valoriNull_false() {
        assertFalse(PasswordHasher.verifica(null, HASH));
        assertFalse(PasswordHasher.verifica("password", null));
    }

    /** Un vecchio hash SHA-1 non è più accettato. */
    @Test
    void verifica_hashSha1Esadecimale_false() {
        assertFalse(PasswordHasher.verifica("password", "5baa61e4c9b93f3f0682250b6cf8331b7ee68fd8"));
    }

    @Test
    void verifica_formatoNonValido_false() {
        String[] parti = HASH.split("\\$");

        assertFalse(PasswordHasher.verifica("password", "altro$" + parti[1] + "$" + parti[2] + "$" + parti[3]));
        assertFalse(PasswordHasher.verifica("password", parti[0] + "$" + parti[1] + "$" + parti[2]));
        assertFalse(PasswordHasher.verifica("password", parti[0] + "$mille$" + parti[2] + "$" + parti[3]));
        assertFalse(PasswordHasher.verifica("password", parti[0] + "$0$" + parti[2] + "$" + parti[3]));
        assertFalse(PasswordHasher.verifica("password", parti[0] + "$" + parti[1] + "$%%%$" + parti[3]));
    }

    /** Le iterazioni sono lette dall'hash salvato: se cambiano, la verifica fallisce. */
    @Test
    void verifica_usaLeIterazioniSalvateNellHash() {
        String[] parti = HASH.split("\\$");
        String conUnaIterazione = parti[0] + "$1$" + parti[2] + "$" + parti[3];

        assertFalse(PasswordHasher.verifica("password", conUnaIterazione));
    }

    /** Se il JDK non offre l'algoritmo, l'errore è segnalato con un'eccezione non controllata. */
    @Test
    void hash_algoritmoNonDisponibile_lanciaIllegalStateException() {
        try (MockedStatic<SecretKeyFactory> factory = mockStatic(SecretKeyFactory.class)) {
            factory.when(() -> SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"))
                    .thenThrow(new NoSuchAlgorithmException("non disponibile"));

            IllegalStateException errore = assertThrows(IllegalStateException.class,
                    () -> PasswordHasher.hash("password"));
            assertInstanceOf(NoSuchAlgorithmException.class, errore.getCause());
        }
    }
}
