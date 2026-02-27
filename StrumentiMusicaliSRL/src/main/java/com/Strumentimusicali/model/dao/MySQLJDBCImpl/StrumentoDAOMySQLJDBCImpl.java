// Package del livello di persistenza fisico per MySQL
package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

// Importazioni core di JDBC per l'interazione con il RDBMS
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

// Importazioni delle astrazioni del Dominio e del DAO
import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.model.mo.Strumento;

/**
 * Implementazione concreta del DAO per la gestione del Catalogo Prodotti (Strumenti).
 * Incapsula tutte le query SQL necessarie per l'estrazione, l'inserimento e
 * l'aggiornamento dell'inventario.
 */
public class StrumentoDAOMySQLJDBCImpl implements StrumentoDAO {

    // Connessione condivisa fornita dalla Abstract Factory (Dependency Injection)
    Connection conn;

    public StrumentoDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    /* * ====================================================================
     * AZIONE: CREAZIONE (Inserimento nuovo prodotto a catalogo)
     * ==================================================================== */
    @Override
    public Strumento create(String nome, String marca, String categoria, String descrizione, double prezzo, int quantitaDisponibile, String urlImmagine, boolean inVetrina) {

        // 1. Istanziazione e popolamento del Data Transfer Object (DTO)
        Strumento s = new Strumento();
        s.setNome(nome); s.setMarca(marca); s.setCategoria(categoria);
        s.setDescrizione(descrizione); s.setPrezzo(prezzo);
        s.setQuantitaDisponibile(quantitaDisponibile); s.setUrlImmagine(urlImmagine);
        s.setInVetrina(inVetrina);
        s.setAttivo(true); // Di default, un nuovo prodotto è sempre attivo

        try {
            // 2. Definizione della query parametrizzata (Prevenzione SQL Injection)
            String sql = "INSERT INTO strumento (nome, marca, categoria, descrizione, prezzo, quantita_disponibile, url_immagine, in_vetrina, attivo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, true)";

            // 3. Compilazione della query richiedendo le chiavi autogenerate (AUTO_INCREMENT)
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            // Binding dei parametri
            ps.setString(1, s.getNome());
            ps.setString(2, s.getMarca());
            ps.setString(3, s.getCategoria());
            ps.setString(4, s.getDescrizione());
            ps.setDouble(5, s.getPrezzo());
            ps.setInt(6, s.getQuantitaDisponibile());
            ps.setString(7, s.getUrlImmagine());
            ps.setBoolean(8, s.isInVetrina());

            // Esecuzione persistente (Scrittura)
            ps.executeUpdate();

            // 4. Recupero dell'ID generato da MySQL e aggiornamento del DTO in memoria
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) s.setId(rs.getInt(1));

        } catch (SQLException e) {
            // Exception Translation (Checked -> Unchecked)
            throw new RuntimeException("Errore in create Strumento", e);
        }
        return s;
    }

    /* * ====================================================================
     * AZIONE: AGGIORNAMENTO (Modifica dati di un prodotto esistente)
     * ==================================================================== */
    @Override
    public void update(Strumento s) {
        String sql = "UPDATE strumento SET nome=?, marca=?, categoria=?, descrizione=?, prezzo=?, quantita_disponibile=?, url_immagine=?, in_vetrina=?, attivo=? WHERE id=?";

        // Uso del try-with-resources per chiudere in automatico il PreparedStatement
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getNome()); ps.setString(2, s.getMarca()); ps.setString(3, s.getCategoria());
            ps.setString(4, s.getDescrizione()); ps.setDouble(5, s.getPrezzo()); ps.setInt(6, s.getQuantitaDisponibile());
            ps.setString(7, s.getUrlImmagine()); ps.setBoolean(8, s.isInVetrina()); ps.setBoolean(9, s.isAttivo());
            ps.setInt(10, s.getId()); // Criterio della clausola WHERE

            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in update Strumento", e); }
    }

    /* * ====================================================================
     * AZIONE: CANCELLAZIONE (Implementazione Pattern "Soft Delete")
     * ==================================================================== */
    @Override
    public void delete(Strumento s) {
        /* * REGOLA DI BUSINESS: CANCELLAZIONE LOGICA
         * Per garantire l'integrità referenziale, il record NON viene eliminato fisicamente (DELETE FROM).
         * Viene semplicemente "spento" impostando il flag booleano 'attivo' a false.
         */
        String sql = "UPDATE strumento SET attivo = false WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in delete", e); }
    }

    /* * ====================================================================
     * AZIONE: LETTURE E RICERCHE (Read Multiple)
     * ==================================================================== */
    @Override
    public Strumento findById(int id) {
        String sql = "SELECT * FROM strumento WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            // Delega la ricostruzione dell'oggetto al metodo helper read()
            if (rs.next()) return read(rs);
        } catch (SQLException e) { throw new RuntimeException("Errore in findById", e); }
        return null;
    }

    @Override
    public List<Strumento> findAll() {
        List<Strumento> lista = new ArrayList<>();
        String sql = "SELECT * FROM strumento";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            // Itera sull'intero set di risultati popolando la lista
            while (rs.next()) lista.add(read(rs));
        } catch (SQLException e) { throw new RuntimeException("Errore in findAll", e); }
        return lista;
    }

    @Override
    public List<Strumento> findInVetrina() {
        List<Strumento> vetrina = new ArrayList<>();
        /* * FILTRAGGIO LATO DATABASE
         * Estrae solo i prodotti evidenziati per l'homepage (in_vetrina = true)
         * escludendo i prodotti cestinati logicamente (attivo = true).
         */
        String sql = "SELECT * FROM strumento WHERE in_vetrina = true AND attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) vetrina.add(read(rs));
        } catch (SQLException e) { throw new RuntimeException("Errore in findInVetrina", e); }
        return vetrina;
    }

    @Override
    public void aggiornaQuantita(int id, int nuovaQuantita) {
        String sql = "UPDATE strumento SET quantita_disponibile = ? WHERE id = ? AND attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nuovaQuantita); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    /* * ====================================================================
     * METODI DELL'INTERFACCIA NON IMPLEMENTATI
     * Metodi definiti nel contratto DAO ma non strettamente necessari al momento.
     * Ritornano liste vuote per evitare NullPointerException a valle.
     * ==================================================================== */
    @Override public List<Strumento> findByCategoria(String categoria) { return new ArrayList<>(); }
    @Override public List<Strumento> findByMarca(String marca) { return new ArrayList<>(); }
    @Override public List<Strumento> findByNome(String nome) { return new ArrayList<>(); }
    @Override public List<Strumento> findByFilters(String categoria, String marca, Double minPrice, Double maxPrice) { return new ArrayList<>(); }

    /* * ====================================================================
     * METODO HELPER: OBJECT-RELATIONAL MAPPING (Il principio DRY)
     * ==================================================================== */
    private Strumento read(ResultSet rs) throws SQLException {
        // Converte una riga piatta di SQL (ResultSet) in un Oggetto Java (Strumento)
        Strumento s = new Strumento();
        s.setId(rs.getInt("id"));
        s.setNome(rs.getString("nome"));
        s.setMarca(rs.getString("marca"));
        s.setCategoria(rs.getString("categoria"));
        s.setDescrizione(rs.getString("descrizione"));
        s.setPrezzo(rs.getDouble("prezzo"));
        s.setQuantitaDisponibile(rs.getInt("quantita_disponibile"));
        s.setUrlImmagine(rs.getString("url_immagine"));
        s.setInVetrina(rs.getBoolean("in_vetrina"));
        s.setAttivo(rs.getBoolean("attivo"));
        return s;
    }
}