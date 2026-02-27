// Package del livello di persistenza fisico per MySQL
package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

// Importazioni core JDBC per la comunicazione col database
import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

// Importazione delle interfacce e delle entità del Modello (DTO)
import com.Strumentimusicali.model.dao.OrdineDAO;
import com.Strumentimusicali.model.mo.Ordine;
import com.Strumentimusicali.model.mo.Strumento;

/**
 * Implementazione concreta del DAO per la gestione degli Ordini.
 * Si occupa di mappare l'oggetto complesso "Ordine" (che contiene una Mappa di "Strumenti")
 * sulle tabelle relazionali "ordine" (Master) e "dettaglio_ordine" (Detail).
 */
public class OrdineDAOMySQLJDBCImpl implements OrdineDAO {

    // Risorsa condivisa iniettata dalla Factory per partecipare alla transazione globale
    Connection conn;

    public OrdineDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    /* * ====================================================================
     * AZIONE: SALVATAGGIO COMPLESSO (Scrittura Master-Detail)
     * ==================================================================== */
    @Override
    public void salva(Ordine ordine) {
        try {
            /* * FASE 1: INSERIMENTO ENTITÀ MASTER (Testata Ordine)
             * Prepara la query di INSERT per la tabella 'ordine'.
             */
            String sql = "INSERT INTO ordine (id_utente, data, stato, totale, indirizzo, citta, cap, metodo_pagamento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            /* * RECUPERO CHIAVI AUTOGENERATE (RETURN_GENERATED_KEYS)
             * Questo flag è cruciale: ordina al driver JDBC di restituire l'ID primario
             * (AUTO_INCREMENT) generato da MySQL contestualmente all'inserimento.
             * Senza questo ID, sarebbe impossibile creare la relazione con i dettagli dell'ordine.
             */
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // Popolamento dei parametri
            ps.setInt(1, ordine.getIdUtente());
            // Conversione API moderne (java.time.LocalDate) nel vecchio formato java.sql.Date richiesto da JDBC
            ps.setDate(2, java.sql.Date.valueOf(java.time.LocalDate.now()));
            ps.setString(3, ordine.getStato());
            ps.setDouble(4, ordine.getTotale());
            ps.setString(5, ordine.getIndirizzo());
            ps.setString(6, ordine.getCitta());
            ps.setString(7, ordine.getCap());
            ps.setString(8, ordine.getMetodoPagamento());

            // Esegue l'inserimento della testata
            ps.executeUpdate();

            // Estrae il ResultSet speciale contenente le chiavi autogenerate
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                // Aggiorna l'oggetto Java in memoria con l'ID definitivo assegnato dal database
                ordine.setId(rs.getLong(1));
            }

            /* * FASE 2: INSERIMENTO ENTITÀ DETAIL (Righe Ordine)
             * Solo ora che l'ordine ha un ID valido, possiamo salvare i prodotti associati.
             */
            salvaDettagliOrdine(ordine);

        } catch (SQLException e) {
            // Exception Translation
            throw new RuntimeException("Errore nel salvataggio dell'ordine", e);
        }
    }

    /* * ====================================================================
     * METODO PRIVATO: SALVATAGGIO DEI DETTAGLI ORDINE
     * ==================================================================== */
    private void salvaDettagliOrdine(Ordine ordine) throws SQLException {
        String sql = "INSERT INTO dettaglio_ordine (id_ordine, id_strumento, quantita, prezzo_al_momento_acquisto) VALUES (?, ?, ?, ?)";

        /* * TRY-WITH-RESOURCES
         * Assicura che il PreparedStatement venga chiuso automaticamente alla fine del blocco,
         * liberando i cursori lato server.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            // Itera sull'aggregazione di prodotti (Map) contenuta nell'Ordine
            for (Map.Entry<Strumento, Integer> entry : ordine.getProdottiAcquistati().entrySet()) {
                ps.setLong(1, ordine.getId()); // Chiave Esterna (Foreign Key) verso 'ordine'
                ps.setInt(2, entry.getKey().getId()); // Chiave Esterna (Foreign Key) verso 'strumento'
                ps.setInt(3, entry.getValue()); // Quantità acquistata

                /* * REGOLA DI BUSINESS: STORICIZZAZIONE DEL DATO
                 * Salva in modo fisso il prezzo del prodotto nel momento esatto dell'acquisto.
                 */
                ps.setDouble(4, entry.getKey().getPrezzo());

                // Esegue l'inserimento per la singola riga dell'ordine
                ps.executeUpdate();
            }
        }
    }

    /* * ====================================================================
     * AZIONI DI LETTURA E COSTRUZIONE DELL'OGGETTO (Object Graph)
     * ==================================================================== */
    @Override
    public Ordine trovaPerId(long idOrdine) {
        Ordine ordine = null;
        String sql = "SELECT * FROM ordine WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idOrdine);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                // Delega l'istanziazione e il mapping al metodo helper 'read'
                ordine = read(rs);
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordine;
    }

    @Override
    public List<Ordine> trovaPerIdUtente(int idUtente) {
        List<Ordine> ordini = new ArrayList<>();
        // Estrae la cronologia utente con ordinamento nativo lato DB (più efficiente che ordinare in Java)
        String sql = "SELECT * FROM ordine WHERE id_utente = ? ORDER BY data DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ordini.add(read(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordini;
    }

    @Override
    public List<Ordine> trovaTutti() {
        List<Ordine> ordini = new ArrayList<>();
        String sql = "SELECT * FROM ordine ORDER BY data DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ordini.add(read(rs));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordini;
    }

    /* * ====================================================================
     * AZIONE: AGGIORNAMENTO DI STATO
     * ==================================================================== */
    @Override
    public void aggiorna(Ordine ordine) {
        // Modifica esclusivamente la colonna di stato, preservando l'integrità dei dati contabili
        String sql = "UPDATE ordine SET stato = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ordine.getStato());
            ps.setLong(2, ordine.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in aggiornamento stato ordine", e); }
    }

    /* * ====================================================================
     * METODO HELPER: OBJECT-RELATIONAL MAPPING (Mappatura Base)
     * Trasforma il record grezzo (ResultSet) nell'entità Java (Ordine).
     * ==================================================================== */
    private Ordine read(ResultSet rs) throws SQLException {
        Ordine ordine = new Ordine();
        ordine.setId(rs.getLong("id"));
        ordine.setIdUtente(rs.getInt("id_utente"));
        ordine.setData(rs.getDate("data").toLocalDate());
        ordine.setStato(rs.getString("stato"));
        ordine.setTotale(rs.getDouble("totale"));
        ordine.setIndirizzo(rs.getString("indirizzo"));
        ordine.setCitta(rs.getString("citta"));
        ordine.setCap(rs.getString("cap"));
        ordine.setMetodoPagamento(rs.getString("metodo_pagamento"));

        /* * CARICAMENTO ANSIOSO (Eager Loading) DELLE RELAZIONI 1:N
         * L'ordine non è completo se manca la lista dei prodotti.
         * Si invoca un ulteriore metodo che interroga la tabella dettagli_ordine.
         */
        ordine.setProdottiAcquistati(caricaDettagliOrdine(ordine.getId()));

        return ordine;
    }

    /* * ====================================================================
     * METODO HELPER: JOIN SQL E COSTRUZIONE DELLA MAPPA (Mappatura Complessa)
     * ==================================================================== */
    private Map<Strumento, Integer> caricaDettagliOrdine(long idOrdine) throws SQLException {
        Map<Strumento, Integer> prodotti = new HashMap<>();

        /* * ESECUZIONE DELL'INNER JOIN
         * Unisce la tabella-ponte 'dettaglio_ordine' con l'anagrafica 'strumento'
         * per recuperare nome, marca e immagine del prodotto in un'unica query ottimizzata.
         */
        String sql = "SELECT d.quantita, d.prezzo_al_momento_acquisto, s.id, s.nome, s.marca, s.url_immagine " +
                "FROM dettaglio_ordine d JOIN strumento s ON d.id_strumento = s.id WHERE d.id_ordine = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idOrdine);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Strumento s = new Strumento();
                s.setId(rs.getInt("id"));
                s.setNome(rs.getString("nome"));
                s.setMarca(rs.getString("marca"));
                s.setUrlImmagine(rs.getString("url_immagine"));

                /* * RE-IDRATAZIONE STORICA
                 * Inserisce nello strumento il prezzo *storico* salvato nel dettaglio_ordine,
                 * NON il prezzo *attuale* del catalogo. In questo modo la fattura/ricevuta
                 * generata dall'applicazione rifletterà la realtà al momento dell'acquisto.
                 */
                s.setPrezzo(rs.getDouble("prezzo_al_momento_acquisto"));

                // Popola la mappa con lo strumento e la relativa quantità acquistata
                prodotti.put(s, rs.getInt("quantita"));
            }
        }
        return prodotti;
    }
}