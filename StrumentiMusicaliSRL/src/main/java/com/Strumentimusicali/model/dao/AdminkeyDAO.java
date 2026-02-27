package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.mo.Adminkey;

/**
 * Contratto per l'accesso ai dati della chiave di sicurezza di sistema.
 * Nasconde al Controller se la chiave è su DB, su un file XML o in memoria.
 */
public interface AdminkeyDAO {
    // Definisce l'azione di Creazione (inizializzazione della chiave)
    Adminkey create(String key);

    // Definisce l'azione di Aggiornamento (rotazione della chiave)
    void update(Adminkey adminkey);

    // Definisce l'azione di Lettura della chiave attiva
    String Checkkey();
}