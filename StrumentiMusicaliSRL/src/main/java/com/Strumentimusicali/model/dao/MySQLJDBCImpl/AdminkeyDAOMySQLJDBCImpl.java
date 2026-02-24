package com.Strumentimusicali.model.dao.MySQLJDBCImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.Strumentimusicali.model.dao.AdminkeyDAO;
import com.Strumentimusicali.model.mo.Adminkey;

public class AdminkeyDAOMySQLJDBCImpl implements AdminkeyDAO {
    Connection conn;

    public AdminkeyDAOMySQLJDBCImpl(Connection conn) {
        this.conn = conn;
    }

    @Override
    public Adminkey create(String key) {
        Adminkey adminkey = new Adminkey();
        adminkey.setKey(key);

        try {
            String sql = "INSERT INTO adminkey (`key`) VALUES (?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, adminkey.getKey());
            ps.executeUpdate();
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
        return adminkey;
    }

    @Override
    public void update(Adminkey adminkey) {
        try {
            String sql = "UPDATE adminkey SET `key` = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, adminkey.getKey());
            ps.executeUpdate();
        } catch(SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String Checkkey() {
        try {
            String sql = "SELECT `key` FROM adminkey LIMIT 1";
            PreparedStatement ps = conn.prepareStatement(sql);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("key");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }
}