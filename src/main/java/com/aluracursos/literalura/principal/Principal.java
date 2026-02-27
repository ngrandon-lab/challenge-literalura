package com.aluracursos.literalura.principal;

import com.aluracursos.literalura.modelos.*;
import com.aluracursos.literalura.repository.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.service.ConsumoAPI;
import com.aluracursos.literalura.service.ConvierteDatos;

import java.util.*;


public class Principal {
    Scanner teclado = new Scanner(System.in);
    ConsumoAPI consumoAPI = new ConsumoAPI();
    ConvierteDatos conversor = new ConvierteDatos();
    private List<DatosLibro> datosLibros = new ArrayList<>();

    // URL de API GUTENDEX
    private final String URL_BASE = "https://gutendex.com/books/";

    // Elementos para realizar la busqueda en la Base de Datos
    private LibroRepository repositorio;
    List<Libro> libros = new ArrayList<>();
    private AutorRepository autorRepository;

    // Constructores para consultas en base de datos
    public Principal(LibroRepository repository, AutorRepository autorRepository) {
        this.repositorio = repository;
        this.autorRepository = autorRepository;
    }

    // Menú principal
    public void mostrarMenu(){

        int opcion = -1;

        while(opcion != 0){
            String menu = """
                    \n*******************************************
                               BIENVENID@ A LITERALURA
                    *********************************************
                               Elija la opción deseada
                    ---------------------------------------------            
                    1- Buscar libro por título
                    2- Listar libros registrados
                    3- Listar autores registrados
                    4- Listar autores vivos en un determinado año
                    5- Listar libros por idioma
                    6- Top 5 libros más descargados
                    
                    0- Salir
                    *********************************************
                    """;
            System.out.println(menu);

            // Validar que el usuario ingrese un número
            if (!teclado.hasNextInt()) {
                System.out.println("!- Opción inválida, ingrese un número -!");
                teclado.nextLine();
                continue;
            }
            opcion = teclado.nextInt();
            teclado.nextLine();             // limpiar buffer

            // Opciones disponibles de la aplicación LiterAlura
            switch (opcion){
                case 1:
                    buscarLibroEnGutendex();
                    //System.out.println("Buscar libros en Gutendex y registra en Base de Datos");
                    break;
                case 2:
                    mostrarLibrosRegistrados();
                    //System.out.println("Mostrar libros registrados en Base de Datos");
                    break;
                case 3:
                    mostrarAutoresRegistrados();
                    //System.out.println("Mostrar autores registrados en Base de Datos");
                    break;
                case 4:
                    BuscarAutoresVivosEnAnio();
                    //System.out.println("Buscar autores vivos en determinado año en la Base de Datos");
                    break;
                case 5:
                    mostrarLibrosPorIdioma();
                    //System.out.println("Mostrar libros por idioma en Base de Datos");
                    break;
                case 6:
                    mostrarTop5Libros();
                    //System.out.println("Mostrar Top 5 de libros más descargados desde Base de Datos");
                    break;
                case 0:
                    opcion = 0;
                    System.out.printf(">>> Cerrando aplicación LiterAlura...\n");
                    break;
                default:
                    System.out.printf("!- Opción inválida. Intente nuevamente -!\n");
                    break;
            }
        }
    }

    public void buscarLibroEnGutendex(){
        System.out.println("Ingrese el nombre del libro que desea buscar");
        var buscarLibro = teclado.nextLine();

        // Instancias que busca en Gutendex el libro deseado por el usuario y crea el objeto Datos.class
        var json = consumoAPI.obtenerDatos(URL_BASE + "?search=" + buscarLibro.replace(" ", "+"));
        var datosBusqueda = conversor.obtenerDatos(json, Datos.class);

        Optional<DatosLibro> libroBuscado = datosBusqueda.resultados().stream()
                .filter(l -> l.titulo().toUpperCase().contains(buscarLibro.toUpperCase()))
                .findFirst();

        // Si la busqueda encontró un libro se registra en la base de datos y se informa al usuario por pantalla
        if (libroBuscado.isPresent()) {
            DatosLibro libro = libroBuscado.get();

            // Verificar si el libro ya existe en la base de datos
            Optional<Libro> libroExistente = repositorio.findByTituloContainsIgnoreCase(libro.titulo());
            if (libroExistente.isPresent()) {
                System.out.println("!- El libro '" + libro.titulo() + "' ya está registrado en la base de datos -!");
                return;
            }

            // Por cada autor, busca si ya existe en base de datos, si no lo crea
            List<Autor> autores = libro.autor().stream()
                    .map(a -> autorRepository.findByNombre(a.nombre())
                            .orElseGet(() -> autorRepository.save(new Autor(a))))
                    .collect(java.util.stream.Collectors.toList());

            // Se registra en base de datos el libro
            Libro datosLibro = new Libro(libro, autores);
            repositorio.save(datosLibro);

            System.out.println("-- Libro encontrado y registrado exitosamente --");
            System.out.printf("  Título    : %s%n", libro.titulo());
            System.out.printf("  Autor(es) : %s%n", autores.stream()
                    .map(Autor::getNombre)
                    .collect(java.util.stream.Collectors.joining(", ")));
        } else {
            System.out.println("!- No se encontró el libro -! " + buscarLibro);
        }
    }

