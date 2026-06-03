package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ComandaRepository {

    public void plaseazaComanda(int comandaId, int clientId, int restaurantId,
                                int[] produsIds, int[] cantitati, String metodaPlata) {
        Connection c = null;
        try {
            c = DatabaseConnection.getInstance().getConnection();
            c.setAutoCommit(false);

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO comanda (id, client_id, restaurant_id, status) VALUES (?, ?, ?, 'PLASATA')")) {
                ps.setInt(1, comandaId);
                ps.setInt(2, clientId);
                ps.setInt(3, restaurantId);
                ps.executeUpdate();
            }

            double total = 0;
            for (int i = 0; i < produsIds.length; i++) {
                double pret = pretProdus(c, produsIds[i]);
                total += pret * cantitati[i];
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO linie_comanda (comanda_id, produs_id, cantitate) VALUES (?, ?, ?)")) {
                    ps.setInt(1, comandaId);
                    ps.setInt(2, produsIds[i]);
                    ps.setInt(3, cantitati[i]);
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO plata (comanda_id, suma, metoda, confirmata) VALUES (?, ?, ?, 1)")) {
                ps.setInt(1, comandaId);
                ps.setDouble(2, total);
                ps.setString(3, metodaPlata);
                ps.executeUpdate();
            }

            c.commit();
        } catch (SQLException e) {
            if (c != null) {
                try {
                    c.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (c != null) {
                try {
                    c.setAutoCommit(true);
                    c.close();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
        }
    }

    private double pretProdus(Connection c, int produsId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT pret FROM produs WHERE id = ?")) {
            ps.setInt(1, produsId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("pret");
                }
                throw new SQLException("produs inexistent: " + produsId);
            }
        }
    }

    public void actualizeazaStatus(int comandaId, String status) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE comanda SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void asigneazaSofer(int comandaId, int soferId) {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE comanda SET sofer_id = ? WHERE id = ?")) {
            ps.setInt(1, soferId);
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> comenziClient(int clientId) {
        String sql = "SELECT cmd.id, r.nume AS restaurant, cmd.status " +
                "FROM comanda cmd " +
                "JOIN restaurant r ON cmd.restaurant_id = r.id " +
                "JOIN client cl ON cmd.client_id = cl.id " +
                "WHERE cl.id = ?";
        List<String> rezultat = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add("Comanda " + rs.getInt("id") + " la " + rs.getString("restaurant")
                            + " (" + rs.getString("status") + ")");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rezultat;
    }

    public int urmatorId() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 AS next FROM comanda");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("next");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> toateComenzile() {
        List<String> rezultat = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, status FROM comanda");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rezultat.add(rs.getInt("id") + " - " + rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rezultat;
    }

    public double venitTotal() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT SUM(suma) AS venit FROM plata");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("venit");
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> totalPerComanda() {
        String sql = "SELECT cmd.id, SUM(lc.cantitate * p.pret) AS total " +
                "FROM comanda cmd " +
                "JOIN linie_comanda lc ON lc.comanda_id = cmd.id " +
                "JOIN produs p ON p.id = lc.produs_id " +
                "GROUP BY cmd.id";
        List<String> rezultat = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rezultat.add("Comanda " + rs.getInt("id") + ": total " + rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rezultat;
    }
}
