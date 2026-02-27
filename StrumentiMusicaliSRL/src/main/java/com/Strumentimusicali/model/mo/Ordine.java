// Package che raggruppa le Entità del Dominio (Model Objects / DTO)
package com.Strumentimusicali.model.mo;

// Importazione delle API moderne di Java per la gestione del tempo (Java 8+)
import java.time.LocalDate;
// Importazione dell'interfaccia Map per gestire la composizione degli oggetti
import java.util.Map;

/**
 * Entità complessa del dominio (Aggregate Root) che rappresenta un Ordine fatturato.
 * Unisce i dati anagrafici dell'acquirente, i dati logistici/pagamento
 * e l'intero grafo degli oggetti acquistati (Composizione).
 */
public class Ordine {

    /* * ====================================================================
     * IDENTIFICATIVI E STATO TRANSAZIONALE
     * ==================================================================== */
    // Chiave primaria (Primary Key) generata in AUTO_INCREMENT dal database
    private long id;

    // Chiave Esterna (Foreign Key) logica che punta all'utente acquirente
    private int idUtente;

    // Data di emissione dell'ordine. L'uso di LocalDate previene i vecchi bug di java.util.Date
    private LocalDate data;

    // Macchina a stati dell'ordine (es: "In elaborazione", "Spedito", "Consegnato")
    private String stato;

    // Importo economico finale, comprensivo di eventuali commissioni (es. contrassegno)
    private double totale;

    /* * ====================================================================
     * RELAZIONE STRUTTURALE (Composizione / Has-A)
     * ==================================================================== */
    // Mappa che contiene l'esatta fotografia degli strumenti acquistati e le relative quantità.
    // I prezzi all'interno degli oggetti Strumento sono "storicizzati" (congelati al momento dell'acquisto).
    private Map<Strumento, Integer> prodottiAcquistati;

    /* * ====================================================================
     * DATI LOGISTICI E DI FATTURAZIONE
     * ==================================================================== */
    private String indirizzo;
    private String citta;
    private String cap;
    private String metodoPagamento;

    /**
     * Costruttore di default vuoto.
     * Necessario per il rispetto delle specifiche JavaBean e per permettere
     * l'istanziazione dinamica da parte del layer DAO (ORM manuale).
     */
    public Ordine() {}

    /* * ====================================================================
     * METODI ACCESSORI (GETTER E SETTER - Encapsulation)
     * ==================================================================== */

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(int idUtente) {
        this.idUtente = idUtente;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }

    public double getTotale() {
        return totale;
    }

    public void setTotale(double totale) {
        this.totale = totale;
    }

    /* * * Ritorna il grafo degli oggetti dipendenti (i dettagli dell'ordine)
     */
    public Map<Strumento, Integer> getProdottiAcquistati() {
        return prodottiAcquistati;
    }

    public void setProdottiAcquistati(Map<Strumento, Integer> prodottiAcquistati) {
        this.prodottiAcquistati = prodottiAcquistati;
    }

    public String getIndirizzo() {
        return indirizzo;
    }

    public void setIndirizzo(String indirizzo) {
        this.indirizzo = indirizzo;
    }

    public String getCitta() {
        return citta;
    }

    public void setCitta(String citta) {
        this.citta = citta;
    }

    public String getCap() {
        return cap;
    }

    public void setCap(String cap) {
        this.cap = cap;
    }

    public String getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(String metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }
}