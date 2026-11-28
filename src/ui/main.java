package src.ui;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.annotation.ElementType;
import java.nio.charset.StandardCharsets;

import src.data.FileManager;
import src.domain.StoreMovie;
import src.domain.*;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    public static StoreMovie store = null;
    public  static Scanner sc= new Scanner(System.in, StandardCharsets.UTF_8);
    public void main(String[] args) {

        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        try {
            store = FileManager.loadStore();
            System.out.println("Cargado exitósamente");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al cargar los datos: " + e.getMessage());
        }

        if (store == null) {
            store = new StoreMovie("PeliPlus", "71484", "Parque Caldas", 20000f);
        }

        try {
            FileManager.saveStore(store);
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
        }

        System.out.println("Tienda: "+store.getName());
        System.out.println("Fecha actual: "+store.getCurrentDate());

        int option = 0;
        while (option!=7) { 
            System.out.println("Ingresa una de las siguientes opciones.");
            System.out.println("1. Gestión de películas");
            System.out.println("2. Gestión de clientes");
            System.out.println("3. Alquileres y devoluciones");
            System.out.println("4. Apoyo a decisiones (Alertas)");
            System.out.println("5. Reportes y exportación");
            System.out.println("6. Simular paso del tiempo");
            System.out.println("7. Guardar y salir");

        try {
            option = Integer.parseInt(sc.nextLine());
            System.out.println();
            chooseMenu(option);
        } catch (NumberFormatException e){ 
            System.out.println("Dato ingresado de formato inválido");
            option = 0 ;
        }
        }
        System.out.println("Saliendo...");
        sc.close();
    }


    public void moviesAdministrationMenu(){
        int option = 0;
        while(option!= 9){ 
            
            System.out.println("Ingresa una opción");
            System.out.println();
            System.out.println("1. Registrar nueva película/ejemplar");
            System.out.println("2. Listar catálogo completo");
            System.out.println("3. Buscar por título");
            System.out.println("4. Filtrar por categoría");
            System.out.println("5. Filtrar por disponibilidad");
            System.out.println("6. Buscar película por ID exacto");
            System.out.println("7. Actualizar datos de una película");
            System.out.println("8. Eliminar o desactivar película");
            System.out.println("9. Volver al menú anterior");

            try{
            option = Integer.parseInt(sc.nextLine());
            switch(option){
                case 1: newMovie();
                break;
                case 2:showCatalog(store.getMovies());
                break;
                case 3: movieSearch();
                break;
                case 4: categorySearch();
                break;
                case 5: availableSearch();
                break;
                case 6: searchMovieById();
                break;
                case 7: updateMovieData();
                break;
                case 8: deleteMovie();
                break;
                case 9: 
                System.out.println("Volviendo... ");
                return ;

                default: System.out.println("Entrada inválida");

            } } catch (NumberFormatException e){
                System.out.println("Dato ingresado de formato inválido");

            } catch (IllegalArgumentException e) {
                System.out.println("Error: "+e.getMessage());
                System.out.println("Vuelva a intentarlo");
                option = 0;
            }
        }
    }

    public void chooseMenu(int option){
        switch(option){
            case 0:
            break;
            case 1: moviesAdministrationMenu();
            break;
            case 2: 
            break;
            case 3: 
            break;
            case 4: 
            break;
            case 5:
            break;
            case 6: 
            break;
            default: System.out.println("Entrada inválida");
        }
    }

    public void newMovie(){
        try {
        System.out.println("Ingresa los datos de la película");
        System.out.println();

        System.out.println("Título: ");
        String title = sc.nextLine();

        System.out.println("Clasificación PEGI: ");
        int pegi= Integer.parseInt(sc.nextLine());

        System.out.println("Año de lanzamiento: ");
        int release= Integer.parseInt(sc.nextLine());

        System.out.println("Categoría Principal: ");
        String category=sc.nextLine();

        store.createMovies(title,pegi,release,category);

        System.out.println("Película agregada con éxito");

        } catch (NumberFormatException e){
            System.out.println("Error: con es tipo de dato");
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage() );
        }
    }

    public void showCatalog(List<Movie> movies){
        try {
        for(Movie m: movies){
            System.out.println("Título: "+m.getTitle());
            System.out.println("Año de lanzamiento: "+m.getRelease());
            System.out.println("Categoría principal: "+m.getCategory());
            System.out.println("PEGI: "+m.getPegi());
            System.out.println("ID: "+m.getId());
            System.out.println("---------------------------------------" + "\n");
        }
    } catch (IllegalArgumentException e){
        System.out.println("Error: "+e.getMessage());
    }
    }

    public void movieSearch(){
        try { 
        System.out.println("Ingresa el título de la película");
        String title= sc.nextLine();

        List<Movie> coincidences = store.searchMoviesByTitle(title, StoreMovie.movieFilter.All);
        showCatalog(coincidences);
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    public void categorySearch(){
        try{
            System.out.println("\n Ingresa la categoría que deseas filtrar");
            String category=sc.nextLine();

            var categoryMovies = store.filterCategory(category, StoreMovie.movieFilter.All);
            System.out.println("\n Todas las películas (Disponibles y no disponibles) de la categoría: " + category);
            showCatalog(categoryMovies);
            
            categoryMovies = store.filterCategory(category, StoreMovie.movieFilter.Available);
            System.out.println("\n Todas las películas disponibles de la categoría: " + category);
            showCatalog(categoryMovies);

            categoryMovies = store.filterCategory(category, StoreMovie.movieFilter.Renting);
            System.out.println("\n Todas las películas no disponibles de la categoría: " + category);
            showCatalog(categoryMovies);

        } catch(IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        } 
    }

    public void availableSearch(){
        try { 
        var availableMovies=store.filterAvailable(StoreMovie.movieFilter.Available);
        System.out.println("\n Películas disponibles: ");
        showCatalog(availableMovies);

        availableMovies=store.filterAvailable(StoreMovie.movieFilter.Renting);
        System.out.println(" \n Películas no disponibles en el momento:");
        showCatalog(availableMovies);
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    public void searchMovieById(){
        try{ 
        System.out.println("\n Ingresa el ID de la película que quieres buscar");
        int id = Integer.parseInt(sc.nextLine());

        var movie = store.searchMovieById(id);
        System.out.println("\n Resultado de la busqueda:");
        showCatalog(List.of(movie));

        } catch (NumberFormatException e){
            System.out.println("\n Entrada inválida");
        } catch (IllegalArgumentException e){
            System.out.println("\n Error: "+e.getMessage());
        }
    }

    public void updateMovieData(){
        try { 
        System.out.println("\n Ingresa el ID de la película que deseas editar: ");
        int id = Integer.parseInt(sc.nextLine());
        store.searchMovieById(id);

        System.out.println("\n Ingresa los nuevos datos de la película");

        System.out.println("\n Título: ");
        String title = sc.nextLine();

        System.out.println("\n Clasificación PEGI: ");
        int pegi = Integer.parseInt(sc.nextLine());

        System.out.println("\n Año de lanzamiento: ");
        int release = Integer.parseInt(sc.nextLine());

        System.out.println("Categoría Principal: ");
        String category = sc.nextLine();

        store.updateMovie(id,title,pegi,release,category);

        System.out.println("Película actualizada con éxito");

        } catch (NumberFormatException e) {
            System.out.println("Entrada inválida");
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    public void deleteMovie(){
        try { 
        System.out.println("\n Ingresa el ID de la película a eliminar");
        int id = Integer.parseInt(sc.nextLine());
        var movie = store.searchMovieById(id);
        System.out.println("\n Desea eliminar esta copia específica o todas las copias en el catálogo?");
        System.out.println("\n 1. Esta copia específica");
        System.out.println("\n 2. Todas las copias");
        int option = Integer.parseInt(sc.nextLine());

        switch(option){
            case 1:
            store.deleteMovie(movie, StoreMovie.deleteOption.One_only);
            System.out.println("\n Eliminada/Desactivada con éxito");
            break;
            case 2: 

            store.deleteMovie(movie, StoreMovie.deleteOption.All_copies);
            System.out.println("\n Todas las copias han sido eliminadas exitosamente");
            break;
            default: System.out.println("\n Entrada inválida");
        }
        } catch (NumberFormatException e){
            System.out.println("\n Entrada inválida");
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    }

}