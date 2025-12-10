package mx.uady.ciudadanovota;

import mx.uady.ciudadanovota.model.*;
import jakarta.persistence.*;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("miUnidadPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // ============================
            // 1. INSERTAR DATOS SI NO EXISTEN
            // ============================

            long countDistritos = em.createQuery("SELECT COUNT(d) FROM DistritoModel d", Long.class)
                    .getSingleResult();

            if (countDistritos == 0) {
                System.out.println("Insertando datos iniciales en MySQL...");

                DistritoModel d1 = new DistritoModel("Norte");
                DistritoModel d2 = new DistritoModel("Centro");

                em.persist(d1);
                em.persist(d2);

                Corredores c1 = new Corredores("Corredor 1", "Ubicacion A", d1);
                Corredores c2 = new Corredores("Corredor 2", "Ubicacion B", d2);

                em.persist(c1);
                em.persist(c2);

                Proyectos p1 = new Proyectos("Parque Infantil", "Zona A", TiposDeProyecto.PARQUE, d1);
                Proyectos p2 = new Proyectos("Cancha Deportiva", "Zona B", TiposDeProyecto.ESPACIO_PUBLICO, d2);

                em.persist(p1);
                em.persist(p2);

                Ciudadano padre = new Ciudadano("Juan", "Perez", "CURP001", "Centro", "INDEPENDIENTE");
                Ciudadano hijo = new Ciudadano("Ana", "Perez", "CURP002", "Centro", "DEPENDIENTE");
                hijo.setPadre(padre);

                em.persist(padre);
                em.persist(hijo);

                System.out.println("Datos insertados correctamente.\n");
            }

            em.getTransaction().commit();


            // ============================
            // 2. CONSULTAR Y MOSTRAR DATOS
            // ============================

            List<DistritoModel> distritos = em.createQuery("SELECT d FROM DistritoModel d", DistritoModel.class)
                    .getResultList();

            List<Corredores> corredores = em.createQuery("SELECT c FROM Corredores c", Corredores.class)
                    .getResultList();

            List<Proyectos> proyectos = em.createQuery("SELECT p FROM Proyectos p", Proyectos.class)
                    .getResultList();

            List<Ciudadano> ciudadanos = em.createQuery("SELECT c FROM Ciudadano c", Ciudadano.class)
                    .getResultList();


            System.out.println("========== DISTRITOS ==========");
            distritos.forEach(d -> System.out.println("- " + d.getName()));

            System.out.println("\n========== CORREDORES ==========");
            corredores.forEach(c -> System.out.println("- " + c.getName() + " (" + c.getUbicacion() + ")"));

            System.out.println("\n========== PROYECTOS ==========");
            proyectos.forEach(p -> System.out.println("- " + p.getName() + " - " + p.getTipo()));

            System.out.println("\n========== CIUDADANOS ==========");
            ciudadanos.forEach(c -> System.out.println("- " + c.getNombre() + " " + c.getApellido() + " (" + c.getType() + ")"));


            System.out.println("\nDatos cargados correctamente desde MySQL.\n");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}
