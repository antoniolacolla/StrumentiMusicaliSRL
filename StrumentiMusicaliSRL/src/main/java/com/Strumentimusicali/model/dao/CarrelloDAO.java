package com.Strumentimusicali.model.dao;

// Importazioni delle API Servlet.
// NOTA ARCHITETTURALE: L'uso di oggetti HTTP nel livello DAO è un trade-off (compromesso)
// necessario per supportare l'implementazione basata su Cookie, superando i limiti del web stateless.
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * Contratto per la gestione del Carrello Temporaneo.
 * Espone le firme per la mutazione dello stato del carrello lato client.
 */
public interface CarrelloDAO {
    // Aggiunge N quantità di un prodotto alla mappa
    void aggiungiProdotto(int idProdotto, int quantita);

    // Deserializza e restituisce l'intero stato del carrello
    Map<Integer, Integer> getProdottiCarrello();

    // Regole di business specifiche: decremento e incremento atomico
    Map<Integer, Integer> diminuisciQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response);
    Map<Integer, Integer> aumentaQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response);
}