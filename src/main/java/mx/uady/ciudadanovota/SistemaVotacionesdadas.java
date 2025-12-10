package mx.uady.ciudadanovota;

import mx.uady.ciudadanovota.model.*;
import jakarta.persistence.*;
import java.util.List;
import java.util.Scanner;
import java.util.Optional;

/**
 * Sistema de votación ciudadana - Yucatán
 * Permite votación por corredores y proyectos de diferentes tipos
 */
public class SistemaVotacionesdadas {

    private EntityManager em;
    private Scanner input;

    public SistemaVotacionesdadas(EntityManager entityManager, Scanner scanner) {
        this.em = entityManager;
        this.input = scanner;
    }

    public static void main(String[] args) {
        EntityManagerFactory factory = Persistence.createEntityManagerFactory("miUnidadPU");
        EntityManager manager = factory.createEntityManager();
        Scanner reader = new Scanner(System.in);

        SistemaVotacionesdadas sistema = new SistemaVotacionesdadas(manager, reader);

        try {
            sistema.inicializarDatos();
            sistema.ejecutarMenuPrincipal();
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            reader.close();
            manager.close();
            factory.close();
        }
    }

    private void inicializarDatos() {
        em.getTransaction().begin();

        // Crear distrito
        DistritoModel distritoBase = new DistritoModel("Centro");
        em.persist(distritoBase);

        // Crear corredor
        Corredores corredoresPrincipal = crearCorredor(
                "Juan Pérez",
                "https://maps.google.com/corredor1",
                distritoBase
        );
        em.persist(corredoresPrincipal);

        // Crear proyectos variados
        inicializarProyectos(distritoBase);

        // Registrar ciudadanos de prueba
        registrarCiudadanosPrueba(distritoBase);

        em.getTransaction().commit();
    }

    private Corredores crearCorredor(String nombre, String ubicacion, DistritoModel distrito) {
        Corredores c = new Corredores();
        c.setName(nombre);
        c.setUbi(ubicacion);
        c.setDistritoModel(distrito);
        return c;
    }

    private void inicializarProyectos(DistritoModel distrito) {
        System.out.println("========== INICIALIZANDO PROYECTOS ==========\n");

        // Parques
        Proyectos[] parques = {
                new Proyectos("Parque Ecológico del Norte",
                        "https://maps.google.com/parque1", TiposDeProyecto.PARQUE, distrito),
                new Proyectos("Parque Recreativo Las Flores",
                        "https://maps.google.com/parque2", TiposDeProyecto.PARQUE, distrito)
        };

        // Espacios públicos
        Proyectos[] espacios = {
                new Proyectos("Plaza Cívica Municipal",
                        "https://maps.google.com/plaza1", TiposDeProyecto.ESPACIO_PUBLICO, distrito),
                new Proyectos("Biblioteca Pública Digital",
                        "https://maps.google.com/biblioteca1", TiposDeProyecto.ESPACIO_PUBLICO, distrito)
        };

        for (Proyectos p : parques) {
            em.persist(p);
            System.out.println("✓ " + p.getInfoCompleta());
        }

        for (Proyectos e : espacios) {
            em.persist(e);
            System.out.println("✓ " + e.getInfoCompleta());
        }
    }

    private void registrarCiudadanosPrueba(DistritoModel distrito) {
        Ciudadano adulto = new Ciudadano(
                "Carlos", "García", distrito,
                "https://maps.google.com/ubi1",
                "CAGC850615HYNRRL09"
        );

        Ciudadano menor = new Ciudadano(
                "María", "López", distrito,
                "https://maps.google.com/ubi2",
                "LOPM150320MYNPRL04"
        );

        em.persist(adulto);
        em.persist(menor);
    }

