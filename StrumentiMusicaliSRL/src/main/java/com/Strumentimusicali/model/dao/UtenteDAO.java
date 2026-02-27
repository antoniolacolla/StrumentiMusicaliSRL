package com.Strumentimusicali.model.dao;

import java.util.List;
import com.Strumentimusicali.model.mo.Utente;

/**
 * Contratto per la gestione dell'entità Utente (IAM - Identity and Access Management).
 * Espone metodi CRUD standard uniti a metodi specifici di dominio per la sicurezza.
 */
public interface UtenteDAO {
    // Finder standard
    Utente findById(int id);

    // Finder specifico per i sistemi di Autenticazione (la mail funge da Username)
    Utente findByEmail(String email);

    // Registrazione
    Utente create(String nome, String cognome, String email, String password, String ruolo);

    // Operazioni globali
    List<Utente> findAll();
    void update(Utente utente);
    void delete(Utente utente);

    // Metodo dedicato al Session Tracking (implementato concretamente solo nel DAO Cookie)
    Utente findLoggedUtente();

    // Metodi di sicurezza e Privilegi (RBAC)
    void cambiaRuolo(int id, String nuovoRuolo);
    void cambiaStatoBlocco(int id, boolean bloccato);
}