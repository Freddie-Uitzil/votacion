package mx.uady.ciudadanovota.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "distrito")
public class DistritoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    
    @Column(name = "name", length = 255)
    private String name;
    
    @OneToMany(mappedBy = "distritos", cascade = CascadeType.ALL)
    private List<Proyectos> proyectos; //tenemos que el destrito tiene varios proeyctos, pero como ya lo puse hay dos tipos de proyectos
    
    @OneToMany(mappedBy = "distritos", cascade = CascadeType.ALL)
    private List<Corredores> corredores; //tenemos que tambien hay varios corredarores

    public DistritoModel(String name){
        this.name = Objects.requireNonNull(name);
        this.proyectos = new ArrayList<>();
        this.corredores = new ArrayList<>();
    }

    public DistritoModel() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Proyectos> getProyectos() {
        return proyectos;
    }

    public List<Corredores> getCorredores() {
        return corredores;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

}
