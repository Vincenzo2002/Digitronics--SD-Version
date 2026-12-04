package it.unisa.nc26.digitronics.gestioneOrdine.controller;

import it.unisa.nc26.digitronics.utils.MyServletException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità di {@link GestioneOrdineServlet#validaDatiCheckout}, che controlla il formato
 * dei campi del form di checkout e la scadenza della carta di credito.
 *
 * <p>Classe e metodi sono {@code public} di proposito: JU2JMH converte in benchmark solo
 * test pubblici (vedi {@code src/ju2jmh/java}). Non ridurne la visibilità.</p>
 */
public class ValidaDatiCheckoutTest {

    /** Scadenza lontana: il caso valido resta valido in qualunque giorno venga eseguito. */
    private static final String SCADENZA_VALIDA = "12/99";

    private static void valida(String cap, String numeroCarta, String scadenzaCarta) throws MyServletException {
        GestioneOrdineServlet.validaDatiCheckout("Mario", "Rossi", "Via Giovanni Paolo II", "132", cap,
                "Fisciano", "+393331234567", "Mario Rossi", "123", numeroCarta, scadenzaCarta);
    }

    /** Percorso critico: con tutti i campi corretti nessun controllo fallisce. */
    @Test
    public void datiValidi_nessunaEccezione() {
        assertDoesNotThrow(() -> valida("84084", "4111111111111111", SCADENZA_VALIDA));
    }

    /** Il numero della carta può essere scritto a gruppi di quattro cifre separati da spazi. */
    @Test
    public void numeroCartaConSpazi_accettato() {
        assertDoesNotThrow(() -> valida("84084", "4111 1111 1111 1111", SCADENZA_VALIDA));
    }

    /** Il CAP deve essere composto da esattamente cinque cifre. */
    @Test
    public void capNonNumerico_lanciaEccezione() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> valida("84O84", "4111111111111111", SCADENZA_VALIDA));
        assertEquals("CAP non valido. Deve contenere esattamente 5 caratteri numerici", ex.getMessage());
    }

    /** Una carta scaduta viene rifiutata anche se tutti i formati sono corretti. */
    @Test
    public void cartaScaduta_lanciaEccezione() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> valida("84084", "4111111111111111", "01/20"));
        assertEquals("La carta di credito è scaduta.", ex.getMessage());
    }

    // --- Formato dei nomi (alert CodeQL "Overly permissive regular expression range") ---

    private static void validaNomi(String nome, String cognome, String città, String intestatario)
            throws MyServletException {
        GestioneOrdineServlet.validaDatiCheckout(nome, cognome, "Via Giovanni Paolo II", "132", "84084",
                città, "+393331234567", intestatario, "123", "4111111111111111", SCADENZA_VALIDA);
    }

    /** Lettere accentate e apostrofi restano accettati in tutti i campi di tipo nome. */
    @Test
    public void nomiAccentati_accettati() {
        assertDoesNotThrow(() -> validaNomi("Niccolò", "D'Amico", "Forlì", "Zoë Müller"));
    }

    /** Il simbolo × sta tra le maiuscole accentate in Unicode, ma non è una lettera: rifiutato. */
    @Test
    public void nomeConSimboloPer_rifiutato() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> validaNomi("Mario×", "Rossi", "Fisciano", "Mario Rossi"));
        assertTrue(ex.getMessage().startsWith("Nome non valido"));
    }

    /** Il simbolo ÷ sta tra le minuscole accentate in Unicode, ma non è una lettera: rifiutato. */
    @Test
    public void cognomeConSimboloDiviso_rifiutato() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> validaNomi("Mario", "Ros÷si", "Fisciano", "Mario Rossi"));
        assertTrue(ex.getMessage().startsWith("Cognome non valido"));
    }

    @Test
    public void cittàConSimbolo_rifiutata() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> validaNomi("Mario", "Rossi", "Fisci×ano", "Mario Rossi"));
        assertTrue(ex.getMessage().startsWith("Il nome della città non è valido"));
    }

    @Test
    public void intestatarioConSimbolo_rifiutato() {
        MyServletException ex = assertThrows(MyServletException.class,
                () -> validaNomi("Mario", "Rossi", "Fisciano", "Mario ÷ Rossi"));
        assertTrue(ex.getMessage().startsWith("Nome dell'intestatario della carta non valido"));
    }
}
