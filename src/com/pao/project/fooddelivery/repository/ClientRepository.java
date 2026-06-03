package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.model.Adresa;
import com.pao.project.fooddelivery.model.Client;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository implements Repository<Client, Integer> {

    @Override
    public void save(Client client) {
        String sql = "INSERT INTO client (id, nume, prenume, email, telefon, oras, strada, numar) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, client.getId());
            ps.setString(2, client.getNume());
            ps.setString(3, client.getPrenume());
            ps.setString(4, client.getEmail());
            ps.setString(5, client.getTelefon());
            ps.setString(6, client.getAdresa().getOras());
            ps.setString(7, client.getAdresa().getStrada());
            ps.setInt(8, client.getAdresa().getNumar());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Client> findById(Integer id) {
        String sql = "SELECT * FROM client WHERE id = ?";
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
    public List<Client> findAll() {
        String sql = "SELECT * FROM client";
        List<Client> clienti = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clienti.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return clienti;
    }

    @Override
    public void update(Client client) {
        String sql = "UPDATE client SET nume = ?, prenume = ?, email = ?, telefon = ?, oras = ?, strada = ?, numar = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, client.getNume());
            ps.setString(2, client.getPrenume());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelefon());
            ps.setString(5, client.getAdresa().getOras());
            ps.setString(6, client.getAdresa().getStrada());
            ps.setInt(7, client.getAdresa().getNumar());
            ps.setInt(8, client.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM client WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Adresa adresa = new Adresa(rs.getString("oras"), rs.getString("strada"), rs.getInt("numar"));
        return new Client(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("email"),
                rs.getString("telefon"),
                adresa);
    }
}
