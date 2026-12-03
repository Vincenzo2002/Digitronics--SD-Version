package it.unisa.nc26.digitronics.registrazione.service;

import it.unisa.nc26.digitronics.model.bean.Utente;

/**
 * Interfaccia che definisce il servizio di registrazione degli utenti.
 */
public interface RegistrazioneService {

    /**
     * Registra un utente nel sistema.
     *
     * @param utente L'utente da registrare
     * @return L'identificativo positivo generato per l'utente registrato
     */
    /*@ public behavior
      @   requires utente != null;
      @   requires utente.getNome() != null && utente.getCognome() != null;
      @   requires utente.getEmail() != null && utente.getPasswordHash() != null;
      @   requires utente.getDataDiNascita() != null;
      @   ensures \result > 0;
      @*/
    int registraUtente(Utente utente);
}
