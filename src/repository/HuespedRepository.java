package repository;

import model.Huesped;
import model.NivelHuesped;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HuespedRepository implements Repositorio<Huesped, String> {

    @Override
    public void guardar(Huesped huesped) {
        String sql = "INSERT INTO huesped (dni, nombre, apellido, email, telefono, nacionalidad, nivel) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, huesped.getDni());
            ps.setString(2, huesped.getNombre());
            ps.setString(3, huesped.getApellido());
            ps.setString(4, huesped.getEmail());
            ps.setString(5, huesped.getTelefono());
            ps.setString(6, huesped.getNacionalidad());
            ps.setString(7, huesped.getNivel().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar huésped: " + e.getMessage());
        }
    }

    @Override
    public Optional<Huesped> buscarPorId(String dni) {
        String sql = "SELECT * FROM huesped WHERE dni = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapearHuesped(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Huesped> obtenerTodos() {
        List<Huesped> lista = new ArrayList<>();
        String sql = "SELECT * FROM huesped";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearHuesped(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public void eliminar(String dni) {
        String sql = "DELETE FROM huesped WHERE dni = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar huésped: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Huesped huesped) {
        String sql = "UPDATE huesped SET nombre=?, apellido=?, email=?, telefono=?, nacionalidad=?, nivel=? WHERE dni=?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, huesped.getNombre());
            ps.setString(2, huesped.getApellido());
            ps.setString(3, huesped.getEmail());
            ps.setString(4, huesped.getTelefono());
            ps.setString(5, huesped.getNacionalidad());
            ps.setString(6, huesped.getNivel().name());
            ps.setString(7, huesped.getDni());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar huésped: " + e.getMessage());
        }
    }

    public List<Huesped> buscarPorNombre(String nombre) {
        List<Huesped> lista = new ArrayList<>();
        String sql = "SELECT * FROM huesped WHERE LOWER(CONCAT(nombre, ' ', apellido)) LIKE ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearHuesped(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean existePorDni(String dni) {
        return buscarPorId(dni).isPresent();
    }

    private Huesped mapearHuesped(ResultSet rs) throws SQLException {
        return new Huesped(
            rs.getString("dni"),
            rs.getString("nombre"),
            rs.getString("apellido"),
            rs.getString("email"),
            rs.getString("telefono"),
            rs.getString("nacionalidad"),
            NivelHuesped.valueOf(rs.getString("nivel")) // Leemos el nivel de la BD
        );
    }
}