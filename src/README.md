
## un 50 sin ver???,no hice el video pq fallo algo en mi base de datos,pipipipi,y ya me quede sin tiempo para mandar minimo algo

# 🗳️ Sistema de Votaciones Ciudadanas

Este proyecto implementa un **Sistema de Votaciones Ciudadanas**, donde se administran distritos, corredores, proyectos comunitarios y ciudadanos (independientes y dependientes).  
Utiliza:

- **Java 21**
- **JPA (Hibernate)**
- **MySQL**
- **Patrón Observer**
- **IntelliJ IDEA**

El objetivo es simular un sistema real de participación ciudadana, incluyendo el registro de votantes, relaciones familiares, proyectos públicos.

---

## 📘 Características Principales

✔ Conexión automática a MySQL mediante JPA  
✔ Creación de tablas mediante Hibernate  
✔ Inserción de datos manuales o automáticos  
✔ Consulta y clasificación de ciudadanos  
✔ Notificaciones a ciudadanos que no han votado (Observer Pattern)  
✔ Cálculo de estadísticas de participación  
✔ Categorización de proyectos por tipo (enum)

---

## 🗂️ Modelos del Sistema

### 🟦 DistritoModel
Representa un distrito de la ciudad.

### 🟧 Corredores
Zona asignada dentro de un distrito.  
Relación ManyToOne con DistritoModel.

### 🟩 Proyectos
Proyecto público dentro de un distrito.  
Tipo definido por un enum:
- `PARQUE`
- `ESPACIO_PUBLICO`

### 🟨 Ciudadano
Puede ser:
- Independiente
- Dependiente

Incluye:
- Información personal
- Distrito donde vive
- Registro de voto
- Relaciones familiares

### 📨 Mensaje
Modelo para enviar notificaciones personalizadas.

---

## 🔄 Flujo General del Sistema

1. Hibernate inicia conexión con MySQL.
2. Si las tablas no existen, se crean automáticamente.
3. El sistema consulta:
    - Distritos
    - Corredores
    - Proyectos
    - Ciudadanos
4. Se registra la relación entre ciudadanos y distritos.
5. Se separan ciudadanos independientes y dependientes.
6. Se envían mensajes a los ciudadanos que no han votado.
7. Se generan estadísticas finales.

---

## 🧪 Salida Esperada en Consola

Ejemplo de ejecución del programa:


---

## 🗂️ Modelos del Sistema

### 🟦 DistritoModel
Representa un distrito de la ciudad.

### 🟧 Corredores
Zona asignada dentro de un distrito.  
Relación ManyToOne con DistritoModel.

### 🟩 Proyectos
Proyecto público dentro de un distrito.  
Tipo definido por un enum:
- `PARQUE`
- `ESPACIO_PUBLICO`

### 🟨 Ciudadano
Puede ser:
- Independiente
- Dependiente

Incluye:
- Información personal
- Distrito donde vive
- Registro de voto
- Relaciones familiares

### 📨 Mensaje
Modelo para enviar notificaciones personalizadas.

---

## 🔄 Flujo General del Sistema

1. Hibernate inicia conexión con MySQL.
2. Si las tablas no existen, se crean automáticamente.
3. El sistema consulta:
    - Distritos
    - Corredores
    - Proyectos
    - Ciudadanos
4. Se registra la relación entre ciudadanos y distritos.
5. Se separan ciudadanos independientes y dependientes.
6. Se envían mensajes a los ciudadanos que no han votado.
7. Se generan estadísticas finales.

---

## 🧪 Salida Esperada en Consola

Ejemplo de ejecución del programa:
## ========== REGISTRO DE CIUDADANOS ==========
Total ciudadanos registrados: 10

Ciudadanos Independientes (6):

Juan Pérez — Distrito: Norte — CURP: JUAP900101HDFRRN03
Dependientes a cargo: 1

Ana Gómez — Distrito: Centro — CURP: ANAG920505MDFRRL07

Roberto Chan — Distrito: Norte

Elena Torres — Distrito: Centro

Marta Uc — Distrito: Norte

Javier Méndez — Distrito: Centro

Ciudadanos Dependientes (4):

Luis Torres — 12 años — CURP: LUTR131010HDFRRS05
Padre/Tutor: Juan Pérez

Sofía Chan — 10 años
Padre/Tutor: Roberto Chan

Diego Uc — 8 años
Padre/Tutor: Marta Uc

