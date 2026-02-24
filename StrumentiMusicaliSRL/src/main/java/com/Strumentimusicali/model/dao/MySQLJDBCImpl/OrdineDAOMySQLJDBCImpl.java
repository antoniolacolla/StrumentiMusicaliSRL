package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import com.Strumentimusicali.model.dao.OrdineDAO;
import com.Strumentimusicali.model.mo.Ordine;
import com.Strumentimusicali.model.mo.Strumento;

public class OrdineDAOMySQLJDBCImpl implements OrdineDAO {
    Connection conn;
    public OrdineDAOMySQLJDBCImpl(Connection conn) { this.conn = conn; }

    @Override
    public void salva(Ordine ordine) {
        try {
            String sql = "INSERT INTO ordine (id_utente, data, stato, totale, indirizzo, citta, cap, metodo_pagamento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, ordine.getIdUtente());
            ps.setDate(2, java.sql.Date.valueOf(ordine.getData()));
            ps.setString(3, ordine.getStato());
            ps.setDouble(4, ordine.getTotale());
            ps.setString(5, ordine.getIndirizzo());
            ps.setString(6, ordine.getCitta());
            ps.setString(7, ordine.getCap());
            ps.setString(8, ordine.getMetodoPagamento());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                ordine.setId(rs.getLong(1));
            }

            if (ordine.getProdottiAcquistati() != null && !ordine.getProdottiAcquistati().isEmpty()) {
                String sqlDettagli = "INSERT INTO dettaglio_ordine (id_ordine, id_strumento, quantita, prezzo_al_momento_acquisto) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psDettagli = conn.prepareStatement(sqlDettagli)) {
                    for (Map.Entry<Strumento, Integer> entry : ordine.getProdottiAcquistati().entrySet()) {
                        psDettagli.setLong(1, ordine.getId());
                        psDettagli.setInt(2, entry.getKey().getId());
                        psDettagli.setInt(3, entry.getValue());
                        psDettagli.setDouble(4, entry.getKey().getPrezzo());
                        psDettagli.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    @Override
    public Ordine trovaPerId(long idOrdine) {
        Ordine ordine = null;
        String sql = "SELECT * FROM ordine WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idOrdine);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) { ordine = read(rs); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordine;
    }

    @Override
    public List<Ordine> trovaPerIdUtente(int idUtente) {
        List<Ordine> ordini = new ArrayList<>();
        String sql = "SELECT * FROM ordine WHERE id_utente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtente);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) { ordini.add(read(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordini;
    }

    @Override
    public List<Ordine> trovaTutti() {
        List<Ordine> ordini = new ArrayList<>();
        String sql = "SELECT * FROM ordine";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { ordini.add(read(rs)); }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return ordini;
    }

    @Override
    public void aggiorna(Ordine ordine) {
        try {
            String sql = "UPDATE ordine SET stato = ?, indirizzo = ?, citta = ?, cap = ? WHERE id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ordine.getStato()); ps.setString(2, ordine.getIndirizzo());
            ps.setString(3, ordine.getCitta()); ps.setString(4, ordine.getCap());
            ps.setLong(5, ordine.getId()); ps.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private Ordine read(ResultSet rs) throws SQLException {
        Ordine ordine = new Ordine();
        ordine.setId(rs.getLong("id"));
        ordine.setIdUtente(rs.getInt("id_utente"));
        if (rs.getDate("data") != null) { ordine.setData(rs.getDate("data").toLocalDate()); }
        ordine.setStato(rs.getString("stato"));
        ordine.setTotale(rs.getDouble("totale"));
        ordine.setIndirizzo(rs.getString("indirizzo"));
        ordine.setCitta(rs.getString("citta"));
        ordine.setCap(rs.getString("cap"));
        ordine.setMetodoPagamento(rs.getString("metodo_pagamento"));

        ordine.setProdottiAcquistati(caricaDettagliOrdine(ordine.getId()));

        return ordine;
    }

    private Map<Strumento, Integer> caricaDettagliOrdine(long idOrdine) throws SQLException {
        Map<Strumento, Integer> prodottiAcquistati = new HashMap<>();
        String sql = "SELECT d.quantita, d.prezzo_al_momento_acquisto, s.id, s.nome, s.marca, s.url_immagine " +
                "FROM dettaglio_ordine d JOIN strumento s ON d.id_strumento = s.id WHERE d.id_ordine = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idOrdine);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Strumento strumento = new Strumento();
                strumento.setId(rs.getInt("id"));
                strumento.setNome(rs.getString("nome"));
                strumento.setMarca(rs.getString("marca"));
                strumento.setUrlImmagine(rs.getString("url_immagine"));
                strumento.setPrezzo(rs.getDouble("prezzo_al_momento_acquisto"));

                prodottiAcquistati.put(strumento, rs.getInt("quantita"));
            }
        }
        return prodottiAcquistati;
    }
}