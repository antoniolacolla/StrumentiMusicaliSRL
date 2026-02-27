package com.Strumentimusicali.model.mo;

/**
 * DTO (Data Transfer Object) che rappresenta l'identità dell'Utente nel sistema.
 * Mappa esattamente la struttura della tabella SQL in memoria RAM.
 * Incapsula i dati anagrafici e i flag di sicurezza per il Role-Based Access Control (RBAC).
 */
public class Utente {

    /* * ====================================================================
     * ATTRIBUTI DI STATO (Mappatura delle colonne DB)
     * ==================================================================== */
    private int id;
    private String nome;
    private String cognome;
    private String email;
    private String password;

    // Attributi per la Sicurezza e l'Autorizzazione (RBAC)
    private String ruolo;       // Ammette tipicamente i valori "admin" o "cliente"
    private boolean bloccato;   // Flag per il blocco logico dell'account da parte dell'amministratore

    /**
     * Costruttore vuoto di default.
     * Necessario per rispettare lo standard JavaBean e per permettere
     * al DAO di istanziare l'oggetto riga per riga tramite i Setter.
     */
    public Utente() {}

    /* * ====================================================================
     * METODI ACCESSORI (GETTER E SETTER - Incapsulamento / Encapsulation)
     * ==================================================================== */

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRuolo() {
        return ruolo;
    }

    public void setRuolo(String ruolo) {
        this.ruolo = ruolo;
    }

    public boolean isBloccato() {
        return bloccato;
    }

    public void setBloccato(boolean bloccato) {
        this.bloccato = bloccato;
    }
}