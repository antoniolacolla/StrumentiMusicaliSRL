package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.mo.Strumento;
import java.util.List;

public interface StrumentoDAO {
    Strumento create(String nome, String marca, String categoria, String descrizione, double prezzo, int quantitaDisponibile, String urlImmagine, boolean inVetrina);
    void update(Strumento strumento);
    void delete(Strumento strumento);
    Strumento findById(int id);
    List<Strumento> findByCategoria(String categoria);
    List<Strumento> findByMarca(String marca);
    List<Strumento> findByNome(String nome);
    void aggiornaQuantita(int id, int nuovaQuantita);
    List<Strumento> findInVetrina();
    List<Strumento> findAll();
    List<Strumento> findByFilters(String categoria, String marca, Double minPrice, Double maxPrice);
}