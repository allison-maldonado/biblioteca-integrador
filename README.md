# Sistema de Gestión de Biblioteca

## 1. Descripción del proyecto

Este proyecto consiste en un sistema de gestión de biblioteca desarrollado con Java y Spring Boot. Está integrado por tres componentes independientes que se comunican entre sí:

- **Servicio principal:** administra los libros y autores, utiliza una base de datos MySQL y expone una API REST.
- **Servicio auxiliar:** calcula las multas por retraso de acuerdo con la sección del libro.
- **Bot de Telegram:** permite consultar autores y libros, buscar libros por ID y registrar nuevos libros.

## 2. Tecnologías utilizadas

- Java 17
- Spring Boot
- Maven
- MySQL
- Railway
- Render
- Telegram Bot API
- Git y GitHub
- IntelliJ IDEA

## 3. Servicios desplegados

| Componente | Plataforma | URL |
|---|---|---|
| Servicio principal | Railway | https://biblioteca-integrador-production.up.railway.app |
| Servicio auxiliar | Render | https://servicio-auxiliar-biblioteca.onrender.com |

### Endpoints del servicio principal

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/api/libros` | Consultar todos los libros |
| GET | `/api/libros/{id}` | Consultar un libro por ID |
| GET | `/api/libros/autor/{autorId}` | Consultar libros por autor |
| POST | `/api/libros` | Registrar un libro |
| GET | `/api/autores` | Consultar autores |
| POST | `/api/autores` | Registrar un autor |

### Endpoint del servicio auxiliar

`GET /api/multas/calcular?seccion=general&diasRetraso=3`

Este servicio recibe la sección del libro y los días de retraso, y devuelve la tarifa diaria y el total de la multa.

## 4. Tarifas de multas

| Sección | Multa por día |
|---|---:|
| Infantil | $3.00 |
| Juvenil | $5.00 |
| General | $7.00 |

El servicio principal consulta al servicio auxiliar para obtener la multa diaria correspondiente a cada libro.

## 5. Seguridad

El servicio principal utiliza autenticación HTTP Basic.

- Las consultas GET son públicas.
- Los registros mediante POST requieren usuario y contraseña.
- Las credenciales se configuran mediante las variables de entorno `API_USER` y `API_PASS`.

No se deben publicar las credenciales reales en este repositorio.
### Pruebas de autenticación
| Prueba | Resultado esperado |
|---|---|
| GET sin credenciales | 200 OK |
| POST sin credenciales | 401 Unauthorized |
| POST con credenciales incorrectas | 401 Unauthorized |
| POST con credenciales correctas y datos válidos | 201 Created |

Las credenciales de prueba se proporcionan por separado al profesor.

## 6. Bot de Telegram

**Usuario del bot:** `@prueba_4a_allisonbot`

El bot está desarrollado en Java y se comunica con el servicio principal mediante solicitudes HTTP.

### Comandos disponibles

| Comando | Función |
|---|---|
| `/start` | Mostrar bienvenida e instrucciones |
| `listar` | Mostrar todos los libros |
| `buscar 1` | Buscar un libro por ID |
| `autores` | Mostrar los autores registrados |
| `agregar titulo\|seccion\|anio\|autorId` | Registrar un libro |
|         |         |
### Ejemplo para registrar un libro

`agregar El amor en los tiempos del cólera|general|1985|1`

El bot utiliza las credenciales Basic Auth para registrar libros.

### Variables de entorno del bot

Se deben configurar las siguientes variables antes de ejecutar el programa:

- `TELEGRAM_TOKEN`: token proporcionado por BotFather.
- `API_USER`: usuario de autenticación del servicio principal.
- `API_PASS`: contraseña de autenticación del servicio principal.

### Ejecutar el bot localmente

Desde la carpeta `bot-telegram`, ejecutar:

```bash
mvn clean compile
mvn dependency:build-classpath -Dmdep.outputFile=classpath.txt
```

Después ejecutar:

```bash
java -cp "target/classes:$(cat classpath.txt)" com.biblioteca.bot.BotTelegram
```

El bot debe permanecer ejecutándose para recibir mensajes.

## 7. Base de datos

El servicio principal utiliza MySQL alojado en Railway.

La base de datos contiene las entidades:

- **Autor:** almacena la información de los autores.
- **Libro:** almacena el título, sección, año de publicación y la relación con su autor.

La relación entre ambas entidades es de uno a muchos: un autor puede tener varios libros.

## 8. Repositorio de GitHub

Código fuente del proyecto:

https://github.com/allison-maldonado/biblioteca-integrador

## 9. Pruebas realizadas

Se realizaron pruebas para comprobar:

- Consulta de todos los libros.
- Búsqueda de libros por ID.
- Consulta de libros por autor.
- Consulta de autores.
- Registro de autores y libros.
- Autenticación Basic Auth.
- Cálculo de multas por sección.
- Comunicación entre el servicio principal y el auxiliar.
- Funcionamiento de los comandos del bot de Telegram.

## 10. Conclusión

El proyecto integra tres componentes desarrollados en Java que trabajan de manera independiente y se comunican mediante servicios HTTP. Se implementó una API REST con persistencia en MySQL, un servicio auxiliar para calcular multas y un bot de Telegram para facilitar las operaciones de consulta y registro de libros.