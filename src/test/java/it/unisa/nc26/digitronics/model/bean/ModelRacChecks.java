package it.unisa.nc26.digitronics.model.bean;

import it.unisa.nc26.digitronics.utils.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Eseguito tramite il profilo openjml-rac.
class ModelRacChecks {

    @Test
    void setPunteggio_accettaEntrambiGliEstremi() {
        Recensione recensione = new Recensione();

        recensione.setPunteggio(1);
        assertEquals(1, recensione.getPunteggio());
        recensione.setPunteggio(5);
        assertEquals(5, recensione.getPunteggio());
    }

    @Test
    void setPunteggio_rilevaLaViolazioneDellaPrecondizionePerZero() {
        Recensione recensione = new Recensione();

        Error errore = assertThrows(Error.class, () -> recensione.setPunteggio(0));

        assertEquals("org.jmlspecs.runtime.JmlAssertionError$Precondition", errore.getClass().getName());
    }

    @Test
    void setQuantità_accettaZero() {
        ItemCarrello item = new ItemCarrello();

        item.setQuantità(0);

        assertEquals(0, item.getQuantità());
    }

    @Test
    void setPasswordHash_accettaUnaPasswordVuota() {
        Utente utente = new Utente();

        utente.setPasswordHash("");

        assertTrue(PasswordHasher.verifica("", utente.getPasswordHash()));
    }

    @Test
    void setPasswordHash_null_violaPrecondizione() {
        Utente utente = new Utente();

        Error errore = assertThrows(Error.class, () -> utente.setPasswordHash(null));

        assertEquals("org.jmlspecs.runtime.JmlAssertionError$Precondition", errore.getClass().getName());
    }
}
