package it.unisa.nc26.digitronics.registrazione.service;

import it.unisa.nc26.digitronics.model.bean.Utente;
import it.unisa.nc26.digitronics.model.dao.UtenteDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

// Eseguito tramite il profilo openjml-rac.
@ExtendWith(MockitoExtension.class)
class RegistrazioneRacChecks {

    @Mock
    private UtenteDAO utenteDAO;

    private RegistrazioneService service;
    private Utente utente;

    @BeforeEach
    void setUp() {
        RegistrazioneServiceImpl registrazione = new RegistrazioneServiceImpl();
        registrazione.setUtenteDAO(utenteDAO);
        service = registrazione;

        utente = new Utente();
        utente.setNome("Ada");
        utente.setCognome("Rossi");
        utente.setEmail("ada@example.test");
        utente.setPasswordHash("password");
        utente.setDataDiNascita(LocalDate.of(2000, 1, 1));
    }

    @Test
    void registraUtente_idPositivo_soddisfaPostcondizione() {
        when(utenteDAO.doSave(utente)).thenReturn(42);

        assertEquals(42, service.registraUtente(utente));
    }

    @Test
    void registraUtente_idZero_violaPostcondizione() {
        when(utenteDAO.doSave(utente)).thenReturn(0);

        Error errore = assertThrows(Error.class, () -> service.registraUtente(utente));

        assertEquals("org.jmlspecs.runtime.JmlAssertionError", errore.getClass().getName());
        assertTrue(errore.getMessage().contains("JML postcondition is false"), errore::toString);
    }

    @Test
    void registraUtente_daoLanciaEccezione_propagaEccezione() {
        RuntimeException errore = new RuntimeException("email duplicata");
        when(utenteDAO.doSave(utente)).thenThrow(errore);

        assertSame(errore, assertThrows(RuntimeException.class, () -> service.registraUtente(utente)));
    }
}
