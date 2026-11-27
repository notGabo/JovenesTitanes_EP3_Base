package cl.duoc.titanes.model;

/**
 * Titán con habilidades alienígenas, místicas o metahumanas.
 * Costo de mantenimiento: base de $25.000; si no tiene control estable, +35%.
 */
public class Supernatural extends Titan implements Patrullable {

    public static final String TIPO = "Supernatural";
    private static final double COSTO_BASE = 25000;
    private static final double RECARGO_INESTABLE = 0.35;

    private String origenPoder;
    private boolean controlEstable;
    private boolean disponiblePatrulla;

    public Supernatural(String alias, int edad, int nivelEntrenamiento, String origenPoder,
                        boolean controlEstable, boolean disponiblePatrulla) {
        super(alias, edad, nivelEntrenamiento);
        setOrigenPoder(origenPoder);
        this.controlEstable = controlEstable;
        this.disponiblePatrulla = disponiblePatrulla;
    }

    public String getOrigenPoder() {
        return origenPoder;
    }

    public void setOrigenPoder(String origenPoder) {
        if (origenPoder == null || origenPoder.isBlank()) {
            throw new IllegalArgumentException("El origen del poder no puede estar vacío.");
        }
        this.origenPoder = origenPoder.trim();
    }

    public boolean isControlEstable() {
        return controlEstable;
    }

    public void setControlEstable(boolean controlEstable) {
        this.controlEstable = controlEstable;
    }

    @Override
    public boolean isDisponiblePatrulla() {
        return disponiblePatrulla;
    }

    @Override
    public void setDisponiblePatrulla(boolean disponiblePatrulla) {
        this.disponiblePatrulla = disponiblePatrulla;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantenimiento() {
        double costo = COSTO_BASE;
        if (!controlEstable) {
            costo += COSTO_BASE * RECARGO_INESTABLE;
        }
        return costo;
    }
}
