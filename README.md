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
| `DB_URL` | `jdbc:postgresql://HOST/categorias_db?sslmode=require&tcpKeepAlive=true&socketTimeout=20&connectTimeout=10` (la de la base en la nube; los ultimos tres evitan que se quede esperando una conexion muerta) |
| `DB_USERNAME`, `DB_PASSWORD` | Usuario y contraseña de esa base |
| `DB_POOL` | `3` (en Alwaysdata el comando lo baja a 2) |
| `SPRING_DATASOURCE_HIKARI_KEEPALIVETIME` | `60000` (revisa cada minuto que las conexiones sigan vivas) |
| `SPRING_DATASOURCE_HIKARI_MAXLIFETIME` | `300000` (cambia cada conexion por una nueva a los 5 minutos) |
| `JWT_SECRET` | La misma de ms-autenticacion (David) |
| `EUREKA_ENABLED` | `true` |
| `EUREKA_URL` | `https://eventoitch-eureka.onrender.com/eureka` |
| `EUREKA_PREFER_IP` | `false` |
| `EUREKA_HOSTNAME` | Dirección pública de este servicio, sin `https://` |
| `EUREKA_HTTP` / `EUREKA_HTTPS` | `false` / `true` |
| `CORS_ORIGENES` | `https://eventoitch-front.vercel.app,http://localhost:5173` |
| `SHOW_SQL` | `false` |
| `PORT` | Lo pone el proveedor |

## Desplegado en Alwaysdata (JAR, gratis)

Direccion: https://ms-categorias.alwaysdata.net (cuenta `ms-categorias`, plan Free, Java 25).

El plan gratis tiene **256 MB de RAM**, así que la JVM se arranca con poca memoria
(ver la prueba de memoria en la documentación: ~245 MB con Eureka activo).

1. Compilar el JAR: `.\mvnw clean package -DskipTests` → `target/ms-categorias-0.0.1-SNAPSHOT.jar`.
2. *Remote access › SSH/SFTP*: activar *Enable password login* del usuario de la cuenta.
3. Subir el JAR y dejarlo como `~/ms-categorias/app.jar`:
   `scp target\ms-categorias-0.0.1-SNAPSHOT.jar ms-categorias@ssh-ms-categorias.alwaysdata.net:app.jar`
   y luego, por `ssh`, `mkdir -p ms-categorias && mv -f app.jar ms-categorias/`.
4. *Web › Sites*: la cuenta trae un sitio PHP de ejemplo con la direccion `ms-categorias.alwaysdata.net`;
   se edita ese mismo sitio y se cambia a tipo **User program**:
   - *Working directory*: `/home/ms-categorias/ms-categorias`
   - *Command* (una sola linea):

   ```
   java -Xmx72m -Xss228k -XX:+UseCompactObjectHeaders -XX:MaxMetaspaceSize=96m -XX:CompressedClassSpaceSize=24m -XX:ReservedCodeCacheSize=16m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:CICompilerCount=1 -XX:MaxDirectMemorySize=8m -XX:+ExitOnOutOfMemoryError -jar app.jar --server.address=:: --server.port=$PORT --server.tomcat.threads.max=4 --server.tomcat.accept-count=50 --spring.datasource.hikari.maximum-pool-size=2
   ```

   Con el comando anterior (`threads.max=20` y 3 conexiones) el servicio se trababa o se reiniciaba cuando el
   front hacia varias peticiones a la vez, porque no le alcanzaban los 256 MB. Lo que cambio:
   - `-XX:+UseCompactObjectHeaders` (Java 25): cada objeto ocupa menos memoria.
   - `-XX:+ExitOnOutOfMemoryError`: si aun asi se acaba la memoria, Java se cierra y Alwaysdata lo vuelve a
     encender, en vez de quedarse colgado.
   - `threads.max=4` y `accept-count=50`: atiende 4 peticiones a la vez y las demas esperan en fila.
   - `hikari.maximum-pool-size=2`: 2 conexiones a la base en lugar de 3.

   Prueba (30 nov 2026): el front usando Categorias y Eventos y 32 peticiones a la base (8 al mismo tiempo)
   respondieron todas sin que el servicio se reiniciara.

   - *Environment*: las variables de arriba (una por linea, formato `NOMBRE=valor`).
5. Revisar `https://ms-categorias.alwaysdata.net/actuator/health` y que aparezca en UP en el Eureka de David: https://eventoitch-eureka.onrender.com.

Si no hay peticiones, Alwaysdata apaga el programa a los 30 minutos y lo vuelve a encender con la siguiente
(*Idle time* en la pestaña ADVANCED del sitio).