    private void ejecutarMenuPrincipal() {
        System.out.println("\n========== SISTEMA DE VOTACIÓN - YUCATÁN ==========\n");

        while (true) {
            mostrarMenu();
            int opcion = leerOpcion();

            if (!procesarOpcion(opcion)) {
                break;
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n--- MENÚ PRINCIPAL ---");
        System.out.println("1. Emitir voto");
        System.out.println("2. Consultar proyectos");
        System.out.println("3. Ver resultados");
        System.out.println("4. Finalizar");
        System.out.print("Opción: ");
    }

    private int leerOpcion() {
        int opcion = input.nextInt();
        input.nextLine();
        return opcion;
    }

    private boolean procesarOpcion(int opcion) {
        switch (opcion) {
            case 1:
                procesarVotacion();
                return true;
            case 2:
                consultarProyectosDisponibles();
                return true;
            case 3:
                mostrarResultados();
                return true;
            case 4:
                System.out.println("Sesión finalizada. ¡Hasta pronto!");
                return false;
            default:
                System.out.println("⚠ Opción no válida");
                return true;
        }
    }

    private void procesarVotacion() {
        System.out.print("\nCURP del votante: ");
        String curpIngresada = input.nextLine().toUpperCase();

        Optional<Ciudadano> votante = buscarCiudadano(curpIngresada);

        if (!votante.isPresent()) {
            System.out.println("✗ No se encontró registro con esa CURP");
            return;
        }

        ejecutarProcesoVotacion(votante.get());
    }

    private Optional<Ciudadano> buscarCiudadano(String curp) {
        List<Ciudadano> resultados = em.createQuery(
                        "SELECT c FROM Ciudadano c WHERE c.curp = :curp", Ciudadano.class)
                .setParameter("curp", curp)
                .getResultList();

        return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
    }

    private void ejecutarProcesoVotacion(Ciudadano votante) {
        em.getTransaction().begin();

        try {
            mostrarInformacionVotante(votante);

            if (votante.haVotado()) {
                System.out.println("\n✗ Este ciudadano ya completó su votación");
                em.getTransaction().rollback();
                return;
            }

            if (votante.getVotoCorredor() == null) {
                realizarVotoCorredor(votante);
            }

            if (votante.getVotoProyecto() == null) {
                realizarVotoProyecto(votante);
            }

            em.getTransaction().commit();
            System.out.println("\n✓ Votación registrada exitosamente");

        } catch (Exception error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("✗ Error durante la votación: " + error.getMessage());
        }
    }

    private void mostrarInformacionVotante(Ciudadano votante) {
        System.out.println("\n✓ Votante identificado");
        System.out.println("  Nombre: " + votante.getInfoCompleta());
        System.out.println("  Clasificación: " + votante.getType());
        System.out.println("  Nacimiento: " + votante.getBirthDate());
    }

    private void realizarVotoCorredor(Ciudadano votante) {
        List<Corredores> opciones = obtenerCorredoresDisponibles(votante);

        if (opciones.isEmpty()) {
            System.out.println("⚠ No hay corredores disponibles");
            return;
        }

        System.out.println("\n--- SELECCIÓN DE CORREDOR ---");
        mostrarListaNumerada(opciones, Corredores::getName);

        int seleccion = solicitarSeleccion("corredor");

        if (seleccion > 0 && seleccion <= opciones.size()) {
            votante.votarCorredor(opciones.get(seleccion - 1));
            System.out.println("✓ Voto por corredor registrado");
        }
    }

    private List<Corredores> obtenerCorredoresDisponibles(Ciudadano votante) {
        return em.createQuery(
                        "SELECT c FROM Corredores c WHERE c.distritos.id = :did", Corredores.class)
                .setParameter("did", votante.getDistritoAsignado().getId())
                .getResultList();
    }

    private void realizarVotoProyecto(Ciudadano votante) {
        List<Proyectos> opciones = obtenerProyectosDisponibles(votante);

        if (opciones.isEmpty()) {
            System.out.println("⚠ No hay proyectos disponibles");
            return;
        }

        System.out.println("\n--- SELECCIÓN DE PROYECTO ---");
        System.out.println("Todos los ciudadanos pueden votar por cualquier tipo\n");

        for (int i = 0; i < opciones.size(); i++) {
            Proyectos p = opciones.get(i);
            System.out.printf("%d. %s [%s]%n",
                    i + 1, p.getName(), p.getTipo().getDescripcion());
        }

        int seleccion = solicitarSeleccion("proyecto");

        if (seleccion > 0 && seleccion <= opciones.size()) {
            Proyectos elegido = opciones.get(seleccion - 1);
            votante.votarProyecto(elegido);
            System.out.println("✓ Voto registrado: " + elegido.getInfoCompleta());
        }
    }

    private List<Proyectos> obtenerProyectosDisponibles(Ciudadano votante) {
        return em.createQuery(
                        "SELECT p FROM Proyectos p WHERE p.distritos.id = :did", Proyectos.class)
                .setParameter("did", votante.getDistritoAsignado().getId())
                .getResultList();
    }

    private <T> void mostrarListaNumerada(List<T> items, java.util.function.Function<T, String> extractor) {
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + extractor.apply(items.get(i)));
        }
    }

