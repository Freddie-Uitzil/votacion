package mx.uady.ciudadanovota.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import mx.uady.ciudadanovota.observer.Observer;
import mx.uady.ciudadanovota.utiles.LogicaDelCurp;

@Entity
@Table(name = "ciudadano")
public class Ciudadano implements Observer {

    // --- Constantes de negocio ---
    public static final String TIPO_INDEPENDIENTE = "INDEPENDIENTE";
    public static final String TIPO_DEPENDIENTE   = "DEPENDIENTE";
    private static final int MAX_DEPENDIENTES     = 3;

    // --- Atributos mapeados a BD ---

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombre", length = 255)
    private String nombre;

    @Column(name = "apellido", length = 255)
    private String apellido;

    @Column(name = "birthDate", length = 200)
    private LocalDate birthDate;

    @ManyToOne
    @JoinColumn(name = "distrito_id")
    private DistritoModel distritoAsignado;

    @ManyToOne
    @JoinColumn(name = "voto_corredor_id")
    private Corredores votoCorredores;

    @ManyToOne
    @JoinColumn(name = "voto_proyecto_id")
    private Proyectos votoProyecto;

    @Column(name = "ubicacion", length = 500)
    private String ubicacion;

    @Column(name = "curp", length = 18, unique = true)
    private String curp;

    @Column(name = "curp_padre", length = 18)
    private String curpPadre;

    @Column(name = "type", length = 20)
    private String type;

    @ManyToOne
    @JoinColumn(name = "padre_id")
    private Ciudadano padre;

    @OneToMany(mappedBy = "padre", cascade = CascadeType.ALL)
    private List<Ciudadano> dependientes = new ArrayList<>();

    // --- Constructores ---

    public Ciudadano() {
        // La lista ya se inicializa arriba, aquí no hace falta hacer nada más.
    }

    public Ciudadano(String nombre,
                     String apellido,
                     DistritoModel distritoAsignado,
                     String ubicacion,
                     String curp) {

        this.nombre = nombre;
        this.apellido = apellido;
        this.distritoAsignado = distritoAsignado;
        this.votoCorredores = null;
        this.votoProyecto = null;
        this.ubicacion = ubicacion;

        // Centralizamos toda la lógica de CURP en un solo método
        aplicarCurpYDerivados(curp);
    }

    // --- Lógica de negocio ---

    /**
     * Aplica la CURP al ciudadano, validando formato y derivando fecha de nacimiento y tipo.
     */
    private void aplicarCurpYDerivados(String curp) {
        if (curp == null || curp.length() != 18) {
            throw new IllegalArgumentException(
                    "La CURP debe tener exactamente 18 caracteres. CURP proporcionado: " +
                            (curp == null ? "null" : curp + " (longitud: " + curp.length() + ")")
            );
        }

        String curpNormalizada = curp.toUpperCase();

        if (!LogicaDelCurp.validarFormatoCurp(curpNormalizada)) {
            throw new IllegalArgumentException(
                    "El formato de la CURP es inválido o no es de Yucatán: " + curpNormalizada
            );
        }

        this.curp = curpNormalizada;
        this.birthDate = LogicaDelCurp.extraerFechaNacimiento(curpNormalizada);
        this.type = LogicaDelCurp.determinarTipo(curpNormalizada);
    }

    public boolean agregarDependiente(Ciudadano dependiente) {
        if (!esIndependiente()) {
            throw new IllegalStateException("Solo ciudadanos independientes pueden tener dependientes.");
        }

        if (this.dependientes.size() >= MAX_DEPENDIENTES) {
            throw new IllegalStateException("Un ciudadano independiente solo puede tener máximo " + MAX_DEPENDIENTES + " dependientes.");
        }

        if (!dependiente.esDependiente()) {
            throw new IllegalArgumentException("Solo se pueden agregar ciudadanos de tipo DEPENDIENTE.");
        }

        dependiente.setPadre(this);
        dependiente.setCurpPadre(this.curp);
        this.dependientes.add(dependiente);

        return true;
    }

    public boolean votarCorredor(Corredores corredores) {
        if (this.votoCorredores != null) {
            throw new IllegalStateException(
                    nombre + " " + apellido + " ya votó por el corredor " +
                            this.votoCorredores.getName() + ". No puede votar otra vez."
            );
        }

        if (!corredores.getDistritoModel().equals(this.distritoAsignado)) {
            throw new IllegalArgumentException("Solo puedes votar por corredores de tu distrito.");
        }

        this.votoCorredores = corredores;
        return true;
    }

    public boolean votarProyecto(Proyectos proyecto) {
        if (this.votoProyecto != null) {
            throw new IllegalStateException(
                    nombre + " " + apellido + " ya votó por el proyecto " +
                            this.votoProyecto.getName() + ". No puede votar otra vez."
            );
        }

        if (!proyecto.getDistritos().equals(this.distritoAsignado)) {
            throw new IllegalArgumentException("Solo puedes votar por proyectos de tu distrito.");
        }

        this.votoProyecto = proyecto;
        return true;
    }

    public boolean esIndependiente() {
        return TIPO_INDEPENDIENTE.equals(this.type);
    }

    public boolean esDependiente() {
        return TIPO_DEPENDIENTE.equals(this.type);
    }

    /**
     * Verifica si el ciudadano ha votado completamente (corredor Y proyecto)
     */
    public boolean haVotado() {
        return this.votoCorredores != null && this.votoProyecto != null;
    }

    /**
     * Obtiene información del ciudadano para mostrar el mensaje
     */
    public String getInfoCompleta() {
        return nombre + " " + apellido +
                " (CURP: " + curp +
                ", Distrito: " + distritoAsignado.getName() + ")";
    }

    // --- Observer ---

    @Override
    public void update(Mensaje mensaje) {

    }

    // --- Getters y setters  ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public DistritoModel getDistritoAsignado() {
        return distritoAsignado;
    }

    public void setDistritoAsignado(DistritoModel distritoAsignado) {
        this.distritoAsignado = distritoAsignado;
    }

    public Corredores getVotoCorredor() {
        return votoCorredores;
    }

    // Mantengo el nombre raro para no romper el resto del código
    public void setVotoCorredorvotoCorredor(Corredores votoCorredores) {
        this.votoCorredores = votoCorredores;
    }

    // Si quieres, además puedes usar este nombre más limpio:
    public void setVotoCorredor(Corredores votoCorredores) {
        this.votoCorredores = votoCorredores;
    }

    public Proyectos getVotoProyecto() {
        return votoProyecto;
    }

    public void setVotoProyecto(Proyectos votoProyecto) {
        this.votoProyecto = votoProyecto;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getCurp() {
        return curp;
    }

    public void setCurp(String curp) {
        // Reuso la misma lógica para asegurar consistencia
        aplicarCurpYDerivados(curp);
    }

    public String getCurpPadre() {
        return curpPadre;
    }

    public void setCurpPadre(String curpPadre) {
        this.curpPadre = curpPadre;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Ciudadano getPadre() {
        return padre;
    }

    public void setPadre(Ciudadano padre) {
        this.padre = padre;
    }

    public List<Ciudadano> getDependientes() {
        return dependientes;
    }

    public void setDependientes(List<Ciudadano> dependientes) {
        this.dependientes = dependientes;
    }
}
