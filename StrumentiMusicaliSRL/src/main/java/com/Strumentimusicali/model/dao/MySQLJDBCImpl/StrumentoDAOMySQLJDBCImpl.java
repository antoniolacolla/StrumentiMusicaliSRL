package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import com.Strumentimusicali.model.dao.StrumentoDAO;
import com.Strumentimusicali.model.mo.Strumento;

public class StrumentoDAOMySQLJDBCImpl implements StrumentoDAO {
    Connection conn;
    public StrumentoDAOMySQLJDBCImpl(Connection conn) { this.conn = conn; }

    @Override
    public Strumento create(String nome, String marca, String categoria, String descrizione, double prezzo, int quantitaDisponibile, String urlImmagine, boolean inVetrina) {
        Strumento strumento = new Strumento();
        strumento.setNome(nome); strumento.setMarca(marca); strumento.setCategoria(categoria);
        strumento.setDescrizione(descrizione); strumento.setPrezzo(prezzo);
        strumento.setQuantitaDisponibile(quantitaDisponibile); strumento.setUrlImmagine(urlImmagine);
        strumento.setInVetrina(inVetrina); strumento.setAttivo(true);

        try {
            String sql = "INSERT INTO strumento (nome, marca, categoria, descrizione, prezzo, quantita_disponibile, url_immagine, in_vetrina, attivo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, true)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, strumento.getNome()); ps.setString(2, strumento.getMarca());
            ps.setString(3, strumento.getCategoria()); ps.setString(4, strumento.getDescrizione());
            ps.setDouble(5, strumento.getPrezzo()); ps.setInt(6, strumento.getQuantitaDisponibile());
            ps.setString(7, strumento.getUrlImmagine()); ps.setBoolean(8, strumento.isInVetrina());
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) { strumento.setId(rs.getInt(1)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return strumento;
    }

    @Override
    public void update(Strumento strumento) {
        try {
            String sql = "UPDATE strumento SET nome = ?, marca = ?, categoria = ?, descrizione = ?, prezzo = ?, quantita_disponibile = ?, url_immagine = ?, in_vetrina = ?, attivo = ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, strumento.getNome()); ps.setString(2, strumento.getMarca());
            ps.setString(3, strumento.getCategoria()); ps.setString(4, strumento.getDescrizione());
            ps.setDouble(5, strumento.getPrezzo()); ps.setInt(6, strumento.getQuantitaDisponibile());
            ps.setString(7, strumento.getUrlImmagine()); ps.setBoolean(8, strumento.isInVetrina());
            ps.setBoolean(9, strumento.isAttivo()); ps.setInt(10, strumento.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public void delete(Strumento strumento) {
        try {
            String sql = "UPDATE strumento SET attivo = false WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, strumento.getId()); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Strumento findById(int id) {
        Strumento strumento = null;
        String sql = "SELECT * FROM strumento WHERE id = ? AND attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) { strumento = read(rs); } }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return strumento;
    }

    @Override
    public List<Strumento> findAll() {
        List<Strumento> strumenti = new ArrayList<>();
        String sql = "SELECT * FROM strumento WHERE attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { strumenti.add(read(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return strumenti;
    }

    @Override
    public List<Strumento> findInVetrina() {
        List<Strumento> strumenti = new ArrayList<>();
        String sql = "SELECT * FROM strumento WHERE in_vetrina = true AND attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { strumenti.add(read(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return strumenti;
    }

    @Override
    public void aggiornaQuantita(int id, int nuovaQuantita) {
        String sql = "UPDATE strumento SET quantita_disponibile = ? WHERE id = ? AND attivo = true";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nuovaQuantita); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override public List<Strumento> findByCategoria(String categoria) { return new ArrayList<>(); }
    @Override public List<Strumento> findByMarca(String marca) { return new ArrayList<>(); }
    @Override public List<Strumento> findByNome(String nome) { return new ArrayList<>(); }
    @Override public List<Strumento> findByFilters(String categoria, String marca, Double minPrice, Double maxPrice) { return new ArrayList<>(); }

    Strumento read(ResultSet rs) throws SQLException {
        Strumento strumento = new Strumento();
        strumento.setId(rs.getInt("id"));
        strumento.setNome(rs.getString("nome"));
        strumento.setMarca(rs.getString("marca"));
        strumento.setCategoria(rs.getString("categoria"));
        strumento.setDescrizione(rs.getString("descrizione"));
        strumento.setPrezzo(rs.getDouble("prezzo"));
        strumento.setQuantitaDisponibile(rs.getInt("quantita_disponibile"));
        strumento.setUrlImmagine(rs.getString("url_immagine"));
        strumento.setInVetrina(rs.getBoolean("in_vetrina"));
        strumento.setAttivo(rs.getBoolean("attivo"));
        return strumento;
    }
}