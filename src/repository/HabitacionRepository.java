package repository;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class HabitacionRepository implements Repositorio<Habitacion, Integer> {

    @Override
    public void guardar(Habitacion h) {
        String sql = "INSERT INTO habitacion (numero, tipo, piso, precio_base, estrategia_precio, ocupada, descripcion, capacidad_maxima, vista_mar, con_desayuno, cantidad_ambientes, con_jacuzzi, cantidad_camas, con_litera) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, h.getNumero());
            ps.setString(2, h.getTipo().split(" ")[0]); // Ej: "Simple", "Doble"
            ps.setInt(3, h.getPiso());
            ps.setDouble(4, h.getPrecioBase());
            ps.setString(5, h.getEstrategiaPrecios().getClass().getSimpleName());
            ps.setBoolean(6, h.isOcupada());
            ps.setString(7, h.getDescripcion());
            ps.setInt(8, h.getCapacidadMaxima());

            // Campos específicos en NULL por defecto
            ps.setNull(9, Types.BOOLEAN); ps.setNull(10, Types.BOOLEAN);
            ps.setNull(11, Types.INTEGER); ps.setNull(12, Types.BOOLEAN);
            ps.setNull(13, Types.INTEGER); ps.setNull(14, Types.BOOLEAN);

            if (h instanceof HabitacionSimple) {
                ps.setBoolean(9, ((HabitacionSimple) h).isTieneVistaMar());
            } else if (h instanceof HabitacionDoble) {
                ps.setBoolean(10, ((HabitacionDoble) h).isConDesayuno());
            } else if (h instanceof Suite) {
                ps.setInt(11, ((Suite) h).getCantidadAmbientes());
                ps.setBoolean(12, ((Suite) h).isConJacuzzi());
            } else if (h instanceof HabitacionFamiliar) {
                ps.setInt(13, ((HabitacionFamiliar) h).getCantidadCamas());
                ps.setBoolean(14, ((HabitacionFamiliar) h).isConLitera());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar habitación: " + e.getMessage());
        }
    }

    @Override
    public Optional<Habitacion> buscarPorId(Integer numero) {
        String sql = "SELECT * FROM habitacion WHERE numero = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapearHabitacion(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Habitacion> obtenerTodos() {
        List<Habitacion> lista = new ArrayList<>();
        String sql = "SELECT * FROM habitacion";
        try (Connection con = ConexionBD.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearHabitacion(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public void eliminar(Integer numero) {
        String sql = "DELETE FROM habitacion WHERE numero = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar habitación: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(Habitacion h) {
        String sql = "UPDATE habitacion SET ocupada = ?, estrategia_precio = ? WHERE numero = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, h.isOcupada());
            ps.setString(2, h.getEstrategiaPrecios().getClass().getSimpleName());
            ps.setInt(3, h.getNumero());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar habitación: " + e.getMessage());
        }
    }

    public List<Habitacion> obtenerDisponibles() {
        return obtenerTodos().stream().filter(h -> !h.isOcupada()).collect(Collectors.toList());
    }

    private Habitacion mapearHabitacion(ResultSet rs) throws SQLException {
        String tipo = rs.getString("tipo");
        int num = rs.getInt("numero");
        int piso = rs.getInt("piso");
        
        Habitacion hab = null;
        switch (tipo) {
            case "Simple":
                hab = new HabitacionSimple(num, piso, rs.getBoolean("vista_mar")); break;
            case "Doble":
                hab = new HabitacionDoble(num, piso, rs.getBoolean("con_desayuno")); break;
            case "Suite":
                hab = new Suite(num, piso, rs.getInt("cantidad_ambientes"), rs.getBoolean("con_jacuzzi")); break;
            case "Familiar":
                hab = new HabitacionFamiliar(num, piso, rs.getInt("cantidad_camas"), rs.getBoolean("con_litera")); break;
        }

        if (hab != null) {
            hab.setOcupada(rs.getBoolean("ocupada"));
            String estrategia = rs.getString("estrategia_precio");
            switch (estrategia) {
                case "TemporadaAlta": hab.setEstrategiaPrecios(new EstrategiasPrecio.TemporadaAlta()); break;
                case "Descuento": hab.setEstrategiaPrecios(new EstrategiasPrecio.Descuento(0.15)); break;
                case "Corporativa": hab.setEstrategiaPrecios(new EstrategiasPrecio.Corporativa(22000.0)); break;
                default: hab.setEstrategiaPrecios(new EstrategiasPrecio.Estandar()); break;
            }
        }
        return hab;
    }
}