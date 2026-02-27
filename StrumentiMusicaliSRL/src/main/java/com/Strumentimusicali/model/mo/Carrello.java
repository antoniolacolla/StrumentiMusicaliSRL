package com.Strumentimusicali.model.mo;

import java.util.HashMap;
import java.util.Map;

/**
 * Entità complessa del dominio (Rich Domain Model).
 * Al contrario dei DTO puri, il Carrello possiede sia Stato (i prodotti)
 * sia Comportamento (le regole di business per calcolare il totale o aggiungere elementi).
 */
public class Carrello {

    /* * COMPOSIZIONE (Has-A Relationship)
     * Il Carrello non "è un" prodotto, ma "contiene una mappa di" prodotti.
     */
    private final Map<Strumento, Integer> prodotti;

    public Carrello() {
        this.prodotti = new HashMap<>();
    }

    /* * ====================================================================
     * METODI DI BUSINESS LOGIC (Comportamento)
     * ==================================================================== */

    public void aggiungiProdotto(Strumento strumento, int quantita) {
        /* * Sfrutta le API funzionali di Map (introdotte in Java 8).
         * Il metodo merge cerca la chiave (Strumento). Se esiste, somma la nuova
         * quantità (Integer::sum) a quella vecchia. Se non esiste, crea la riga.
         * N.B: Questo funziona SOLO grazie a equals() e hashCode() definiti in Strumento!
         */
        this.prodotti.merge(strumento, quantita, Integer::sum);
    }

    public void rimuoviProdotto(int idProdotto) {
        // Sfrutta le Lambda Expression per una rimozione condizionale sicura (evita ConcurrentModificationException)
        this.prodotti.keySet().removeIf(strumento -> strumento.getId() == idProdotto);
    }

    public void aggiornaQuantita(Strumento strumento, int nuovaQuantita) {
        if (nuovaQuantita > 0) {
            this.prodotti.put(strumento, nuovaQuantita);
        } else {
            // Regola di business: quantità zero = prodotto rimosso
            rimuoviProdotto(strumento.getId());
        }
    }

    public Map<Strumento, Integer> getProdottiConQuantita() {
        return this.prodotti;
    }

    /**
     * Calcolo dinamico del totale dell'ordine tramite Java Streams API.
     */
    public double getTotale() {
        // Applica il paradigma Map-Reduce
        return prodotti.entrySet().stream()
                // Mappa ogni entry (Strumento:Quantità) nel suo sub-totale (prezzo * quantità)
                .mapToDouble(entry -> entry.getKey().getPrezzo() * entry.getValue())
                // Riduce i sub-totali sommandoli in un unico valore double
                .sum();
    }

    public void svuotaCarrello() {
        this.prodotti.clear();
    }
}