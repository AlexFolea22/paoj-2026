package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.model.Review;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewRepository {

    public void save(Review review) {
        String sql = "INSERT INTO review (id, client_id, restaurant_id, nota, comentariu) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, review.getId());
            ps.setInt(2, review.getClient().getId());
            ps.setInt(3, review.getRestaurant().getId());
            ps.setInt(4, review.getNota());
            ps.setString(5, review.getComentariu());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int urmatorId() {
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 AS next FROM review");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt("next");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<String> reviewuriRestaurant(int restaurantId) {
        String sql = "SELECT r.nota, r.comentariu, cl.nume AS client " +
                "FROM review r JOIN client cl ON r.client_id = cl.id " +
                "WHERE r.restaurant_id = ?";
        List<String> rezultat = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rezultat.add(rs.getString("client") + ": " + rs.getInt("nota") + " - " + rs.getString("comentariu"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return rezultat;
    }
}
