package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.Strumentimusicali.model.dao.UtenteDAO;
import com.Strumentimusicali.model.mo.Utente;

public class UtenteDAOMySQLJDBCImpl implements UtenteDAO {

    private Connection conn;

    public UtenteDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public Utente findById(int id) {
        Utente utente = null;
        String sql = "SELECT * FROM utente WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) utente = read(rs);
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in findById", e); }
        return utente;
    }

    @Override
    public Utente findByEmail(String email) {
        Utente utente = null;
        String sql = "SELECT * FROM utente WHERE email = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) utente = read(rs);
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in findByEmail", e); }
        return utente;
    }

    @Override
    public Utente create(String nome, String cognome, String email, String password, String ruolo) {
        String sql = "INSERT INTO utente (nome, cognome, email, password, ruolo, bloccato) VALUES (?, ?, ?, ?, ?, 0)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nome); ps.setString(2, cognome); ps.setString(3, email);
            ps.setString(4, password); ps.setString(5, ruolo);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                Utente u = new Utente();
                u.setId(rs.getInt(1)); u.setNome(nome); u.setCognome(cognome);
                u.setEmail(email); u.setPassword(password); u.setRuolo(ruolo); u.setBloccato(false);
                return u;
            }
        } catch (SQLException e) { throw new RuntimeException("Errore in create", e); }
        return null;
    }

    @Override
    public List<Utente> findAll() {
        List<Utente> lista = new ArrayList<>();
        String sql = "SELECT * FROM utente";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(read(rs));
        } catch (SQLException e) { throw new RuntimeException("Errore in findAll", e); }
        return lista;
    }

    @Override
    public void update(Utente utente) {
        String sql = "UPDATE utente SET nome = ?, cognome = ?, email = ?, password = ?, ruolo = ?, bloccato = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utente.getNome()); ps.setString(2, utente.getCognome());
            ps.setString(3, utente.getEmail()); ps.setString(4, utente.getPassword());
            ps.setString(5, utente.getRuolo()); ps.setBoolean(6, utente.isBloccato());
            ps.setInt(7, utente.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in update", e); }
    }

    @Override
    public void delete(Utente utente) {
        String sql = "DELETE FROM utente WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, utente.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in delete", e); }
    }

    @Override
    public Utente findLoggedUtente() {
        // Gestito a livello di Sessione nel controller
        return null;
    }

    @Override
    public void cambiaRuolo(int id, String nuovoRuolo) {
        String sql = "UPDATE utente SET ruolo = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuovoRuolo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in cambiaRuolo", e); }
    }

    @Override
    public void cambiaStatoBlocco(int id, boolean bloccato) {
        String sql = "UPDATE utente SET bloccato = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, bloccato);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException("Errore in cambiaStatoBlocco", e); }
    }

    private Utente read(ResultSet rs) throws SQLException {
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