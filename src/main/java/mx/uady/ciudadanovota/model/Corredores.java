package mx.uady.ciudadanovota.model;

import jakarta.persistence.*;

@Entity
@Table(name = "corredor")
public class Corredores {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String ubicacion;

    @ManyToOne
    @JoinColumn(name = "distrito_id")
    private DistritoModel distrito;

    // ================================
    //  🚀 CONSTRUCTOR VACÍO (OBLIGATORIO PARA JPA)
    // ================================
    public Corredores() {
    }

    // ================================
    //  🚀 CONSTRUCTOR QUE NECESITA TU MAIN
    // ================================
    public Corredores(String name, String ubicacion, DistritoModel distrito) {
        this.name = name;
        this.ubicacion = ubicacion;
        this.distrito = distrito;
    }

    // ================================
    //  🚀 GETTERS Y SETTERS
    // ================================
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public DistritoModel getDistrito() {
        return distrito;
    }

    public void setDistrito(DistritoModel distrito) {
        this.distrito = distrito;
    }
}
