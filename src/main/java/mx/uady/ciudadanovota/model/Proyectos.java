package mx.uady.ciudadanovota.model;

import jakarta.persistence.*;

@Entity
@Table(name = "proyectos")
public class Proyectos {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long ID;
    
    @Column(name = "name", length = 255)
    private String name; 
    
    @Column(name = "ubicacion", length = 500)
    private String Ubicacion; //sabemos que la ubicacion debe ser una url de google maps
    
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 50, nullable = false)
    private TiposDeProyecto tipo;  // PARQUE o ESPACIO_PUBLICO

    @ManyToOne
    @JoinColumn(name = "distrito_id")
    private DistritoModel distritos; // distrito al que pertenece el proyecto
    
    public Proyectos() {
        // Constructor vacío requerido por JPA
    }
    
    public Proyectos(String name, String ubicacion, TiposDeProyecto tipo, DistritoModel distrito) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proyecto no puede estar vacío");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de proyecto es obligatorio");
        }
        if (distrito == null) {
            throw new IllegalArgumentException("El distrito es obligatorio");
        }
        
        this.name = name;
        this.Ubicacion = ubicacion;
        this.tipo = tipo;
        this.distritos = distrito;
    }

    public TiposDeProyecto getTipo() {
        return tipo;
    }
    
    public void setTipo(TiposDeProyecto tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de proyecto no puede ser null");
        }
        this.tipo = tipo;
    }
    
    public long getID() {
        return ID;
    }
    
    public void setID(long iD) {
        ID = iD;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del proyecto no puede estar vacío");
        }
        this.name = name;
    }
    
    public String getUbicacion() {
        return Ubicacion;
    }
    
    public void setUbicacion(String ubicacion) {
        Ubicacion = ubicacion;
    }
    
    public DistritoModel getDistritos() {
        return distritos;
    }
    
    public void setDistritos(DistritoModel distritos) {
        if (distritos == null) {
            throw new IllegalArgumentException("El distrito no puede ser null");
        }
        this.distritos = distritos;
    }
    
    /**
     * Obtiene información completa del proyecto para mostrar
     */
    public String getInfoCompleta() {
        return name + " (Tipo: " + tipo.getDescripcion() + ", Distrito: " + distritos.getName() + ")";
    }
    
    /**
     * Verifica si este proyecto es de tipo PARQUE
     */
    public boolean esParque() {
        return TiposDeProyecto.PARQUE.equals(this.tipo);
    }
    
    /**
     * Verifica si este proyecto es de tipo ESPACIO_PUBLICO
     */
    public boolean esEspacioPublico() {
        return TiposDeProyecto.ESPACIO_PUBLICO.equals(this.tipo);
    }

}
