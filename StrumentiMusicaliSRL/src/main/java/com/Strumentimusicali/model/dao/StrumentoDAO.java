package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.mo.Strumento;
import java.util.List;

/**
 * Contratto che definisce le operazioni per il Catalogo Strumenti (Inventario).
 * È l'interfaccia più ricca in quanto supporta molteplici criteri di ricerca e filtraggio.
 */
public interface StrumentoDAO {
    // Creazione completa dell'entità
    Strumento create(String nome, String marca, String categoria, String descrizione, double prezzo, int quantitaDisponibile, String urlImmagine, boolean inVetrina);

    // Full Update e Soft Delete
    void update(Strumento strumento);
    void delete(Strumento strumento);

    // Firme per i Finder Methods (Metodi di Ricerca)
    Strumento findById(int id);
    List<Strumento> findByCategoria(String categoria);
    List<Strumento> findByMarca(String marca);
    List<Strumento> findByNome(String nome);

    // Aggiornamento parziale ad alta concorrenza (gestione scorte)
    void aggiornaQuantita(int id, int nuovaQuantita);

    // Ricerche di business specifiche
    List<Strumento> findInVetrina();
    List<Strumento> findAll();

    // Motore di ricerca avanzato multi-parametrico
    List<Strumento> findByFilters(String categoria, String marca, Double minPrice, Double maxPrice);
}