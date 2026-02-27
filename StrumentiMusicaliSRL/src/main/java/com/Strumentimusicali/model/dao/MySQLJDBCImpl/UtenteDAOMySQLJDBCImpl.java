// Package del livello di persistenza fisico per il database MySQL
package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

// Importazione delle librerie core JDBC
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Importazione delle astrazioni del Dominio (DTO) e delle Interfacce DAO
import com.Strumentimusicali.model.dao.UtenteDAO;
import com.Strumentimusicali.model.mo.Utente;

/**
 * Implementazione concreta del DAO per la gestione degli Utenti su database relazionale.
 * Risolve l'Impedance Mismatch mappando l'oggetto Java "Utente" sulla tabella SQL "utente".
 * Implementa l'intero ciclo CRUD e le funzioni di supporto per il sistema RBAC.
 */
public class UtenteDAOMySQLJDBCImpl implements UtenteDAO {

    // Tunnel di comunicazione con il database.
    // Risorsa condivisa e iniettata dall'esterno (Dependency Injection).
    private Connection conn;

    public UtenteDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    /* * ====================================================================
     * AZIONI DI LETTURA E RICERCA (R - Read)
     * ==================================================================== */

    @Override
    public Utente findById(int id) {
        Utente utente = null;
        String sql = "SELECT * FROM utente WHERE id = ?";

        /* * TRY-WITH-RESOURCES ANNIDATO
         * Garantisce la chiusura automatica del PreparedStatement al termine del blocco.
         */
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);

            /* * L'apertura del ResultSet è anch'essa inclusa in un blocco try-with-resources.
             * Questo previene rigorosamente memory leak causati da cursori aperti sul server MySQL.
             */
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) utente = read(rs); // Delega la deserializzazione al metodo helper
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in findById", e); }
        return utente;
    }

    @Override
    public Utente findByEmail(String email) {
        Utente utente = null;
        // La mail è una chiave candidata (Unique) in questo dominio, quindi la query restituirà al massimo un record
        String sql = "SELECT * FROM utente WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) utente = read(rs);
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in findByEmail", e); }
        return utente;
    }

    /* * ====================================================================
     * AZIONE DI INSERIMENTO (C - Create)
     * ==================================================================== */
    @Override
    public Utente create(String nome, String cognome, String email, String password, String ruolo) {
        // 1. Istanziazione e popolamento del DTO
        Utente u = new Utente();
        u.setNome(nome); u.setCognome(cognome); u.setEmail(email); u.setPassword(password);
        u.setRuolo(ruolo); u.setBloccato(false); // Un nuovo utente non è mai bloccato di default

        // 2. Definizione della query (l'ID non è specificato perché AUTO_INCREMENT)
        String sql = "INSERT INTO utente (nome, cognome, email, password, ruolo, bloccato) VALUES (?, ?, ?, ?, ?, false)";

        // La flag RETURN_GENERATED_KEYS ordina al driver di recuperare l'ID appena generato
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Binding dei parametri (Prevenzione SQL Injection)
            ps.setString(1, nome);
            ps.setString(2, cognome);
            ps.setString(3, email);
            ps.setString(4, password);
            ps.setString(5, ruolo);

            // Esecuzione persistente
            ps.executeUpdate();

            // 3. Recupero della Primary Key generata dal DBMS
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getInt(1)); // Aggiorna il DTO con l'ID reale
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in create Utente", e); }

        return u; // Ritorna l'oggetto completo e persistito
    }

    /* * ====================================================================
     * ESTRAZIONE MASSIVA (Lista Utenti per la Dashboard Admin)
     * ==================================================================== */
    @Override
    public List<Utente> findAll() {
        List<Utente> utenti = new ArrayList<>();
        String sql = "SELECT * FROM utente";
        // Costrutto try-with-resources per multipli oggetti (separati da punto e virgola)
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            // Itera sull'intero ResultSet, aggiungendo ogni DTO decodificato alla lista
            while (rs.next()) {
                utenti.add(read(rs));
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in findAll", e); }
        return utenti;
    }

    /* * ====================================================================
     * AZIONI DI AGGIORNAMENTO E CANCELLAZIONE (U/D - Update, Delete)
     * ==================================================================== */
    @Override
    public void update(Utente utente) {
        // Aggiorna massivamente (Full Update) tutti i campi dell'anagrafica
        String sql = "UPDATE utente SET nome=?, cognome=?, email=?, password=?, ruolo=?, bloccato=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utente.getNome());
            ps.setString(2, utente.getCognome());
            ps.setString(3, utente.getEmail());
            ps.setString(4, utente.getPassword());
            ps.setString(5, utente.getRuolo());
            ps.setBoolean(6, utente.isBloccato());
            ps.setInt(7, utente.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in update Utente", e); }
    }

    @Override
    public void delete(Utente utente) {
        // Hard Delete: in questo dominio specifico, se un utente richiede l'eliminazione, il record viene distrutto.
        String sql = "DELETE FROM utente WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utente.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in delete Utente", e); }
    }

    /* * ====================================================================
     * METODI SPECIFICI E SEGREGAZIONE DELLE INTERFACCE
     * ==================================================================== */

    @Override
    public Utente findLoggedUtente() {
        /* * DELEGA DELLA RESPONSABILITÀ
         * Il database relazionale non ha contezza del protocollo HTTP né di chi stia navigando.
         * Questo metodo viene lasciato "stubbed" (ritorna null) perché il tracciamento
         * della sessione utente è esclusivo onere dell'implementazione basata su Cookie
         * (UtenteDAOCookieImpl).
         */
        return null;
    }

    /* * ====================================================================
     * AGGIORNAMENTI PARZIALI (Partial Updates per funzioni Admin)
     * ==================================================================== */

    @Override
    public void cambiaRuolo(int id, String nuovoRuolo) {
        // Esegue un aggiornamento atomico e mirato per il singolo campo "ruolo" (Privilege Escalation controllata)
        String sql = "UPDATE utente SET ruolo = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuovoRuolo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in cambiaRuolo", e); }
    }

    @Override
    public void cambiaStatoBlocco(int id, boolean bloccato) {
        // Esegue un aggiornamento atomico mirato al flag di sicurezza (Banning)
        String sql = "UPDATE utente SET bloccato = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, bloccato);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in cambiaStatoBlocco", e); }
    }

    /* * ====================================================================
     * METODO HELPER: OBJECT-RELATIONAL MAPPING (Il principio DRY)
     * ==================================================================== */
    private Utente read(ResultSet rs) throws SQLException {
        // Converte una riga logica del database in un oggetto Java pienamente idratato
        Utente u = new Utente();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setCognome(rs.getString("cognome"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRuolo(rs.getString("ruolo"));
        u.setBloccato(rs.getBoolean("bloccato"));
        return u;
    }
}