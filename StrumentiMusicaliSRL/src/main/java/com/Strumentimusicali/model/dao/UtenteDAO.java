package com.Strumentimusicali.model.dao;

import java.util.List;
import com.Strumentimusicali.model.mo.Utente;

public interface UtenteDAO {
    Utente findById(int id);
    Utente findByEmail(String email);
    Utente create(String nome, String cognome, String email, String password, String ruolo);
    List<Utente> findAll();
    void update(Utente utente);
    void delete(Utente utente);
    Utente findLoggedUtente();
    void cambiaRuolo(int id, String nuovoRuolo);
    void cambiaStatoBlocco(int id, boolean bloccato);
}