package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.mo.Ordine;
import java.util.List;

/**
 * Contratto per le operazioni eseguibili sull'aggregato "Ordine".
 * L'oggetto Ordine rappresenta un "Aggregate Root" nel Domain-Driven Design (DDD).
 */
public interface OrdineDAO {
    // Operazione transazionale complessa (Master-Detail)
    void salva(Ordine ordine);

    // Estrazione puntuale tramite Primary Key
    Ordine trovaPerId(long idOrdine);

    // Estrazione per Foreign Key (Storico personale dell'utente)
    List<Ordine> trovaPerIdUtente(int idUtente);

    // Estrazione massiva (Dashboard Amministratore)
    List<Ordine> trovaTutti();

    // Aggiornamento parziale (Mutazione della macchina a stati dell'ordine, es. In lavorazione -> Spedito)
    void aggiorna(Ordine ordine);
}