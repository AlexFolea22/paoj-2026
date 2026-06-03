package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.model.Produs;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MeniuRepository {

    public void adaugaInMeniu(int restaurantId, int produsId) {
        String sql = "INSERT INTO meniu (restaurant_id, produs_id) VALUES (?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            ps.setInt(2, produsId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Produs> produseRestaurant(int restaurantId) {
        String sql = "SELECT p.id, p.nume, p.categorie, p.pret " +
                "FROM produs p JOIN meniu m ON p.id = m.produs_id " +
                "WHERE m.restaurant_id = ?";
        List<Produs> produse = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produse.add(new Produs(rs.getInt("id"), rs.getString("nume"),
                            rs.getString("categorie"), rs.getDouble("pret")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return produse;
    }
}
