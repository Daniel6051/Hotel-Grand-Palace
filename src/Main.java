/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║         HOTEL GRAND PALACE — Sistema de Gestión              ║
 * ║                                                              ║
 * ║  Arquitectura MVC y principios SOLID aplicados.              ║
 * ║  Persistencia: MySQL (JDBC).                                 ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class Main {

    public static void main(String[] args) {
        // Instanciamos el ensamblador de la aplicación y le damos arranque
        HotelApp app = new HotelApp();
        app.arrancar();
    }
    
}