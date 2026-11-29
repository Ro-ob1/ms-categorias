# ms-categorias

Microservicio de **Categorías** de EventoITCH (puerto 8084). Registra, edita, da de baja (borrado lógico con
`estatus`) y reactiva las categorías de los eventos, con su color identificador.

Spring Boot 4.1 · Java 25 · PostgreSQL · Eureka · Spring Security con JWT.
**Despliegue: JAR nativo** (`java -jar`, sin Docker).

## Correrlo en esta compu

1. Crear la base `categorias_db` en PostgreSQL.
2. Copiar `local.properties.example` como `local.properties` y poner la contraseña de PostgreSQL y el `JWT_SECRET`
   (pedirlo a David por privado). Ese archivo **no se sube** a GitHub.
3. Correr `MsCategoriasApplication` desde STS, o en la terminal: `.\mvnw spring-boot:run`.
4. Revisar `http://localhost:8084/actuator/health` → `{"status":"UP"}`.

## Variables de entorno (nube)

| Variable | Qué poner |
|---|---|
| `DB_URL` | `jdbc:postgresql://HOST/categorias_db?sslmode=require` (la de la base en la nube) |
| `DB_USERNAME`, `DB_PASSWORD` | Usuario y contraseña de esa base |
| `DB_POOL` | `3` |
| `JWT_SECRET` | La misma de ms-autenticacion (David) |
| `EUREKA_ENABLED` | `true` |
| `EUREKA_URL` | `https://eventoitch-eureka.onrender.com/eureka` |
| `EUREKA_PREFER_IP` | `false` |
| `EUREKA_HOSTNAME` | Dirección pública de este servicio, sin `https://` |
| `EUREKA_HTTP` / `EUREKA_HTTPS` | `false` / `true` |
| `CORS_ORIGENES` | `https://eventoitch-front.vercel.app,http://localhost:5173` |
| `SHOW_SQL` | `false` |
| `PORT` | Lo pone el proveedor |

## Desplegar en Alwaysdata (JAR, gratis)

El plan gratis tiene **256 MB de RAM**, así que la JVM se arranca con poca memoria
(ver la prueba de memoria en la documentación).

1. Compilar el JAR: `.\mvnw clean package -DskipTests` → `target/ms-categorias-0.0.1-SNAPSHOT.jar`.
2. Subirlo por SSH/SFTP a la cuenta (por ejemplo a `~/ms-categorias/app.jar`).
3. En *Web › Sites* crear un sitio de tipo **User program** con este comando:

   ```
   java -Xmx72m -Xss228k -XX:MaxMetaspaceSize=96m -XX:CompressedClassSpaceSize=24m -XX:ReservedCodeCacheSize=16m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:CICompilerCount=1 -XX:MaxDirectMemorySize=8m -jar ~/ms-categorias/app.jar --server.address=:: --server.port=$PORT --server.tomcat.threads.max=20
   ```

4. En *Environment* poner las variables de arriba.
5. Revisar `https://SU-DIRECCION/actuator/health` y que aparezca en UP en el Eureka de David: https://eventoitch-eureka.onrender.com.
