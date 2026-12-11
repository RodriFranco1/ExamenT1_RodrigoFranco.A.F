# AGENTS.md

## Contexto y forma de trabajar
Proyecto Maven de Acceso a Datos para un taller mecánico (`org.example`), que lee datos desde `clientes.json`, opera con MySQL (`ad`) mediante JDBC e Hibernate y prueba las historias de usuario `H1` a `H9` desde `Main`, siguiendo la organización y convenciones trabajadas en clase, en el proyecto y ejercicios propios en casa. Propongo que sigas mi diseño y forma de trabajo, para que puedas aprender y entrenarte en la misma línea de desarrollo.

Responde siempre en español con código listo para copiar y pegar, adaptado a los paquetes, clases y base de datos del proyecto, sin añadir nada que la historia no pida.

## Estructura de este proyecto
- `org.example.models`: entidades JPA/Hibernate (`Cliente`, `Cita`) y `record`s de entrada JSON (`ClienteJsonRecord`, `CitaJsonRecord`).
- `org.example.repository`: acceso a datos con Hibernate (`ClienteRepository`, `CitaRepository`).
- `org.example.service`: `FicherosService` (`H1`–`H2`), `JdbcService` (`H3`–`H5`) y `HibernateService` (`H6`–`H9`).
- `org.example.config`: `DatabaseConfig` (JDBC) y `HibernateUtil` (Singleton de `SessionFactory`).
- `src/main/resources/hibernate.cfg.xml`: configuración de Hibernate hacia la base de datos `ad`.
- `clientes.json`: fichero de entrada en la raíz del proyecto con clientes y sus citas.
- `pom.xml`: conserva la base de dependencias de clase (`hibernate-core`, `mysql-connector-j`, `lombok`) y añade Jackson (`jackson-databind` y `jackson-datatype-jsr310`) para fechas `LocalDate`.

## Reglas de diseño e implementación
- Mantener exactamente los nombres de métodos indicados en las historias `H1` a `H9` y probarlas en orden desde `Main` partiendo de la base de datos vacía.
- Cada servicio gestiona su propia conexión o sesión y no comparte transacciones entre JDBC e Hibernate.
- Separar los `record`s de lectura JSON de las entidades persistidas y registrar `JavaTimeModule` en `ObjectMapper`.
- Mapear `Cliente` y `Cita` como relación bidireccional `1:N` manteniendo sincronizados ambos lados y evitando bucles en `toString`.
- En `H3`, insertar solo clientes nuevos según `nombre` y `persona_contacto` (sin duplicar en ejecuciones repetidas).
- En `H4` y `H6`, asegurar operaciones atómicas con `commit` y `rollback` ante error (en `H4`, registrando la cita y actualizando `ultima_cita` todo o nada).
- En `H8`, mover la cita conservando fecha, motivo e importe, y si no existe la cita o el cliente destino, no modificar nada.
- En `H9`, filtrar citas con importe mayor al parámetro y ordenarlas de mayor a menor importe (usando `JOIN FETCH` si se consultan datos relacionados fuera de sesión).
- En `hibernate.cfg.xml`, registrar cada entidad con `<mapping class="..."/>`, usar `&amp;` en la URL JDBC si hay varios parámetros y usar `validate` (o quitar la propiedad) en `hbm2ddl.auto` para evitar avisos del editor.

## Git y compilación
- Compilar con `mvn clean compile`.
- No versionar `target/`, `.idea/`, `*.iml` ni ficheros generados de prueba (`agenda_*.txt`).