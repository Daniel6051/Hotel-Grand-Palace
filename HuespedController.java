package view;

import java.awt.*;

/**
 * SOLID - SRP: Solo gestiona la paleta visual de la aplicación.
 * Centraliza los colores para que cambiar el tema no requiera
 * tocar cada panel individual. (OCP: se extiende sin modificar vistas)
 */
public class HotelTheme {

    // ── Paleta principal ──────────────────────────────────────────
    public static final Color DORADO        = new Color(0xC9A84C);
    public static final Color DORADO_OSCURO = new Color(0x9A7A2E);
    public static final Color DORADO_CLARO  = new Color(0xF0D080);
    public static final Color FONDO         = new Color(0x1A1A2E);
    public static final Color FONDO_PANEL   = new Color(0x16213E);
    public static final Color FONDO_CARD    = new Color(0x0F3460);
    public static final Color TEXTO         = new Color(0xEAEAEA);
    public static final Color TEXTO_GRIS    = new Color(0xAAAAAA);
    public static final Color VERDE         = new Color(0x2ECC71);
    public static final Color ROJO          = new Color(0xE74C3C);
    public static final Color AZUL          = new Color(0x3498DB);
    public static final Color NARANJA       = new Color(0xF39C12);

    // ── Fuentes ───────────────────────────────────────────────────
    public static final Font TITULO   = new Font("Serif", Font.BOLD, 26);
    public static final Font SUBTITULO= new Font("Serif", Font.BOLD, 16);
    public static final Font NORMAL   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BOLD     = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PEQUEÑA  = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font ICONO    = new Font("SansSerif", Font.BOLD, 22);

    // ── Dimensiones ───────────────────────────────────────────────
    public static final Dimension BTN_SIZE = new Dimension(160, 36);
    public static final int PADDING = 12;
    public static final int BORDER_RADIUS = 8;

    public static JButtonStyled botonPrimario(String texto) {
        return new JButtonStyled(texto, DORADO, FONDO);
    }

    public static JButtonStyled botonPeligro(String texto) {
        return new JButtonStyled(texto, ROJO, Color.WHITE);
    }

    public static JButtonStyled botonSecundario(String texto) {
        return new JButtonStyled(texto, FONDO_CARD, DORADO);
    }

    public static JButtonStyled botonExito(String texto) {
        return new JButtonStyled(texto, VERDE, FONDO);
    }
}
