package com.Strumentimusicali.model.mo;

/**
 * Entità di dominio per la chiave di sicurezza.
 * Implementa il pattern JavaBean (Costruttore vuoto, campi privati, getter/setter pubblici).
 */
public class Adminkey {
    private String key;

    public Adminkey() {}

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
}