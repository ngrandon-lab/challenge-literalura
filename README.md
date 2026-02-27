# 📚 LiterAlura

Aplicación de consola desarrollada en Java que permite buscar libros a través de la API de [Gutendex](https://gutendex.com/), guardarlos en una base de datos PostgreSQL y consultarlos de distintas formas.

---

## 🧩 ¿Qué hace esta aplicación?

LiterAlura te permite:

1. **Buscar un libro por título** — Consulta la API de Gutendex y guarda el libro en tu base de datos local.
2. **Listar libros registrados** — Muestra todos los libros guardados ordenados alfabéticamente.
3. **Listar autores registrados** — Muestra todos los autores con sus fechas de nacimiento y fallecimiento.
4. **Buscar autores vivos en un año** — Filtra autores que estaban vivos en un año específico.
5. **Listar libros por idioma** — Filtra los libros según su idioma (es, en, fr, pt).
6. **Top 5 libros más descargados** — Muestra los 5 libros con más descargas registradas.

---

## 🛠️ Tecnologías utilizadas

| Tecnología | ¿Para qué se usa? |
|---|---|
| Java 17 | Lenguaje principal de la aplicación |
| Spring Boot | Framework que facilita la configuración y ejecución |
| Spring Data JPA | Permite interactuar con la base de datos sin escribir SQL manual |
| PostgreSQL | Base de datos donde se guardan libros y autores |
| Jackson | Convierte el JSON de la API en objetos Java |
| Gutendex API | API pública y gratuita con información de miles de libros |

---

## 🗂️ Estructura del proyecto

```
literalura/
├── modelos/
│   ├── Autor.java          → Entidad que representa un autor en la base de datos
│   ├── Libro.java          → Entidad que representa un libro en la base de datos
│   ├── Datos.java          → Mapea la respuesta principal de la API
│   ├── DatosLibro.java     → Mapea los datos de un libro desde la API
│   └── DatosAutor.java     → Mapea los datos de un autor desde la API
├── repository/
│   ├── LibroRepository.java  → Consultas a la tabla de libros
│   └── AutorRepository.java  → Consultas a la tabla de autores
├── principal/
│   └── Principal.java      → Menú y lógica principal de la aplicación
├── service/
│   ├── ConsumoAPI.java     → Hace las peticiones HTTP a Gutendex
│   └── ConvierteDatos.java → Convierte el JSON en objetos Java
└── LiteraluraApplication.java → Punto de entrada de la aplicación
```

---

## 🗃️ Base de datos

La aplicación crea automáticamente tres tablas en PostgreSQL:

```
autores                    libros_autores         libros
──────────────────         ──────────────         ──────────────────
id (PK)                    libro_id (FK)  ──────► id (PK)
nombre (único)             autor_id (FK) ◄──────  titulo (único)
fecha_nacimiento                                   idioma
fecha_fallecimiento                                num_de_descargas
```

Un autor puede tener varios libros y un libro puede tener varios autores. Esta relación se llama **ManyToMany** y se gestiona a través de la tabla intermedia `libros_autores`. Gracias a esto, cada autor se guarda **una sola vez** aunque aparezca en múltiples libros.

---

## ⚙️ Configuración

En el archivo `src/main/resources/application.properties` configura tu base de datos:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/literalura
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

> 💡 `ddl-auto=update` hace que Spring cree o actualice las tablas automáticamente al iniciar la aplicación. Muy útil mientras estás desarrollando.

---

## ▶️ ¿Cómo ejecutar el proyecto?

1. Asegúrate de tener instalado **Java 17** y **PostgreSQL**.
2. Crea una base de datos en PostgreSQL llamada `literalura`.
3. Configura tus credenciales en `application.properties`.
4. Ejecuta la aplicación desde tu IDE o con el comando:

```bash
./mvnw spring-boot:run
```

5. Aparecerá el menú en consola y podrás empezar a buscar libros.

---

## 💡 Conceptos clave que aprenderás con este proyecto

- **API REST**: Cómo consumir datos de internet en formato JSON.
- **JPA / Hibernate**: Cómo mapear clases Java a tablas de base de datos con anotaciones como `@Entity`, `@Table`, `@ManyToMany`.
- **Spring Data JPA**: Cómo hacer consultas a la base de datos solo nombrando métodos, por ejemplo `findByIdioma()` o `findTop5ByOrderByNumDeDescargasDesc()`.
- **Records en Java**: Las clases `DatosLibro` y `DatosAutor` usan `record`, una forma moderna y compacta de crear clases de solo lectura.
- **Streams y lambdas**: Se usan para filtrar, ordenar y transformar listas de forma elegante.

---

## 👨‍💻 Autor

Proyecto desarrollado por Nicolás Grandón (@ngrandon) como parte del Challenge 2 del programa **ONE (Oracle Next Education)** en colaboración con **Alura Latam**.
