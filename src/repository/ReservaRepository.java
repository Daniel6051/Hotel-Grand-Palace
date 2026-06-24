package repository;

import model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaRepository implements Repositorio<Reserva, Integer> {

    // Instanciamos los repositorios para armar el objeto completo al traerlo de la BD
    private final HuespedRepository huespedRepo = new HuespedRepository();
    private final HabitacionRepository habitacionRepo = new HabitacionRepository();

    @Override
    public void guardar(Reserva reserva) {
        String sql = "INSERT INTO reserva (huesped_dni, habitacion_numero, fecha_ingreso, fecha_egreso, cantidad_huespedes, estado, monto_total, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, reserva.getHuesped().getDni());
            ps.setInt(2, reserva.getHabitacion().getNumero());
            ps.setDate(3, Date.valueOf(reserva.getFechaIngreso()));
            ps.setDate(4, Date.valueOf(reserva.getFechaEgreso()));
            ps.setInt(5, reserva.getCantidadHuespedes());
            ps.setString(6, reserva.getEstado().name());
            ps.setDouble(7, reserva.getMontoTotal());
            ps.setString(8, reserva.getObservaciones());
            
            ps.executeUpdate();
            
            // Recuperamos el ID autoincremental que le dio MySQL y se lo asignamos al objeto Java
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    reserva.setId(rs.getInt(1));
                }
            }
            
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar reserva: " + e.getMessage());
        }
    }

    @Override
    public Optional<Reserva> buscarPorId(Integer id) {
        String sql = "SELECT * FROM reserva WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Reserva> obtenerTodos() {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reserva";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearReserva(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM reserva WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar reserva: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Reserva reserva) {
        String sql = "UPDATE reserva SET estado = ? WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, reserva.getEstado().name());
            ps.setInt(2, reserva.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar reserva: " + e.getMessage());
        }
    }

    public List<Reserva> obtenerActivas() {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reserva WHERE estado IN ('CONFIRMADA', 'ACTIVA')";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearReserva(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    public List<Reserva> obtenerPorHuesped(String dni) {
        List<Reserva> lista = new ArrayList<>();
        String sql = "SELECT * FROM reserva WHERE huesped_dni = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearReserva(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        // Traemos los objetos anidados buscando en la BD
        Huesped huesped = huespedRepo.buscarPorId(rs.getString("huesped_dni")).orElse(null);
        Habitacion habitacion = habitacionRepo.buscarPorId(rs.getInt("habitacion_numero")).orElse(null);
        
        LocalDate ingreso = rs.getDate("fecha_ingreso").toLocalDate();
        LocalDate egreso = rs.getDate("fecha_egreso").toLocalDate();
        
        Reserva reserva = new Reserva(huesped, habitacion, ingreso, egreso,
                rs.getInt("cantidad_huespedes"), rs.getString("observaciones"));
        
        // Asignamos el estado real y el ID de la base de datos
        reserva.setId(rs.getInt("id"));
        reserva.setEstado(Reserva.EstadoReserva.valueOf(rs.getString("estado")));
        
        return reserva;
    }
}