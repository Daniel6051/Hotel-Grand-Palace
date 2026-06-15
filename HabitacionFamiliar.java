package model;

/**
 * SOLID — SRP: Esta clase SOLO representa los datos de un huésped.
 * No tiene lógica de reservas ni de facturación.
 *
 * Se agregó el campo {@code tipoCliente} para soportar el sistema
 * de beneficios por membresía sin romper ninguna clase existente (OCP).
 */
public class Huesped {

    private String      dni;
    private String      nombre;
    private String      apellido;
    private String      email;
    private String      telefono;
    private String      nacionalidad;
    private TipoCliente tipoCliente;

    /** Constructor completo con tipo de cliente explícito. */
    public Huesped(String dni, String nombre, String apellido,
                   String email, String telefono, String nacionalidad,
                   TipoCliente tipoCliente) {
        this.dni          = dni;
        this.nombre       = nombre;
        this.apellido     = apellido;
        this.email        = email;
        this.telefono     = telefono;
        this.nacionalidad = nacionalidad;
        this.tipoCliente  = tipoCliente;
    }

    /** Constructor de compatibilidad: asigna ESTANDAR por defecto. */
    public Huesped(String dni, String nombre, String apellido,
                   String email, String telefono, String nacionalidad) {
        this(dni, nombre, apellido, email, telefono, nacionalidad, TipoCliente.ESTANDAR);
    }

    // ── Getters / Setters ─────────────────────────────────────────

    public String      getDni()              { return dni; }
    public String      getNombre()           { return nombre; }
    public String      getApellido()         { return apellido; }
    public String      getNombreCompleto()   { return nombre + " " + apellido; }
    public String      getEmail()            { return email; }
    public void        setEmail(String e)    { this.email = e; }
    public String      getTelefono()         { return telefono; }
    public void        setTelefono(String t) { this.telefono = t; }
    public String      getNacionalidad()     { return nacionalidad; }
    public TipoCliente getTipoCliente()      { return tipoCliente; }
    public void        setTipoCliente(TipoCliente t) { this.tipoCliente = t; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s - %s (%s)",
                dni, nombre, apellido, nacionalidad, tipoCliente.getNombre());
    }
}
