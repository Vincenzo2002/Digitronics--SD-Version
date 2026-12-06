package it.unisa.nc26.digitronics.model.bean;

import it.unisa.nc26.digitronics.utils.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link Utente#setPasswordHash(String)}, che trasforma la password
 * in un hash PBKDF2 con salt casuale, e di {@link Utente#caricaPasswordHash(String)}.
 */
class UtenteTest {

    @Test
    void setPasswordHash_hashVerificabileConLaPasswordOriginale() {
        Utente utente = new Utente();
        utente.setPasswordHash("password");

        assertNotEquals("password", utente.getPasswordHash());
        assertTrue(PasswordHasher.verifica("password", utente.getPasswordHash()));
        assertFalse(PasswordHasher.verifica("Password", utente.getPasswordHash()));
    }

    @Test
    void setPasswordHash_stringaVuota_hashVerificabile() {
        Utente utente = new Utente();
        utente.setPasswordHash("");

        assertTrue(PasswordHasher.verifica("", utente.getPasswordHash()));
    }

    @Test
    void setPasswordHash_risultatoSempreDi90CaratteriNelFormatoPbkdf2() {
        Utente utente = new Utente();
        utente.setPasswordHash("Pàsswörd€123");

        assertEquals(90, utente.getPasswordHash().length());
        assertTrue(utente.getPasswordHash().matches("pbkdf2_sha256\\$600000\\$[A-Za-z0-9+/=]{24}\\$[A-Za-z0-9+/=]{44}"));
    }

    @Test
    void setPasswordHash_stessaPassword_hashDiversiPerIlSalt() {
        Utente a = new Utente();
        Utente b = new Utente();
        a.setPasswordHash("segreta");
        b.setPasswordHash("segreta");

        assertNotEquals(a.getPasswordHash(), b.getPasswordHash());
        assertTrue(PasswordHasher.verifica("segreta", a.getPasswordHash()));
        assertTrue(PasswordHasher.verifica("segreta", b.getPasswordHash()));
    }

    @Test
    void setPasswordHash_null_lanciaNullPointerException() {
        Utente utente = new Utente();

        assertThrows(NullPointerException.class, () -> utente.setPasswordHash(null));
    }

    @Test
    void caricaPasswordHash_nonRicalcolaLHash() {
        String hashSalvato = PasswordHasher.hash("segreta");
        Utente utente = new Utente();
        utente.caricaPasswordHash(hashSalvato);

        assertEquals(hashSalvato, utente.getPasswordHash());
    }
}
