package it.unisa.nc26.digitronics.registrazione.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link RegistrazioneServlet#datiRegistrazioneValidi}, che controlla
 * il formato di nome, cognome, email e password inseriti nel form di registrazione.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class DatiRegistrazioneValidiTest {

    /** Percorso critico: dati corretti, tutti i controlli vengono eseguiti e superati. */
    @Test
    public void datiValidi_true() {
        assertTrue(RegistrazioneServlet.datiRegistrazioneValidi(
                "Mario", "Rossi", "mario.rossi@studenti.unisa.it", "password1"));
    }

    /** Un'email senza dominio di primo livello non è valida. */
    @Test
    public void emailSenzaDominio_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(
                "Mario", "Rossi", "mario.rossi@unisa", "password1"));
    }

    /** La password deve avere almeno 8 caratteri. */
    @Test
    public void passwordTroppoCorta_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(
                "Mario", "Rossi", "mario.rossi@studenti.unisa.it", "pass1"));
    }

    /** Un campo mancante rende i dati non validi senza lanciare eccezioni. */
    @Test
    public void nomeMancante_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(
                null, "Rossi", "mario.rossi@studenti.unisa.it", "password1"));
    }

    /** Anche il cognome è obbligatorio, a nome valido. */
    @Test
    public void cognomeMancante_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(
                "Mario", null, "mario.rossi@studenti.unisa.it", "password1"));
    }

    /** Il cognome può contenere solo lettere, spazi e apostrofi. */
    @Test
    public void cognomeConCifre_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi(
                "Mario", "Rossi1", "mario.rossi@studenti.unisa.it", "password1"));
    }

    /** Anche l'email è obbligatoria. */
    @Test
    public void emailMancante_false() {
        assertFalse(RegistrazioneServlet.datiRegistrazioneValidi("Mario", "Rossi", null, "password1"));
    }
}