    private int solicitarSeleccion(String tipo) {
        System.out.print("\nSeleccione " + tipo + " (número): ");
        int sel = input.nextInt();
        input.nextLine();
        return sel;
    }

    private void consultarProyectosDisponibles() {
        System.out.println("\n========== CATÁLOGO DE PROYECTOS ==========\n");

        List<Proyectos> todos = em.createQuery(
                        "SELECT p FROM Proyectos p ORDER BY p.tipo, p.name", Proyectos.class)
                .getResultList();

        imprimirProyectosPorCategoria(todos, "PARQUE", Proyectos::esParque);
        imprimirProyectosPorCategoria(todos, "ESPACIO PÚBLICO", Proyectos::esEspacioPublico);

        System.out.println("\n→ Todos los ciudadanos pueden votar por cualquier categoría");
    }

    private void imprimirProyectosPorCategoria(
            List<Proyectos> proyectos,
            String categoria,
            java.util.function.Predicate<Proyectos> filtro) {
        System.out.println("CATEGORÍA: " + categoria);
        System.out.println("─────────────────────────────────");
        proyectos.stream()
                .filter(filtro)
                .forEach(p -> System.out.println("  • " + p.getName()));
        System.out.println();
    }

    private void mostrarResultados() {
        System.out.println("\n========== RESULTADOS ELECTORALES ==========\n");

        EstadisticasVotacion stats = calcularEstadisticas();
        stats.imprimir();
    }

    private EstadisticasVotacion calcularEstadisticas() {
        Long total = em.createQuery("SELECT COUNT(c) FROM Ciudadano c", Long.class)
                .getSingleResult();

        Long completaron = em.createQuery(
                        "SELECT COUNT(c) FROM Ciudadano c WHERE c.votoCorredor IS NOT NULL " +
                                "AND c.votoProyecto IS NOT NULL", Long.class)
                .getSingleResult();

        Long votosParque = contarVotosPorTipo(TiposDeProyecto.PARQUE);
        Long votosEspacio = contarVotosPorTipo(TiposDeProyecto.ESPACIO_PUBLICO);

        return new EstadisticasVotacion(total, completaron, votosParque, votosEspacio);
    }

    private Long contarVotosPorTipo(TiposDeProyecto tipo) {
        return em.createQuery(
                        "SELECT COUNT(c) FROM Ciudadano c WHERE c.votoProyecto.tipo = :tipo", Long.class)
                .setParameter("tipo", tipo)
                .getSingleResult();
    }

    // Clase interna para estadísticas
    private static class EstadisticasVotacion {
        final Long totalCiudadanos;
        final Long votaronCompleto;
        final Long votosParques;
        final Long votosEspacios;

        EstadisticasVotacion(Long total, Long completo, Long parques, Long espacios) {
            this.totalCiudadanos = total;
            this.votaronCompleto = completo;
            this.votosParques = parques;
            this.votosEspacios = espacios;
        }

        void imprimir() {
            System.out.println("Ciudadanos registrados: " + totalCiudadanos);
            System.out.println("Votación completa: " + votaronCompleto);
            System.out.println("Pendientes de votar: " + (totalCiudadanos - votaronCompleto));
            System.out.printf("Participación: %.2f%%%n", calcularParticipacion());
            System.out.println("\n--- Distribución por categoría ---");
            System.out.println("Parques: " + votosParques);
            System.out.println("Espacios Públicos: " + votosEspacios);
        }

        double calcularParticipacion() {
            return totalCiudadanos > 0
                    ? (votaronCompleto * 100.0 / totalCiudadanos)
                    : 0.0;
        }
    }
}