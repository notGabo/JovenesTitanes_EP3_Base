package cl.duoc.titanes.model;

/**
 * Datos comunes de todos los integrantes de los Jóvenes Titanes.
 * El identificador (id) vale 0 mientras el titán no ha sido almacenado.
 */
public abstract class Titan {

    public static final int EDAD_MINIMA = 13;
    public static final int EDAD_MAXIMA = 22;
    public static final int ENTRENAMIENTO_MINIMO = 1;
    public static final int ENTRENAMIENTO_MAXIMO = 100;

    private int id;
    private String alias;
    private int edad;
    private int nivelEntrenamiento;

    protected Titan(String alias, int edad, int nivelEntrenamiento) {
        setAlias(alias);
        setEdad(edad);
        setNivelEntrenamiento(nivelEntrenamiento);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        if (alias == null || alias.isBlank()) {
            throw new IllegalArgumentException("El alias no puede estar vacío.");
        }
        this.alias = alias.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < EDAD_MINIMA || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("La edad debe estar entre 13 y 22 años.");
        }
        this.edad = edad;
    }

    public int getNivelEntrenamiento() {
        return nivelEntrenamiento;
    }

    public void setNivelEntrenamiento(int nivelEntrenamiento) {
        if (nivelEntrenamiento < ENTRENAMIENTO_MINIMO || nivelEntrenamiento > ENTRENAMIENTO_MAXIMO) {
            throw new IllegalArgumentException("El nivel de entrenamiento debe estar entre 1 y 100.");
        }
        this.nivelEntrenamiento = nivelEntrenamiento;
    }

    /** @return tipo de titán: "Supernatural" o "Tecnológico". */
    public abstract String getTipo();

    /** @return costo mensual de mantenimiento y soporte en la Torre Titán, en dólares. */
    public abstract double calcularCostoMantenimiento();
}
