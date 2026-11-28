package src.ui;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.annotation.ElementType;
import java.nio.charset.StandardCharsets;

import src.data.FileManager;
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
            switch(option){
            case 1: moviesAdministrationMenu();
            break;
            case 2: customerAdministranMenu();
            break;
            case 3: 
            break;
            case 4: 
            break;
            case 5: 
            break;
            case 6:
            break;
            case 7:; 
            break;
            default: System.out.println("Entrada inválida");
        };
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

    public void newMovie(){
        boolean back = false;
        while (!back) {
            
            try {
            System.out.println("Ingresa los datos de la película");
            System.out.println();
    
            System.out.println("Título: ");
            String title = sc.nextLine();
            store.validateString(title);
    
            System.out.println("Clasificación PEGI: ");
            int pegi= Integer.parseInt(sc.nextLine());
            store.validateNumber(pegi);
    
            System.out.println("Año de lanzamiento: ");
            int release= Integer.parseInt(sc.nextLine());
            store.validateNumber(release);
    
            System.out.println("Categoría Principal: ");
            String category=sc.nextLine();
            store.validateString(category);
    
            store.createMovies(title,pegi,release,category);
            back = true;
    
            System.out.println("Película agregada con éxito");
    
            } catch (NumberFormatException e){
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage() );
            }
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
        boolean back = false;
        while (!back) {
            
            try { 
            System.out.println("Ingresa el título de la película");
            String title= sc.nextLine();
    
            List<Movie> coincidences = store.searchMoviesByTitle(title, StoreMovie.movieFilter.All);
            showCatalog(coincidences);
            back = true;
            } catch (IllegalArgumentException e){
                System.out.println("Error: "+e.getMessage());
            }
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
        boolean back = false;
        
        while (!back) {
            try{ 
            System.out.println("\n Ingresa el ID de la película que quieres buscar");
            int id = Integer.parseInt(sc.nextLine());
    
            var movie = store.searchMovieById(id);
            System.out.println("\n Resultado de la busqueda:");
            showCatalog(List.of(movie));
            back = true;
            } catch (NumberFormatException e){
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("\n Error: "+e.getMessage());
            }
            
        }
    }

    public void updateMovieData(){
        boolean back = false;
        while (!back) {
            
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
            back = true;
            System.out.println("Película actualizada con éxito");
    
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    public void deleteMovie(){
        boolean back = false;
        while (!back) {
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
                back = true;
                System.out.println("\n Eliminada/Desactivada con éxito");
                break;
                case 2: 
                store.deleteMovie(movie, StoreMovie.deleteOption.All_copies);
                back = true;
                System.out.println("\n Todas las copias han sido eliminadas exitosamente");
                break;
                default: System.out.println("\n Entrada inválida");
            }
            } catch (NumberFormatException e){
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: "+e.getMessage());
            }
            
        }
    }
    
    public  void customerAdministranMenu(){
        int option = 0;
        while (option != 7) {
            
                    System.out.println(" \n GESTION DE CLIENTES ");
        System.out.println(" Ingrese una de las opciones ");
        System.out.println(" 1: Registrar cliente ");
        System.out.println(" 2: Lista de clientes (Activos/ Todos ");
        System.out.println(" 3: Buscar cliente por (id o nombre )");
        System.out.println(" 4: Actualizar datos de el cliente ");
        System.out.println(" 5: Eliminar cliente ");
        System.out.println(" 6: Consultar historial de alquileres de el cliente ");
        System.out.println(" 7: Volver al menu principal");

        try {
            option = Integer.parseInt(sc.nextLine());

            switch (option) {
                case 1: newCustomer();
                    break;
                case 2: listCustomerMenu();
                    break;
                case 3: searchCustomerMenu();
                    break;
                case 4: updateDataCustomer();
                    break;
                case 5: deleterCustomer();
                    break;
                case 6: consultRents();
                    break;
                default:
                    System.out.println("Entrada invalida");
                    break;
            }
        } catch (NumberFormatException e) {
            System.out.println("Entrada invalida vuelva a intentarlo");
            option = 0;
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
            System.out.println("Vuelva a intentarlo");
            option = 0;
        }
        }
    }

    public void newCustomer (){
        boolean back = false;
        while (!back) {
            try {
            System.out.println("Ingresar el id");
            int id = Integer.parseInt(sc.nextLine());
            store.searchCustomerById(id);

            System.out.println("Name: ");
            String name = sc.nextLine();
            store.validatePersonName(name);

            System.out.println("Edad: ");
            int age = Integer.parseInt(sc.nextLine());
            store.validateNumber(age);
        
            System.out.println("Direccion: ");
            String address = sc.nextLine();
            store.validateString(address);

            var customer = new Customer(id, age, name, address);
            store.addCustomers(customer);
            back = true;
            System.out.println("Cliente agregado con éxito");

            } catch (NumberFormatException e){
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage() );
            }
        }
    }

    public void showListCustomer(List<Customer> customers){
        try{
        for(Customer c: customers){
            System.out.println("Name: " + c.getName() );
            System.out.println("Id: " + c.getIdentificationNumber());
            System.out.println("Direccion: " + c.getAge());
            System.out.println("Numero de alquileres: " + c.getRentalsAcount());
            System.out.println(" ----------------------------- \n ");
            }
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void listCustomerMenu(){
        System.out.println("Ingrese un ade las opciones: ");
        System.out.println(" 1: Para los clientes activos");
        System.out.println(" 2: Para todos los cliente ");

        boolean back = false;
        while (!back) {
            try{
            int option = Integer.parseInt(sc.nextLine());
    
            switch (option) {
                case 1:
                    showListCustomer(store.filterCustomersByStatus(true));
                    back = true;
                    break;
                case 2:
                    showListCustomer(store.getCustomers());
                    back = true;
                    break;
                default:
                    System.out.println(" Vuelva a intentarlo, ingresando una opcion valida");
                    return;
                }
            }catch (NumberFormatException e){
                formatoInvalid();
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    public void searchCustomerMenu(){

        System.out.println(" Ingrese una de las opciones");
        System.out.println("1: Para buscar por id");
        System.out.println("2: Para buscar por nombre");


        boolean back = false;
        while (!back) {
            
            try {
                int option = Integer.parseInt(sc.nextLine());
    
                switch (option) {
                    case 1:
                        System.out.println("Ingresar el id");
                        int id = Integer.parseInt(sc.nextLine());
                        var customer = store.searchCustomerById(id);
                        showListCustomer(List.of(customer));
                        back = true;
                        break;
                    case 2:
                        System.out.println("Ingrese el nombre de el cliente");
                        String name = sc.nextLine();
                        showListCustomer(store.searchCustomersByName(name));
                        back = true;
                        break;
                    default:
                        System.out.println(" Vuelva a intentarlo, ingresando una opcion valida");
                        break;
                }
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public void updateDataCustomer(){
        boolean back = false;
        while (!back) {
            try {
                System.out.println("Ingrese el id de el cliente");
                int id = Integer.parseInt(sc.nextLine());
                store.searchCustomerById(id);
    
                System.out.println("Ingrese el nuevo nombre");
                String name = sc.nextLine();
                store.validatePersonName(name);
    
                System.out.println("Ingrese su edad");
                int age = Integer.parseInt(sc.nextLine());
                store.validateNumber(age);
    
                System.out.println("Ingrese su direccion");
                String address = sc.nextLine();
                store.validateString(address);
    
                store.updateCustomer(id, age, name, address);
                back = true;
                System.out.println("Datos de el cliente actualizados con exito");
    
            } catch (NumberFormatException e) {
                formatoInvalid();
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            
        };
    }   

    public void deleterCustomer(){
        boolean back = false;
        while (!back) {
            
            try {
                System.out.println("Ingrese el id de el cliente que se va a eliminar");
                int id = Integer.parseInt(sc.nextLine());
                store.deleteCustomer(id);
                back = true;
    
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public void consultRents(){
        boolean back = false;
        while (!back) {
            
            try {
                System.out.println("Ingrese el id de el cliente");
                int id = Integer.parseInt(sc.nextLine());
                var customer = store.searchCustomerById(id);
                writerRentals(customer);
                back = true;
            } catch (NumberFormatException e) {
                formatoInvalid();
                return ;
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public void writerRentals(Customer customers){
        if(customers.getRentings().isEmpty()){
            throw new IllegalArgumentException(" - Este cliente no tiene alquileres registrados");
        }

        for (Renting r: customers.getRentings()){
            System.out.println(" - Id de alquiler: " + r.getIdRenting());
            System.out.println(" - Titulo de la pelicula: " + r.getMovie().getTitle());
            System.out.println(" - Fecha de el alquiler: " + r.getStartDate());
            System.out.println(" - Fecha de devolucion: " + r.getReturnLate());
            System.out.println(" - Estado de el alquiler: " + (r.isState() ? "Activo" : "Devuelto"));
            System.out.println(" ------------------------- ");
        }
    }

    public void formatoInvalid (){
        System.out.println("Vuelva a intentarlo, ingresando los datos en el formato correcto");
    }
}