package src.domain;
import java.io.Serializable;

public class Movie implements Serializable {

    private static final long serialVersionUID = 1L;

    // Atribute
    private String title;
    private int pegi;
    private int release;
    private boolean available;
    private String category;
    private StoreMovie movieStore; 
    private int id;
    private boolean active;

    // Constructor
    public Movie (String title, int pegi,int release, String category, StoreMovie movieStore){
        setMovieStore(movieStore);
        setAvailable(true);
        setTitle(title);
        setPegi(pegi);
        setRelease(release);
        setCategory(category);
        this.active = true;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if(title==null||title.isBlank()){
            throw new IllegalArgumentException("El título no puede ser vacío");
        }
        this.title = title;
    }

    public int getPegi() {
        return pegi;
    }

    public void setPegi(int pegi) {
        if(pegi<3||pegi>18){
            throw new IllegalArgumentException("Pegi inexistente");
        }
        this.pegi = pegi;
    }
    
    public int getRelease() {
        return release;
    }

    public void setRelease(int release) {
    int currentYear = this.movieStore.getCurrentDate().getYear(); 
    if (release < 1888 || release > currentYear) {
        throw new IllegalArgumentException("Año de película inválido");
    }
    this.release = release;
}
    

    public StoreMovie getMovieStore() {
        return movieStore;
    }

    public void setMovieStore(StoreMovie movieStore) {
        if (movieStore == null){
            throw new IllegalArgumentException("La tienda es invalida");
        }
        this.movieStore = movieStore;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category == null || category.isBlank()){
        throw new IllegalArgumentException("Ingrese un formato valido");
        }
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if(id <= 0){
            throw new IllegalArgumentException("ID incorrecto");
        }
        this.id = id;
    }
    
    public boolean isActive() {
        return active;
    }

    // Methods

    // Method for switching from active to inactive
    public void switchActive() {
        this.active = !(active);
    }
    
}
