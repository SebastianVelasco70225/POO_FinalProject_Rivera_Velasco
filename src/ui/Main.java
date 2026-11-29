package src.ui;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import src.data.*;
import src.domain.*;
import src.domain.StoreMovie.movieFilter;

import java.util.Scanner;
import java.util.List;


public class Main {

    public static StoreMovie store = null;
    public  static Scanner sc = null;
    public static void main(String[] args) {

        try {
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                new ProcessBuilder("cmd", "/c", "chcp 65001 > nul").inheritIO().start().waitFor();
            }
        } catch (Exception ignored) {
        }
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        sc = new Scanner(System.in, StandardCharsets.UTF_8);

        try {
            store = FileManager.loadStore();
            System.out.println("Cargado exitósamente");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al cargar los datos: " + e.getMessage());
        }

        if (store == null) {
            store = new StoreMovie("PeliPlus", "71484", "Parque Caldas", 20000f);
            store.addEmployees(new Employee(1, 18, "Leonardo", "Palermo", "Empleado", store));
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
            case 2: customerAdministrationMenu();
            break;
            case 3: rentalsAdministrationMenu();
            break;
            case 4: suggestionMenu();
            break;
            case 5: reportsMenu(); 
            break;
            case 6: simulateTimeMenu();
            break;
            case 7:try {
                FileManager.saveStore(store);
            } catch (IOException e) {
                System.out.println("Error:" + e.getMessage());
            } 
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


    public static void moviesAdministrationMenu(){
        int option = 0;
        while(option != 10){ 
            
            System.out.println("GESTIÓN DE PELÍCULAS");
            System.out.println();
            System.out.println("1. Registrar nueva película/ejemplar");
            System.out.println("2. Listar catálogo completo");
            System.out.println("3. Buscar por título");
            System.out.println("4. Filtrar por categoría");
            System.out.println("5. Filtrar por disponibilidad");
            System.out.println("6. Buscar película por ID exacto");
            System.out.println("7. Actualizar datos de una película");
            System.out.println("8. Eliminar o desactivar película");
            System.out.println("9. Número de copias de una pelicula");
            System.out.println("10. Volver al menú anterior");

            try{
            option = Integer.parseInt(sc.nextLine());
            switch(option){
                case 1: newMovie();
                break;
                case 2: showCatalog(store.getActiveMovies());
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
                case 9:numberCopies(); 
                break;
                case 10:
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

    public static void newMovie(){
        boolean back = false;
        while (!back) {
            
            try {
            System.out.println("Ingresa los datos de la película");
            System.out.println();
    
            System.out.println("Título (o déjelo vacio para cancelar): ");
            String title = sc.nextLine();
            if (title.isBlank()) {
                return ;
            }
            validarTitulo(title);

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

    public static void showCatalog(List<Movie> movies){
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

    public static void movieSearch(){
        boolean back = false;
        while (!back) {
            
            try { 
            System.out.println("Ingresa el título de la película (o deje en blanco para cancelar)");
            String title= sc.nextLine();
            if (title.isBlank()){
                return ;
            }
            List<Movie> coincidences = store.searchMoviesByTitle(title, StoreMovie.movieFilter.All);
            showCatalog(coincidences);
            back = true;
            } catch (IllegalArgumentException e){
                System.out.println("Error: "+e.getMessage());
            }
        }
    }

    public static void categorySearch(){
            System.out.println("\n Ingresa la categoría que deseas filtrar (o deje en blanco para cancelar)");
            String category = sc.nextLine();
            if (category.isBlank()){
                return ;
            }
        try {
            var allMovie = store.filterCategory(category, StoreMovie.movieFilter.All);
            System.out.println("\n Todas las películas (Disponibles y no disponibles) de la categoría: " + category);
            showCatalog(allMovie);
            
        } catch (IllegalArgumentException e) {
            System.out.println("\nTodas las películas de la categoría " + category + ": Ninguna (" + e.getMessage() + ")");
        }
        try {
            
            var availableMovies = store.filterCategory(category, StoreMovie.movieFilter.Available);
            System.out.println("\n Todas las películas disponibles de la categoría: " + category);
            showCatalog(availableMovies);
        } catch (IllegalArgumentException e) {
            System.out.println("\nPelículas disponibles de la categoría " + category + ": Ninguna");
        }
        try{
            var rentingMovies = store.filterCategory(category, StoreMovie.movieFilter.Renting);
            System.out.println("\n Todas las películas no disponibles de la categoría: " + category);
            showCatalog(rentingMovies);

        } catch(IllegalArgumentException e){
            System.out.println("\nPelículas no disponibles de la categoría " + category + ": Ninguna");
        } 
    }

    public static void availableSearch(){
        try {
            var availableMovies=store.filterAvailable(StoreMovie.movieFilter.Available);
            System.out.println("\n Películas disponibles: ");
            showCatalog(availableMovies);
            
        } catch (IllegalArgumentException e) {
            System.out.println("\n Películas disponibles: Ninguna (" + e.getMessage() + ")");
        }
        try { 
        var availableMovies = store.filterAvailable(StoreMovie.movieFilter.Renting);
        System.out.println(" \n Películas no disponibles en el momento:");
        showCatalog(availableMovies);
        } catch (IllegalArgumentException e){
            System.out.println("\n Películas no disponibles en el momento: Ninguna (" + e.getMessage() + ")");
        }
    }

    public static  void searchMovieById(){
        boolean back = false;
        
        while (!back) {
            try{ 
            System.out.println("\n Ingresa el ID de la película que quieres buscar (o ingrese -1 para cancelar)");
            int id = Integer.parseInt(sc.nextLine());
            if(id == -1){
                return ;
            }
    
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

    public static  void updateMovieData(){
        boolean back = false;
        while (!back) {
            
            try { 
            System.out.println("\n Ingresa el ID de la película que deseas editar (o ingrese -1 para cancelar): ");
            int id = Integer.parseInt(sc.nextLine());
            if(id == -1){
                return ;
            }
            var movie = store.searchMovieById(id);
            if (!movie.isAvailable()){
                throw new IllegalArgumentException("No se puede cambiar el esatdo de una pelicula en renta");
            }
            
    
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

    public static  void deleteMovie(){
        boolean back = false;
        while (!back) {
            try { 
            System.out.println("\n Ingresa el ID de la película a eliminar (o ingrese -1 para cancelar)");
            int id = Integer.parseInt(sc.nextLine());
            if(id == -1){
                return ;
            }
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

    public  static void numberCopies(){
        System.out.println("Nota: El nombre de la pelicula debe estar completo");
        System.out.println("si no usa el buscador parcial y vuelve.");
        System.out.println("Ingrese el titulo de la peLicula (o deje en blanco para volver)");
        try {
            String titleMovie = sc.nextLine();
            if(titleMovie.isBlank()){
                return ;
            }
            validarTitulo(titleMovie);
            var movie = store.searchMovie(titleMovie);
            int numberCopies = store.numberCopies(movie);
    
            System.out.println("El número de copias de la película " + titleMovie + " es " + numberCopies + "\n");
            
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " +e.getMessage());
        }
    }
    
    public static   void customerAdministrationMenu(){
        int option = 0;
        while (option != 7) {
            
                    System.out.println(" \n GESTION DE CLIENTES ");
        System.out.println(" Ingrese una de las opciones ");
        System.out.println(" 1: Registrar cliente ");
        System.out.println(" 2: Lista de clientes (Activos/ Todos) ");
        System.out.println(" 3: Buscar cliente por (id o nombre )");
        System.out.println(" 4: Actualizar datos del cliente ");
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
                case 7:
                    return ;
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

    public static  void newCustomer (){
        boolean back = false;
        while (!back) {
            try {
            System.out.println("Ingresar el id (o ingrese -1 para cancelar)");
            int id = Integer.parseInt(sc.nextLine());
            if(id == -1){
                return ;
            }
                try {
                    store.searchCustomerById(id); throw new IllegalArgumentException("Ya existe un cliente con ese ID"); 
                } catch (IllegalArgumentException e) {
                    if ((e.getMessage().contains("Ya existe"))) throw e;
                }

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

    public  static void showListCustomer(List<Customer> customers){
        try{
        for(Customer c: customers){
            System.out.println("Name: " + c.getName() );
            System.out.println("Id: " + c.getIdentificationNumber());
            System.out.println("Direccion: " + c.getAddress());
            System.out.println("Numero de alquileres: " + c.getRentalsAcount());
            System.out.println(" ----------------------------- \n ");
            }
        } catch (IllegalArgumentException e){
            System.out.println("Error: " + e.getMessage());
        }
    }

    public  static  void listCustomerMenu(){
        
        boolean back = false;
        while (!back) {
            System.out.println("Ingrese una de las opciones: ");
            System.out.println(" 1: Para los clientes activos");
            System.out.println(" 2: Para todos los clientes ");
            System.out.println(" 3: para volver ");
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
                case 3:
                    return;
                default:
                    System.out.println(" Vuelva a intentarlo, ingresando una opcion valida");
                }
            }catch (NumberFormatException e){
                formatoInvalid();
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    public static void searchCustomerMenu(){

        
        boolean back = false;
        while (!back) {
            System.out.println(" Ingrese una de las opciones");
            System.out.println("1: Para buscar por id");
            System.out.println("2: Para buscar por nombre");
            System.out.println("3: Para volver");
            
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
                    case 3:
                        return ;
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

    public static void updateDataCustomer(){
        boolean back = false;
        while (!back) {
            try {
                System.out.println("Ingrese el id de el cliente (o ingrese -1 para regresar)");
                int id = Integer.parseInt(sc.nextLine());
                if (id == -1){
                    return ;
                }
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
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
            
        };
    }   

    public static void deleterCustomer(){
        boolean back = false;
        while (!back) {
            
            try {
                System.out.println("Ingrese el id de el cliente que se va a eliminar (o ingresar -1 para cancelar)");
                int id = Integer.parseInt(sc.nextLine());
                if (id == -1){
                    return ;
                }
                store.deleteCustomer(id);

                System.out.println("Cliente eliminado / desactivado con exito");
                back = true;
    
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void consultRents(){
        boolean back = false;
        while (!back) {
            
            try {
                System.out.println("Ingrese el id de el cliente (o -1 para cancelar)");
                int id = Integer.parseInt(sc.nextLine());
                if (id == -1) {
                    return ;
                }
                var customer = store.searchCustomerById(id);
                writerRentals(customer);
                back = true;
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void writerRentals(Customer customers){
        if(customers.getRentings().isEmpty()){
            throw new IllegalArgumentException(" - Este cliente no tiene alquileres registrados");
        }

        for (Renting r: customers.getRentings()){
            System.out.println(" - Id de alquiler: " + r.getIdRenting());
            System.out.println(" - Titulo de la pelicula: " + r.getMovie().getTitle());
            System.out.println(" - Fecha de el alquiler: " + r.getStartDate());
            System.out.println(" - Fecha de  esperada de devolucion: " + r.getExpectedEndDate());
            System.out.println(" - Estado de el alquiler: " + (r.isState() ? "Activo" : "Devuelto"));
            System.out.println(" ------------------------- ");
        }
    }

    public static  void rentalsAdministrationMenu() {
    boolean back = false;

    while (!back) {
        System.out.println("\n--- ALQUILERES Y DEVOLUCIONES ---");
        System.out.println("1: Registrar nuevo alquiler");
        System.out.println("2: Registrar devolución");
        System.out.println("3: Listar todos los alquileres");
        System.out.println("4: Buscar alquiler (por ID o cliente)");
        System.out.println("5: Filtrar alquileres (activos / devueltos / vencidos)");
        System.out.println("0: Volver al menú principal");

        try {
            int option = Integer.parseInt(sc.nextLine());
                switch (option) {
                case 1 : newRenting();
                break;
                case 2 : returnMovie();
                break;
                case 3 : showListRentals(store.getRentings());
                break;
                case 4 : searchRentingMenu();
                break;
                case 5 : filterRentingMenu();
                break;
                case 0 : back = true;
                break;
                default : System.out.println("Ingrese una opción válida");
                break;
                }
            } catch (NumberFormatException e) {
            System.out.println("Ingrese el dato en el formato correcto");
            }
        }
    }

    public static  void newRenting (){
        boolean back = false;
        while (!back) {
            try {
                System.out.println("Ingrese el id de la pelicula (o ingrese -1 para cancelar)");
                int idMovie = Integer.parseInt(sc.nextLine());
                if (idMovie == -1){
                    return ;
                }
                var movie = store.searchMovieById(idMovie);
    
                System.out.println("Ingrese el id de el cliente");
                int idCustomer = Integer.parseInt(sc.nextLine());
                var customer = store.searchCustomerById(idCustomer);
    
                System.out.println("Ingrese el id de el empleado");
                int idEmployee = Integer.parseInt(sc.nextLine());
                var employee = store.searchEmployeeById(idEmployee);
    
                System.out.println("Ingrese el numero de dias que quiere rentar la pelicula");
                int days = Integer.parseInt(sc.nextLine());
                store.validateNumber(days);
    
                store.createRenting(movie, customer, days, employee);
                back = true;
                System.out.println("Alquiler registrado con exito");
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void returnMovie(){
        boolean back = false;

        while (!back) {
            try {
                System.out.println("Ingrese el id de el alquiler (o ingrese -1 para cancelar)");
                int idRenting = Integer.parseInt(sc.nextLine());
                if (idRenting == -1){
                    return ;
                }
                store.searchRenting(idRenting);
                
                System.out.println("Ingrese el id de el empleado");
                int idEmployee = Integer.parseInt(sc.nextLine());
                var employee = store.searchEmployeeById(idEmployee);

                float lateFee = store.returnRenting(idRenting, employee);
                if (lateFee == 0){
                    System.out.println("No hay multa por entrega con retraso");
                } else {
                    System.out.println("El cliente debe de pagar: " + lateFee + " por entrega con retraso");
                }
                back = true;
                System.out.println("Devolucion registrada con exito");

            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage() );
            }
        }
    }

    public static void showListRentals(List<Renting> rentings){
        if (rentings == null || rentings.isEmpty()) {
        System.out.println("No hay alquileres para mostrar.");
        return;
    }

    for (Renting r : rentings) {
        System.out.println("----------------------------------------");
        System.out.println("ID Alquiler: " + r.getIdRenting());
        System.out.println("Película: " + r.getMovie().getTitle() + " (ID: " + r.getMovie().getId() + ")");
        System.out.println("Cliente: " + r.getCustomer().getName() + " (ID: " + r.getCustomer().getIdentificationNumber() + ")");
        System.out.println("Estado: " + (r.isState() ? "Activo" : "Devuelto"));
        System.out.println("Fecha esperada de devolución: " + r.getExpectedEndDate());
        System.out.println("Fecha real de devolución: " + (r.getActualReturnDate() != null ? r.getActualReturnDate() : "Pendiente"));
        System.out.println("Costo total: $" + r.getTotalCost());
        System.out.println("Devuelto con retraso: " + (r.getReturnLate() ? "Sí" : "No"));
    }
    System.out.println("----------------------------------------");
    }

    public static  void searchRentingMenu(){
        int option = 0 ;
        while (option != 3) {
        System.out.println("\n--- BUSCAR ALQUILER ---");
        System.out.println("1: Buscar por ID de alquiler");
        System.out.println("2: Buscar por nombre del cliente");
        System.out.println("3: Volver");
        try {
            option = Integer.parseInt(sc.nextLine());
            switch (option) {
                case 1: searchRentingByIdUI();
                    
                    break;
                case 2: searchRentingByCustomerUI();

                    break;
                case 3:
                    option = 3;
                    break;
                default:
                    System.out.println("Ingrese una opcion valida");
                    break;
            }
            
        } catch (NumberFormatException e) {
            formatoInvalid();
        }
        }
    }

    public static  void searchRentingByIdUI(){
        boolean back = false;
        while (!back) {
            try {
                System.out.println("Ingrese el id de alquiler (o -1 para cancelar)");
                int idAlquiler = Integer.parseInt(sc.nextLine());
                if (idAlquiler == -1){
                    return ;
                }
                showListRentals(List.of(store.searchRenting(idAlquiler)));
                back = true;
                
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public  static void searchRentingByCustomerUI(){
        boolean back = false;
        while (!back) {
            try {
                System.out.println("Ingrese el nombre completo de el cliente(o deje vacio para cancelar)");
                String name = sc.nextLine();
                if(name.isBlank()){
                    return ;
                }
                showListRentals(store.filterByCustomer(name));
                back = true;
                } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void filterRentingMenu(){
        boolean back = false;

    while (!back) {
        System.out.println("\n--- FILTRAR ALQUILERES ---");
        System.out.println("1: Alquileres activos");
        System.out.println("2: Alquileres devueltos (inactivos)");
        System.out.println("3: Alquileres vencidos (en mora)");
        System.out.println("4: Alquileres devueltos con retraso");
        System.out.println("5: Filtrar por fecha esperada de devolución");
        System.out.println("0: Volver");

        try {
            int option = Integer.parseInt(sc.nextLine());
            switch (option) {
                case 1 :showListRentals(store.filterActiveRentals());
                break;
                case 2 : showListRentals(store.filterInactiveRentals());
                break;
                case 3 : showListRentals(store.filterOverdueRentals());
                break;
                case 4 : showListRentals(store.filterLaterReturn());
                break;
                case 5 : filterRentingByDateUI() ;
                break;
                case 0 : back = true;
                break;
                default : System.out.println("Ingrese una opción válida");
                break;
            }
        } catch (NumberFormatException e) {
            formatoInvalid();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    }

    public static void filterRentingByDateUI() {
    boolean back = false;

    while (!back) {
        try {
            System.out.println("Ingrese la fecha esperada de devolución en formato AAAA-MM-DD (o deje vacío para cancelar):");
            String dateInput = sc.nextLine();
            if (dateInput.isBlank()) {
                return;
            }

            java.time.LocalDate expectedDate = java.time.LocalDate.parse(dateInput.trim());
            showListRentals(store.filterByExpectedReturnDate(expectedDate));
            back = true;

        } catch (java.time.format.DateTimeParseException e) {
            System.out.println("Error: Formato de fecha inválido. Use AAAA-MM-DD (ejemplo: 2026-11-30).");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


    // Metodos para que haga la parte de el modulo 4 Aqui le dejo el espacio 

    public static void suggestionMenu(){
        int option = 0;
        while(option!= 3){ 
            System.out.println("MENÚ DE SUGERENCIAS");
            System.out.println();
            System.out.println("1. Buscar alquileres próximos a devolver.");
            System.out.println("2. Buscar películas con una sola copia disponible en el catálogo.");
            System.out.println("3. Volver.");
            try{
            option = Integer.parseInt(sc.nextLine());
            switch(option){
                case 1: rentingProximeToEnd();
                break;
                case 2: searchMoviesByOneCopy();
                break;
                case 3: 
                System.out.println("Volviendo... ");
                option=3;
                return;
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

    public static void rentingProximeToEnd(){
        try{
            var rentingsEnd=store.searchRentingByEndProximity();
            showListRentals(rentingsEnd);
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    public static void searchMoviesByOneCopy(){
        try{
            var moviesOneCopy=store.moviesWithOneCopie();
            showCatalog(moviesOneCopy);
        } catch (IllegalArgumentException e){
            System.out.println("Error: "+e.getMessage());
        }
    } 

    // Modulo 5 (Reportes y exportacion)
    public static void reportsMenu() {
        boolean back = false;

        while (!back) {
            System.out.println("\n--- REPORTES Y EXPORTACIÓN ---");
            System.out.println("1. Generar reporte financiero");
            System.out.println("2. Generar reporte de inventario");
            System.out.println("3. Generar reporte de alquileres por fecha");
            System.out.println("4. Generar reporte de devoluciones por fecha");
            System.out.println("5. Generar reporte general (nota manual)");
            System.out.println("6. Exportas archivos a CSV");
            System.out.println("7. Ver historial de reportes generados ");
            System.out.println("0. Volver al menú principal");

            try {
                int option = Integer.parseInt(sc.nextLine());
                if (option == 0) {
                    return;
                }
                if (option == 7) {
                    showReports(store.getReports());
                    continue;
                }
                if (option < 1 || option > 7){
                    System.out.println("Opcion invalida");
                    continue;
                }
                System.out.println("Ingrese el ID del empleado que genera el reporte (o -1 para cancelar):");
                int idEmployee = Integer.parseInt(sc.nextLine());
                if (idEmployee == -1) return;
                Employee employee = store.searchEmployeeById(idEmployee);

                switch (option) {
                    case 1 : store.createReport(StoreMovie.typeReport.Financial, employee);
                    break;
                    case 2 : store.createReport(StoreMovie.typeReport.Inventory, employee);
                    break;
                    case 3 : {
                        LocalDate[] dates = askDateRange();
                        if (dates == null) continue;
                        store.createReport(StoreMovie.typeReport.Rentals, employee, dates[0], dates[1]);
                    }
                    break;
                    case 4 :{
                        LocalDate[] dates = askDateRange();
                        if (dates == null) continue;
                        store.createReport(StoreMovie.typeReport.Returns, employee, dates[0], dates[1]);
                    }
                    break;
                    case 5 : {
                        System.out.println("Ingrese el contenido del reporte general:");
                        String content = sc.nextLine();
                        store.createReport(StoreMovie.typeReport.General, employee, content);
                    }
                    break;
                    case 6:exportCsvMenu();
                        break;
                    default : {
                        System.out.println("Opción inválida");
                        continue;
                    }
                }

                // Imprime el reporte recién generado
                if(option >= 1 || option < 6){
                    Report lastReport = store.getReports().get(store.getReports().size() - 1);
                    showReports(List.of(lastReport));
                }

            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static LocalDate[] askDateRange() {
        int currentYear = store.getCurrentDate().getYear();
        LocalDate hoy = store.getCurrentDate();
        while (true) {
            try {
                System.out.println("Ingrese la fecha de inicio (AAAA-MM-DD) o deje vacío para cancelar:");
                String startStr = sc.nextLine();
                if (startStr.isBlank()) return null;

                System.out.println("Ingrese la fecha de fin (AAAA-MM-DD):");
                String endStr = sc.nextLine();

                LocalDate start = LocalDate.parse(startStr);
                LocalDate end = LocalDate.parse(endStr);

                if (start.getYear() != currentYear || end.getYear() != currentYear){
                    throw new IllegalArgumentException("Las fechas ingresadas no pueden salirse de el año actual ( " +currentYear +")"  );
                }
                
                if(start.equals(end)){
                    throw new IllegalArgumentException("Las fechas no pueden ser iguales");
                }

                if(start.isAfter(hoy) || end.isAfter(hoy)){
                    throw new IllegalArgumentException("Las fechas no pueden pasarse de el dia de hoy (" + hoy +")");
                }

                if (start.isAfter(end)){
                    throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio");
                }
                return new LocalDate[]{start , end};
            } catch (java.time.format.DateTimeParseException e) {
                System.out.println("Error: Formato de fecha inválido. Use AAAA-MM-DD.");
            } catch (IllegalArgumentException e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    public static void showReports(List<Report> reports) {
        if (reports == null || reports.isEmpty()) {
            System.out.println("No hay reportes registrados.");
            return;
        }
        
        for (Report r : reports) {
            String employee = (r.getEmployee()!= null) ? r.getEmployee().getName() : "Sin responsable";
            System.out.println("========================================");
            System.out.println("ID Reporte: " + r.getId() + " | Tipo: " + r.getType());
            System.out.println("Título: " + r.getTitle());
            System.out.println("Fecha: " + r.getIsDate() + " | Generado por: " + employee);
            System.out.println("----------------------------------------");
            System.out.println(r.getContent());
            System.out.println("========================================");
        }
    }

    public  static void exportCsvMenu(){
        boolean back = false;
        while (!back) {
            System.out.println("Ingrese una de las opciones");
            System.out.println("1. Para exportar los datos de las películas");
            System.out.println("2. Para exportar los datos de los reportes");
            System.out.println("3. Para exportar los datos de los alquileres");
            System.out.println("4. Para exportar los datos de los clientes");
            System.out.println("5. Para volver");
            try {
                String fileName;
                int option = Integer.parseInt(sc.nextLine());
                switch (option) {
                    case 1:
                        fileName = "Datos de pelicula.csv";
                        CsvExport.exportsMovies(store.getMovies(), fileName);
                        back = true;
                        break;
                    case 2:
                        fileName = "Datos de reportes.csv";
                        CsvExport.exportReport(store.getReports(), fileName);
                        back = true;
                        break;
                    case 3:
                        fileName = "Datos de alquileres.csv";
                        CsvExport.exportRenting(store.getRentings(), fileName);
                        back = true;
                        break;
                    case 4: 
                        fileName = "Datos de clientes.csv";
                        CsvExport.exportCustomers(store.getCustomers(), fileName);
                        back = true;
                        break;
                    case 5:
                        return;
                    default:
                        System.out.println("Ingrese una opcion valida");
                        break;
                }
            } catch (NumberFormatException e) {
                formatoInvalid();
            } catch (IOException e){
                System.out.println("Error: " + e.getMessage());
            }
            
        }
    }

    public static void simulateTimeMenu() {
    boolean back = false;

    while (!back) {
        System.out.println("\n--- SIMULAR PASO DEL TIEMPO ---");
        System.out.println("Fecha actual del sistema: " + store.getCurrentDate());
        System.out.println("1. Avanzar 1 día");
        System.out.println("2. Avanzar una cantidad específica de días");
        System.out.println("0. Volver");

        try {
            int option = Integer.parseInt(sc.nextLine());
            switch (option) {
                case 1:
                    store.advanceDays(1);
                    System.out.println("Nueva fecha actual: " + store.getCurrentDate());
                    back = true;
                    break;
                case 2:
                    System.out.println("Ingrese cuántos días desea avanzar:");
                    int days = Integer.parseInt(sc.nextLine());
                    store.advanceDays(days);
                    System.out.println("Nueva fecha actual: " + store.getCurrentDate());
                    back = true;
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción inválida");
                    break;
            }
        } catch (NumberFormatException e) {
            formatoInvalid();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


    public static  void formatoInvalid (){
        System.out.println("Vuelva a intentarlo, ingresando los datos en el formato correcto");
    }

    public static void validarTitulo(String titulo) {

    if (titulo == null || titulo.trim().isEmpty()) {
        throw new IllegalArgumentException("El título no puede estar vacío.");
    }

    if (titulo.trim().matches("\\d+")) {
        throw new IllegalArgumentException("El título no puede contener únicamente números.");
    }
}
}