package com.Strumentimusicali.model.dao;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

public interface CarrelloDAO {
    void aggiungiProdotto(int idProdotto, int quantita);
    Map<Integer, Integer> getProdottiCarrello();
    Map<Integer, Integer> diminuisciQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response);
    Map<Integer, Integer> aumentaQuantitaProdotto(int idProdotto, HttpServletRequest request, HttpServletResponse response);
}