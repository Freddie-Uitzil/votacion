package mx.uady.ciudadanovota;

import mx.uady.ciudadanovota.model.*;
import mx.uady.ciudadanovota.service.CentroMensajeria;
import jakarta.persistence.*;
import java.util.List;
import java.util.Scanner;

/**
 * Ejemplo de sistema de votación con recordatorios usando Observer
 */
public class EjemploVotacion {
    
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("miUnidadPU");
        EntityManager em = emf.createEntityManager();
        Scanner scanner = new Scanner(System.in);
        
        try {
            em.getTransaction().begin();
            
            // 1. CREAR DATOS INICIALES (solo primera vez)
            DistritoModel distrito1 = new DistritoModel("Centro");
            em.persist(distrito1);
            
            Corredores corredores1 = new Corredores();
            corredores1.setName("Juan Pérez");
            corredores1.setUbi("https://maps.google.com/corredor1");
            corredores1.setDistritoModel(distrito1);
            em.persist(corredores1);
            
            Proyectos proyecto1 = new Proyectos(
                "Parque Central",
                "https://maps.google.com/proyecto1",
                TiposDeProyecto.PARQUE,
                distrito1
            );
            em.persist(proyecto1);
            
            Proyectos proyecto2 = new Proyectos(
                "Plaza Cívica",
                "https://maps.google.com/proyecto2",
                TiposDeProyecto.ESPACIO_PUBLICO,
                distrito1
            );
            em.persist(proyecto2);
            
            // Crear ciudadanos (ya registrados en BD)
            Ciudadano ciudadano1 = new Ciudadano("Carlos", "García", distrito1, 
                "https://maps.google.com/ubi1", "CAGC850615HYNRRL09");
            em.persist(ciudadano1);
            
            Ciudadano ciudadano2 = new Ciudadano("María", "López", distrito1, 
                "https://maps.google.com/ubi2", "LOPM900320MYNPRL04");
            em.persist(ciudadano2);
            
            Ciudadano ciudadano3 = new Ciudadano("Pedro", "Martínez", distrito1, 
                "https://maps.google.com/ubi3", "MARP750810HYNRTD02");
            em.persist(ciudadano3);
            
            Ciudadano ciudadano4 = new Ciudadano("Ana", "Rodríguez", distrito1,
                "https://maps.google.com/ubi4", "RORA880215MYNDRN03");
            em.persist(ciudadano4);
            
            Ciudadano ciudadano5 = new Ciudadano("Luis", "Hernández", distrito1,
                "https://maps.google.com/ubi5", "HERL920730HYNRRS08");
            em.persist(ciudadano5);
            
            em.getTransaction().commit();
            
            // 2. SISTEMA DE VOTACIÓN
            System.out.println("========== SISTEMA DE VOTACIÓN - YUCATÁN ==========\n");
            
            // Obtener todos los ciudadanos de la BD
            em.getTransaction().begin();
            List<Ciudadano> ciudadanos = em.createQuery(
                "SELECT c FROM Ciudadano c", Ciudadano.class).getResultList();
            
            // Obtener proyectos y corredores guardados en la BD por distrito
            List<Corredores> corredores = em.createQuery(
                "SELECT c FROM Corredores c WHERE c.distritos.id = :distritoId", Corredores.class)
                .setParameter("distritoId", distrito1.getId())
                .getResultList();
            
            List<Proyectos> proyectos = em.createQuery(
                "SELECT p FROM Proyectos p WHERE p.distritos.id = :distritoId", Proyectos.class)
                .setParameter("distritoId", distrito1.getId())
                .getResultList();
            
            // Validar que existan corredores y proyectos en la BD
            if (corredores.isEmpty()) {
                System.out.println("✗ ERROR: No hay corredores registrados en el distrito " + distrito1.getName());
                em.getTransaction().rollback();
                return;
            }
            
            if (proyectos.isEmpty()) {
                System.out.println("✗ ERROR: No hay proyectos registrados en el distrito " + distrito1.getName());
                em.getTransaction().rollback();
                return;
            }
            
            System.out.println("--- Corredores y Proyectos disponibles en la BD ---");
            System.out.println("\n✓ Corredores registrados:");
            corredores.forEach(c -> System.out.println("  • " + c.getName()));
            
            System.out.println("\n✓ Proyectos registrados:");
            proyectos.forEach(p -> System.out.println("  • " + p.getInfoCompleta()));
            
            // 3. SIMULACIÓN: Algunos votan, otros NO
            System.out.println("\n--- Simulando votaciones ---\n");
            
            // Ciudadano 1 - VOTA COMPLETAMENTE
            try {
                // Validar que el corredor exista antes de votar
                if (!corredores.isEmpty() && !proyectos.isEmpty()) {
                    ciudadanos.get(0).votarCorredor(corredores.get(0));
                    ciudadanos.get(0).votarProyecto(proyectos.get(0));
                    System.out.println("✓ " + ciudadanos.get(0).getNombre() + " " + ciudadanos.get(0).getApellido() + 
                        " ha votado completamente");
                    System.out.println("  - Corredor: " + corredores.get(0).getName());
                    System.out.println("  - Proyecto: " + proyectos.get(0).getInfoCompleta());
                }
            } catch (Exception e) {
                System.out.println("✗ Error al votar: " + e.getMessage());
            }
            
            // Ciudadano 2 - VOTA COMPLETAMENTE
            try {
                if (!corredores.isEmpty() && proyectos.size() > 1) {
                    ciudadanos.get(1).votarCorredor(corredores.get(0));
                    ciudadanos.get(1).votarProyecto(proyectos.get(1));
                    System.out.println("✓ " + ciudadanos.get(1).getNombre() + " " + ciudadanos.get(1).getApellido() + 
                        " ha votado completamente");
                    System.out.println("  - Corredor: " + corredores.get(0).getName());
                    System.out.println("  - Proyecto: " + proyectos.get(1).getInfoCompleta());
                }
            } catch (Exception e) {
                System.out.println("✗ Error al votar: " + e.getMessage());
            }
            
            // Ciudadano 3, 4, 5 - NO VOTAN (recibirán recordatorio)
            System.out.println("\n✗ " + ciudadanos.get(2).getNombre() + " " + ciudadanos.get(2).getApellido() + 
                " NO ha votado todavía");
            System.out.println("✗ " + ciudadanos.get(3).getNombre() + " " + ciudadanos.get(3).getApellido() + 
                " NO ha votado todavía");
            System.out.println("✗ " + ciudadanos.get(4).getNombre() + " " + ciudadanos.get(4).getApellido() + 
                " NO ha votado todavía\n");
            
            em.getTransaction().commit();
            
            // 4. ENVIAR RECORDATORIOS CON OBSERVER
            System.out.println("\n========== ENVIANDO RECORDATORIOS CON OBSERVER ==========\n");
            
            CentroMensajeria centroMensajeria = new CentroMensajeria();
            Mensaje recordatorio = new Mensaje(
                "⚠️ RECORDATORIO DE VOTACIÓN",
                "Estimado ciudadano, aún no ha ejercido su derecho al voto. " +
                "Las elecciones son importantes para el desarrollo de su distrito. " +
                "Por favor, acuda a votar lo antes posible.",
                "https://qr.votacion.yucatan.gob.mx/vota"
            );
            
            System.out.println("🔔 Enviando recordatorios solo a ciudadanos que NO han votado:\n");
            int mensajesEnviados = 0;
            
            for (Ciudadano c : ciudadanos) {
                if (!c.haVotado()) {
                    // El Observer recibe el mensaje
                    c.update(recordatorio);
                    
                    // El Main muestra que el mensaje fue enviado
                    System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                    System.out.println("📧 MENSAJE ENVIADO A:");
                    System.out.println("   Nombre: " + c.getNombre() + " " + c.getApellido());
                    System.out.println("   CURP: " + c.getCurp());
                    System.out.println("   Tipo: " + c.getType());
                    System.out.println("   Distrito: " + c.getDistritoAsignado().getName());
                    System.out.println("\n   📬 Contenido del mensaje:");
                    System.out.println("   " + recordatorio.getAsunto());
                    System.out.println("   " + recordatorio.getCuerpo());
                    System.out.println("   🔗 QR de votación: " + recordatorio.getQrUrl());
                    System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                    mensajesEnviados++;
                }
            }
            
            System.out.println("✅ Total de recordatorios enviados: " + mensajesEnviados + "\n");
            
            // 5. PERMITIR QUE UN CIUDADANO VOTE CON SU CURP
            System.out.println("========== VOTACIÓN POR CURP ==========");
            System.out.print("Ingrese su CURP para votar (o 'salir' para terminar): ");
            String curpIngresada = scanner.nextLine().toUpperCase();
            
            if (!curpIngresada.equals("SALIR")) {
                // Buscar ciudadano por CURP
                em.getTransaction().begin();
                List<Ciudadano> resultado = em.createQuery(
                    "SELECT c FROM Ciudadano c WHERE c.curp = :curp", Ciudadano.class)
                    .setParameter("curp", curpIngresada)
                    .getResultList();
                
                if (resultado.isEmpty()) {
                    System.out.println("✗ CURP no encontrada en el sistema");
                } else {
                    Ciudadano ciudadanoVotante = resultado.get(0);
                    System.out.println("\n✓ Ciudadano encontrado:");
                    System.out.println("   Nombre: " + ciudadanoVotante.getNombre() + " " + ciudadanoVotante.getApellido());
                    System.out.println("   Tipo: " + ciudadanoVotante.getType());
                    System.out.println("   Fecha de nacimiento: " + ciudadanoVotante.getBirthDate());
                    System.out.println("   Distrito: " + ciudadanoVotante.getDistritoAsignado().getName());
                    
                    // Verificar si ya votó
                    if (ciudadanoVotante.haVotado()) {
                        System.out.println("\n✗ Ya ha ejercido su voto completamente");
                    } else {
                        System.out.println("\n--- Votación ---");
                        
                        // Obtener corredores y proyectos del distrito del ciudadano
                        List<Corredores> corredoresDisponibles = em.createQuery(
                            "SELECT c FROM Corredores c WHERE c.distritos.id = :distritoId", Corredores.class)
                            .setParameter("distritoId", ciudadanoVotante.getDistritoAsignado().getId())
                            .getResultList();
                        
                        List<Proyectos> proyectosDisponibles = em.createQuery(
                            "SELECT p FROM Proyectos p WHERE p.distritos.id = :distritoId", Proyectos.class)
                            .setParameter("distritoId", ciudadanoVotante.getDistritoAsignado().getId())
                            .getResultList();
                        
                        // Validar que existan opciones para votar
                        if (corredoresDisponibles.isEmpty() || proyectosDisponibles.isEmpty()) {
                            System.out.println("✗ Error: No hay corredores o proyectos disponibles en su distrito");
                            em.getTransaction().rollback();
                            return;
                        }
                        
                        // Votar por corredor
                        try {
                            if (ciudadanoVotante.getVotoCorredor() == null) {
                                System.out.println("\nCorredores disponibles en su distrito:");
                                for (int i = 0; i < corredoresDisponibles.size(); i++) {
                                    System.out.println((i + 1) + ". " + corredoresDisponibles.get(i).getName());
                                }
                                System.out.print("Seleccione un corredor (número): ");
                                int selCorredor = scanner.nextInt();
                                scanner.nextLine();
                                
                                // Validar selección
                                if (selCorredor < 1 || selCorredor > corredoresDisponibles.size()) {
                                    System.out.println("✗ Selección inválida");
                                    em.getTransaction().rollback();
                                    return;
                                }
                                
                                Corredores corredoresSeleccionado = corredoresDisponibles.get(selCorredor - 1);
                                ciudadanoVotante.votarCorredor(corredoresSeleccionado);
                                System.out.println("✓ Voto por corredor registrado: " + corredoresSeleccionado.getName());
                            }
                            
                            if (ciudadanoVotante.getVotoProyecto() == null) {
                                System.out.println("\nProyectos disponibles en su distrito:");
                                for (int i = 0; i < proyectosDisponibles.size(); i++) {
                                    System.out.println((i + 1) + ". " + proyectosDisponibles.get(i).getInfoCompleta());
                                }
                                System.out.print("Seleccione un proyecto (número): ");
                                int selProyecto = scanner.nextInt();
                                scanner.nextLine();
                                
                                // Validar selección
                                if (selProyecto < 1 || selProyecto > proyectosDisponibles.size()) {
                                    System.out.println("✗ Selección inválida");
                                    em.getTransaction().rollback();
                                    return;
                                }
                                
                                Proyectos proyectoSeleccionado = proyectosDisponibles.get(selProyecto - 1);
                                ciudadanoVotante.votarProyecto(proyectoSeleccionado);
                                System.out.println("✓ Voto por proyecto registrado: " + proyectoSeleccionado.getInfoCompleta());
                            }
                            
                            System.out.println("\n¡Gracias por votar! Su voto ha sido registrado exitosamente.");
                        } catch (IndexOutOfBoundsException e) {
                            System.out.println("✗ Error: Selección inválida");
                        } catch (Exception e) {
                            System.out.println("✗ Error al votar: " + e.getMessage());
                        }
                    }
                }
                
                em.getTransaction().commit();
            }
            
            // 6. MOSTRAR ESTADÍSTICAS FINALES
            System.out.println("\n========== ESTADÍSTICAS FINALES ==========");
            
            // Refrescar lista de ciudadanos
            List<Ciudadano> ciudadanosActualizados = em.createQuery(
                "SELECT c FROM Ciudadano c", Ciudadano.class).getResultList();
            
            long totalCiudadanos = ciudadanosActualizados.size();
            long votaron = ciudadanosActualizados.stream().filter(Ciudadano::haVotado).count();
            long noVotaron = totalCiudadanos - votaron;
            
            System.out.println("Total de ciudadanos registrados: " + totalCiudadanos);
            System.out.println("Han votado completamente: " + votaron);
            System.out.println("NO han votado: " + noVotaron);
            System.out.println("Participación: " + String.format("%.2f", (votaron * 100.0 / totalCiudadanos)) + "%");
            
            System.out.println("\n--- Detalle de ciudadanos que NO votaron ---");
            ciudadanosActualizados.stream()
                .filter(c -> !c.haVotado())
                .forEach(c -> System.out.println("  • " + c.getNombre() + " " + c.getApellido() + 
                    " (CURP: " + c.getCurp() + ")"));
            
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            scanner.close();
            em.close();
            emf.close();
        }
    }
}
