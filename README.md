\# Cine Luciérnaga



Aplicación web para la gestión de un cine: cartelera pública, reservas de entradas para usuarios registrados y administración de películas, funciones y usuarios.



\*\*Autor:\*\* Andres Brenes Herrera

\*\*Curso:\*\* SC403 – Desarrollo de Aplicaciones Web y Patrones

\*\*Universidad:\*\* Universidad Fidélitas

\*\*Profesora:\*\* Melanie Benavides Blandón

\*\*Entregable:\*\* Caso Práctico 2



\---



\## Tecnologías



\- Java 21

\- Spring Boot 4.1.1 (Spring MVC, Spring Data JPA, Spring Security, Validation)

\- Hibernate (`ddl-auto=validate`: el esquema lo crea `cine.sql`, no Hibernate)

\- MySQL 8.0+

\- Thymeleaf + `thymeleaf-extras-springsecurity6`

\- Bootstrap y Font Awesome (vía WebJars, no requiere internet para los estilos)

\- Maven y Lombok



\## Requisitos previos



\- JDK 21

\- Maven 3.9+ (o el Maven integrado de NetBeans)

\- MySQL Server 8.0 o superior y MySQL Workbench (o el cliente `mysql`)

\- Git



\## Instalación y ejecución



\### 1. Clonar el repositorio



```bash

git clone https://github.com/brenes2610-dotcom/EJERCICIOPRACTICO2\_ANDRESBRENES.git

cd EJERCICIOPRACTICO2\_ANDRESBRENES

```



\### 2. Importar la base de datos



El archivo `cine.sql` (en la raíz del repositorio) crea la base de datos `cine`, las tablas `rol`, `usuario`, `pelicula`, `funcion` y `reserva`, y carga datos de prueba.



\*\*Opción A: MySQL Workbench\*\*



1\. Conectarse al servidor local.

2\. `File → Open SQL Script…` y elegir `cine.sql`.

3\. Ejecutar todo el script (icono del rayo).



\*\*Opción B: línea de comandos\*\*



```bash

mysql -u root -p < cine.sql

```



> El script se ejecuta \*\*una sola vez\*\*. Si se corre de nuevo, MySQL responderá que las tablas ya existen. Para reiniciar la base de datos desde cero:

>

> ```sql

> DROP DATABASE IF EXISTS cine;

> ```

>

> y luego volver a ejecutar `cine.sql`.



\### 3. Configurar las credenciales



Las credenciales reales \*\*no están en el repositorio\*\*. `application.properties` trae valores de ejemplo:



```properties

spring.datasource.url=jdbc:mysql://localhost:3306/cine

spring.datasource.username=${DB\_USER:root}

spring.datasource.password=${DB\_PASSWORD:cambiar\_clave\_local}

```



Hay dos formas de poner la clave real de MySQL:



\*\*Opción A (recomendada): archivo `local.properties`\*\*



Crear un archivo llamado exactamente `local.properties` en la \*\*raíz del proyecto\*\* (junto a `pom.xml`) con una sola línea:



```properties

spring.datasource.password=su\_clave\_de\_mysql

```



Este archivo está en `.gitignore`, por lo que nunca se sube al repositorio. Si el usuario de MySQL no es `root`, agregar también `spring.datasource.username=su\_usuario`.



\*\*Opción B: variables de entorno\*\*



Definir `DB\_USER` y `DB\_PASSWORD` antes de iniciar la aplicación. Después de crearlas hay que reiniciar el IDE o la terminal para que las tomen.



\### 4. Ejecutar la aplicación



\*\*Desde NetBeans:\*\* clic derecho sobre el proyecto → `Clean and Build` y luego `Run`.



\*\*Desde la terminal:\*\*



```bash

mvn spring-boot:run

```



La aplicación inició bien cuando en la consola aparece `Started CineLuciernagaApplication`.



\### 5. Abrir en el navegador



\*\*http://localhost:93\*\*



El puerto configurado es el \*\*93\*\* (`server.port=93`). Se eligió el 93 porque Chrome, Brave y otros navegadores basados en Chromium bloquean el puerto 95 con el error `ERR\_UNSAFE\_PORT`.



\## Cuentas de prueba



| Rol | Correo | Contraseña |

|---|---|---|

| ADMIN | `admin@cine.example` | `Cine2026!` |

| USUARIO | `usuario@cine.example` | `Cine2026!` |



Las contraseñas están guardadas con BCrypt en la base de datos. Cualquier persona que se registre desde la página pública recibe el rol USUARIO.



