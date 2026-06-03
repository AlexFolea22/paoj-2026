package com.pao.project.fooddelivery.repository;

import com.pao.project.fooddelivery.model.Sofer;
import com.pao.project.fooddelivery.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SoferRepository implements Repository<Sofer, Integer> {

    @Override
    public void save(Sofer sofer) {
        String sql = "INSERT INTO sofer (id, nume, prenume, telefon, numar_masina, rating, disponibil) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sofer.getId());
            ps.setString(2, sofer.getNume());
            ps.setString(3, sofer.getPrenume());
            ps.setString(4, sofer.getTelefon());
            ps.setString(5, sofer.getNumarMasina());
            ps.setDouble(6, sofer.getRating());
            ps.setInt(7, sofer.isDisponibil() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Sofer> findById(Integer id) {
        String sql = "SELECT * FROM sofer WHERE id = ?";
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
    public List<Sofer> findAll() {
        String sql = "SELECT * FROM sofer";
        List<Sofer> soferi = new ArrayList<>();
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                soferi.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return soferi;
    }

    @Override
    public void update(Sofer sofer) {
        String sql = "UPDATE sofer SET nume = ?, prenume = ?, telefon = ?, numar_masina = ?, rating = ?, disponibil = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sofer.getNume());
            ps.setString(2, sofer.getPrenume());
            ps.setString(3, sofer.getTelefon());
            ps.setString(4, sofer.getNumarMasina());
            ps.setDouble(5, sofer.getRating());
            ps.setInt(6, sofer.isDisponibil() ? 1 : 0);
            ps.setInt(7, sofer.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(Integer id) {
        String sql = "DELETE FROM sofer WHERE id = ?";
        try (Connection c = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Sofer mapRow(ResultSet rs) throws SQLException {
        Sofer sofer = new Sofer(
                rs.getInt("id"),
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("telefon"),
                rs.getString("numar_masina"),
                rs.getDouble("rating"));
        sofer.setDisponibil(rs.getInt("disponibil") != 0);
        return sofer;
    }
}
