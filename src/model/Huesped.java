package model;

public class Huesped {

    private String dni;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String nacionalidad;
    private NivelHuesped nivel; // ¡Nuevo atributo!

    public Huesped(String dni, String nombre, String apellido,
                   String email, String telefono, String nacionalidad, NivelHuesped nivel) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.telefono = telefono;
        this.nacionalidad = nacionalidad;
        this.nivel = nivel != null ? nivel : NivelHuesped.BRONCE;
    }

    public String getDni()              { return dni; }
    public String getNombre()           { return nombre; }
    public String getApellido()         { return apellido; }
    public String getNombreCompleto()   { return nombre + " " + apellido; }
    public String getEmail()            { return email; }
    public void   setEmail(String e)    { this.email = e; }
    public String getTelefono()         { return telefono; }
    public void   setTelefono(String t) { this.telefono = t; }
    public String getNacionalidad()     { return nacionalidad; }
    public NivelHuesped getNivel()      { return nivel; }
    public void   setNivel(NivelHuesped n){ this.nivel = n; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s - %s (%s)", dni, nombre, apellido, nacionalidad, nivel);
    }
}