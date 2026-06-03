package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.model.Adresa;
import com.pao.project.fooddelivery.model.Restaurant;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RestaurantRepository implements Repository<Restaurant, Integer> {

    @Override
    public void save(Restaurant restaurant) {
        String sql = "INSERT INTO restaurant (id, nume, oras, strada, numar, rating) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, restaurant.getId());
            ps.setString(2, restaurant.getNume());
            ps.setString(3, restaurant.getAdresa().getOras());
            ps.setString(4, restaurant.getAdresa().getStrada());
            ps.setInt(5, restaurant.getAdresa().getNumar());
            ps.setDouble(6, restaurant.getRating());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Restaurant> findById(Integer id) {
        String sql = "SELECT * FROM restaurant WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Restaurant> findAll() {
        String sql = "SELECT * FROM restaurant";
        List<Restaurant> restaurante = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                restaurante.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return restaurante;
    }

    @Override
    public void update(Restaurant restaurant) {
        String sql = "UPDATE restaurant SET nume = ?, oras = ?, strada = ?, numar = ?, rating = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, restaurant.getNume());
            ps.setString(2, restaurant.getAdresa().getOras());
            ps.setString(3, restaurant.getAdresa().getStrada());
            ps.setInt(4, restaurant.getAdresa().getNumar());
            ps.setDouble(5, restaurant.getRating());
            ps.setInt(6, restaurant.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM restaurant WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        Adresa adresa = new Adresa(rs.getString("oras"), rs.getString("strada"), rs.getInt("numar"));
        return new Restaurant(rs.getInt("id"), rs.getString("nume"), adresa, rs.getDouble("rating"));
    }
}