Carlos Méndez — 14 años
Padre/Tutor: Javier Méndez

## ========== ENVIO DE MENSAJES A NO VOTANTES ==========
Enviando mensaje a: Juan Pérez
Enviando mensaje a: Ana Gómez
Enviando mensaje a: Roberto Chan
Enviando mensaje a: Marta Uc
Enviando mensaje a: Elena Torres
Enviando mensaje a: Javier Méndez
(Se omitieron votantes ya registrados)

## ========== ESTADISTICAS FINALES ==========
Total ciudadanos independientes: 6
Total votantes: 4
Participación: 66.6%

Proyectos por tipo:

Parques: 1

Espacios Públicos: 1

Sistema finalizado correctamente.

---
## ========== promt ==========

Quiero que generes un proyecto completo en Java usando JPA + Hibernate y MySQL.
El proyecto simula un sistema de votación con ciudadanos, distritos, corredores y proyectos.
Debes entregarme TODO el código totalmente funcional, listo para copiar y pegar.

REQUISITOS GENERALES:
- Usa Java 21.
- Usa JPA (Jakarta) + Hibernate 6.
- Usa MySQL como base de datos.
- Genera un archivo persistence.xml configurado correctamente.
- Usa la URL JDBC: jdbc:mysql://localhost:3306/votaciones
- Usuario: root
- Contraseña: Root1234
- Motor de MySQL: InnoDB.
- Genera las tablas automáticamente usando hibernate.hbm2ddl.auto = update o create.
- Activa hibernate.show_sql y hibernate.format_sql.
- Estructura de paquetes: mx.uady.ciudadanovota

ENTIDADES QUE DEBES CREAR (COMPLETAS):
1. **DistritoModel**
    - id, name
    - Relación 1:N con corredores
    - Relación 1:N con ciudadanos
    - Relación 1:N con proyectos

2. **Corredores**
    - id, name, ubicacion
    - ManyToOne DistritoModel
    - Constructores completos y vacíos

3. **TiposDeProyecto (ENUM)**
    - PARQUE
    - ESPACIO_PUBLICO

4. **Proyectos**
    - id, name, ubicacion, tipo (enum), distrito
    - ManyToOne DistritoModel

5. **Ciudadano**
    - id, nombre, apellido, curp (único)
    - birthDate
    - type ("INDEPENDIENTE" o "DEPENDIENTE")
    - ubicacion
    - relaciones:
        * ManyToOne Distrito
        * ManyToOne Corredor votoCorredores (opcional)
        * ManyToOne Proyecto votoProyecto (opcional)
        * Padre (self reference, ManyToOne)
        * Dependientes (OneToMany)
    - Método getInfoCompleta()

CLASES EXTRA:
6. **Mensaje**
    - asunto, cuerpo, qrUrl

7. **CentroMensajeria**
    - Método registrarCiudadanosDeDistrito
    - Método enviarRecordatorios
    - Debe imprimir mensajes en consola

CLASE MAIN:
- Crear EntityManager
- Verificar si las tablas están vacías
- Si están vacías → insertar datos iniciales:
    * Distritos: Norte, Centro
    * Corredores asociados por distrito
    * Proyectos de ambas categorías
    * Ciudadanos independientes y dependientes
- Después genera las consultas:
    1. Mostrar todos los distritos
    2. Mostrar corredores
    3. Mostrar proyectos
    4. Mostrar ciudadanos independientes con dependientes
    5. Mostrar dependientes con su padre
    6. Estadísticas de votación
        - total ciudadanos
        - total votantes
        - porcentaje
    7. Conteo de proyectos por tipo

- La salida en consola debe ser clara, bien presentada y organizada con encabezados.

FORMATO DE ENTREGA:
- Dame todos los archivos completos listos para copiar/pegar:
    * persistence.xml
    * Todas las entidades
    * Enum
    * Servicios
    * Main.java completo
- Debe compilar sin errores.
- No omitas ningún constructor.
- No omitas ningún import.
- No omitas ninguna relación JPA.
- No dependas de Spring Boot; todo es JPA puro.

IMPORTANTE:
- Todo debe estar corregido, cohesivo y sincronizado.
- Evita errores habituales como:
    * Falta de constructor vacío
    * Falta de @Enumerated(EnumType.STRING)
    * Relaciones sin mappedBy correcto
    * Tablas no creadas
- Agrega logs en consola explicando lo que pasa.