\## Funcionalidades por rol



\### Público (sin iniciar sesión)



\- Inicio con tráiler incrustado.

\- Cartelera con funciones futuras de películas activas, con filtros por rango de fechas, género y título parcial.

\- Formulario de contacto con validación y confirmación en pantalla.

\- Registro de nuevos usuarios e inicio de sesión.



\### USUARIO



\- Reservar entradas para una función disponible.

\- Ver \*\*Mis reservas\*\* (solo las propias) y su detalle.

\- Cancelar una reserva propia \*\*antes\*\* de que inicie la función. La reserva queda como `CANCELADA` (no se borra) y los cupos se liberan.



\### ADMIN



\- Panel de administración.

\- Películas: listar, ver, crear, editar, activar y desactivar.

\- Funciones: listar, ver, crear, editar, activar y desactivar. Se conserva el historial de funciones con reservas.

\- Usuarios: listar, ver, crear, editar, activar y desactivar. El correo es único y no se puede desactivar la propia cuenta.



\## Reglas de negocio



\- La cantidad de entradas debe ser positiva y la función debe estar disponible (activa, de una película activa y en el futuro).

\- Nunca se supera la capacidad de la sala, ni siquiera con solicitudes simultáneas. Cada reserva bloquea la función con un bloqueo pesimista (`PESSIMISTIC\_WRITE`) dentro de una transacción antes de calcular los cupos.

\- Cupos disponibles = capacidad − entradas con estado `CONFIRMADA`.

\- No pueden existir dos funciones en la misma sala a la misma hora.

\- Una cuenta desactivada no puede iniciar sesión.



\## Seguridad



\- Spring Security con usuarios en base de datos (`UserDetailsService`) y contraseñas con BCrypt.

\- Inicio y cierre de sesión (el cierre es por POST con token CSRF).

\- Redirección según el rol: ADMIN va a `/admin` y USUARIO va a `/cartelera`.

\- Protección de rutas en el servidor:



| Rutas | Acceso |

|---|---|

| `/`, `/cartelera`, `/contacto`, `/registro/\*\*`, `/login` | Público |

| `/reservas/\*\*` | Rol USUARIO |

| `/admin/\*\*` | Rol ADMIN |



\- Verificación de titularidad: un usuario solo puede ver o cancelar sus propias reservas.

\- Acceso no autorizado redirige a `/acceso\_denegado`.



\## Consultas con Spring Data JPA



1\. \*\*Derivada:\*\* `UsuarioRepository.findByEmail`, usada en el inicio de sesión y la validación de correo único.

2\. \*\*`@Query` de cartelera:\*\* `FuncionRepository.buscarCartelera`, con filtros por fechas, género y título, más las reglas de visibilidad.

3\. \*\*`@Query` de cupos:\*\* `ReservaRepository.sumarEntradasConfirmadas`, que suma las entradas confirmadas de una función.



\## Estructura del proyecto



```text

src/main/java/com/mycompany/cineluciernaga

├── CineLuciernagaApplication.java

├── config          → SecurityConfig (reglas de acceso, BCrypt, login/logout)

├── controllers     → Inicio, Autenticacion, Cartelera, Reserva, Admin\*

├── domain          → Rol, Usuario, Pelicula, Funcion, Reserva

├── dto             → ContactoForm, RegistroForm, UsuarioAdminForm

├── repository      → interfaces JpaRepository

├── service         → interfaces de servicio y ReglaNegocioException

└── serviceimpl     → implementaciones de los servicios



src/main/resources

├── application.properties

└── templates       → vistas Thymeleaf (general/fragmentos.html, admin/, reservas/, ...)

```



\## Solución de problemas



| Síntoma | Causa y solución |

|---|---|

| `Access denied for user 'root'` | La clave en `local.properties` (o `DB\_PASSWORD`) no coincide con la de MySQL. |

| `Unknown database 'cine'` | No se ha importado `cine.sql`. |

| `Table 'rol' already exists` | `cine.sql` ya se ejecutó. Usar `DROP DATABASE IF EXISTS cine;` para reiniciar. |

| El navegador muestra `ERR\_UNSAFE\_PORT` | Se está usando el puerto 95. Usar el 93. |

| En NetBeans aparece `BUILD SUCCESS` pero no abre la página | La aplicación no arrancó (con DevTools Maven igual termina bien). Revisar el Output: debe verse `Started CineLuciernagaApplication` y quedar corriendo. |

| Error `Schema-validation` al iniciar | La base de datos no coincide con las entidades. Reimportar `cine.sql` desde cero. |