    private void mostrarLibrosRegistrados(){
        // Implementa consulta en base de datos
        libros = repositorio.findAll();  // Convertí la variable a un ambito GLOBAL

        // Verificar si existen libros registrados en la base de datos
        if (libros.isEmpty()) {
            System.out.println("!- No hay libros registrados en la base de datos -!");
            return;
        }
        // Se imprimen resultados ordenados alfabéticamente según nombre (titulo)
        libros.stream()
                .sorted(Comparator.comparing(Libro::getTitulo))
                .forEach(l -> System.out.println("------------- LIBRO -------------" +
                        "\n Titulo: " + l.getTitulo() +
                        "\n Autor(es)  : " + l.getAutores().stream()
                        .map(a -> a.getNombre())
                        .collect(java.util.stream.Collectors.joining(", ")) +
                        "\n Idioma: " + l.getIdioma() +
                        "\n Descargas: " + l.getNumDeDescargas()
                ));
    }

    private void mostrarAutoresRegistrados(){
        // Implementa consulta en base de datos
        List<Autor> autores = autorRepository.findAll();

        // Verificar si existen autores registrados en la base de datos
        if (autores.isEmpty()) {
            System.out.println("!- No hay autores registrados en la base de datos -!");
            return;
        }
        // Se imprimen resultados ordenados alfabéticamente según nombre
        autores.stream()
                .sorted(Comparator.comparing(Autor::getNombre))
                .forEach(a -> System.out.println(
                        "------------- FICHA AUTOR -------------" +
                                "\n Nombre          : " + a.getNombre() +
                                "\n Fecha Nacimiento : " + (a.getFechaNacimiento() != null ? a.getFechaNacimiento() : "Desconocida") +
                                "\n Fecha Fallecimiento : " + (a.getFechaFallecimiento() != null ? a.getFechaFallecimiento() : "Desconocida") +
                                "\n Libros          : [" + a.getLibros().stream()
                                .map(Libro::getTitulo)
                                .collect(java.util.stream.Collectors.joining(", ")) + "]"
                ));
    }

    private void BuscarAutoresVivosEnAnio(){
        System.out.println("Ingrese el año que desea consultar:");
        var anio = teclado.nextLine();

        // Implementa consulta en base de datos
        List<Autor> autores = autorRepository.findAutoresVivosEnAnio(Integer.parseInt(anio));

        // Verificar si existen autores registrados en la base de datos
        if (autores.isEmpty()) {
            System.out.println("No se encontraron autores vivos en el año: " + anio);
            return;
        }
        // Se imprimen resultados encontrados
        System.out.println("Autores vivos en el año " + anio + ":");
        autores.forEach(a -> System.out.println(
                "------------- AUTOR -------------" +
                        "\n Nombre              : " + a.getNombre() +
                        "\n Fecha Nacimiento    : " + a.getFechaNacimiento() +
                        "\n Fecha Fallecimiento : " + (a.getFechaFallecimiento() != null ? a.getFechaFallecimiento() : "Aún vivo") +
                        "\n Libros              : " + a.getLibros().stream()
                        .map(Libro::getTitulo)
                        .collect(java.util.stream.Collectors.joining(", "))
        ));
    }

    public void mostrarLibrosPorIdioma() {
        String menu = """
            Ingrese el idioma que desea consultar:
            --------------------------------------
            es - Español
            en - Inglés
            fr - Francés
            pt - Portugués
            --------------------------------------
            """;
        System.out.println(menu);
        var idioma = teclado.nextLine().trim().toLowerCase();

        // Implementa consulta en base de datos
        List<Libro> librosPorIdioma = repositorio.findByIdioma(idioma);

        // Verifica si existen libros registrados en la base de datos en el idioma indicado
        if (librosPorIdioma.isEmpty()) {
            System.out.println("No se encontraron libros en el idioma: " + idioma);
            return;
        }

        // Se imprimen resultados encontrados
        System.out.println("Libros en idioma '" + idioma + "':");
        librosPorIdioma.stream()
                .sorted(Comparator.comparing(Libro::getTitulo))
                .forEach(l -> System.out.println(
                        "------------- LIBRO -------------" +
                                "\n Título   : " + l.getTitulo() +
                                "\n Autor(es): " + l.getAutores().stream()
                                .map(Autor::getNombre)
                                .collect(java.util.stream.Collectors.joining(", ")) +
                                "\n Idioma   : " + l.getIdioma() +
                                "\n Descargas: " + l.getNumDeDescargas()
                ));

    }

    private void mostrarTop5Libros(){
        // Implementa consulta en base de datos
        List<Libro> top5 = repositorio.findTop5ByOrderByNumDeDescargasDesc();

        // Verifica si existen libros registrados en la base de datos
        if (top5.isEmpty()) {
            System.out.println("No hay libros registrados en la base de datos.");
            return;
        }

        // Se imprimen resultados encontrados
        System.out.println("====== TOP 5 LIBROS MÁS DESCARGADOS ====== ");
        int[] posicion = {1};
        top5.forEach(l -> System.out.println(
                "#" + posicion[0]++ +
                        "\n Título   : " + l.getTitulo() +
                        "\n Autor(es): " + l.getAutores().stream()
                        .map(Autor::getNombre)
                        .collect(java.util.stream.Collectors.joining(", ")) +
                        "\n Idioma   : " + l.getIdioma() +
                        "\n Descargas: " + l.getNumDeDescargas()
        ));
    }
}
