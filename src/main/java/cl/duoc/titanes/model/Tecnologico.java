package cl.duoc.titanes.model;

/**
 * Titán que depende de entrenamiento marcial, gadgets o ingeniería cibernética.
 * Costo de mantenimiento: base de $18.000; si usa vehículo propio, +30%.
 */
public class Tecnologico extends Titan {

    public static final String TIPO = "Tecnológico";
    private static final double COSTO_BASE = 18000;
    private static final double RECARGO_VEHICULO = 0.30;

    private boolean usaVehiculoPropio;

    public Tecnologico(String alias, int edad, int nivelEntrenamiento, boolean usaVehiculoPropio) {
        super(alias, edad, nivelEntrenamiento);
        this.usaVehiculoPropio = usaVehiculoPropio;
    }

    public boolean isUsaVehiculoPropio() {
        return usaVehiculoPropio;
    }

    public void setUsaVehiculoPropio(boolean usaVehiculoPropio) {
        this.usaVehiculoPropio = usaVehiculoPropio;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMantenimiento() {
        double costo = COSTO_BASE;
        if (usaVehiculoPropio) {
            costo += COSTO_BASE * RECARGO_VEHICULO;
        }
        return costo;
    }
}
