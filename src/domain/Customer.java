package src.domain;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Customer extends Person implements Serializable{

    private static final long serialVersionUID = 1L;
    
    // Atributes
    private List<Renting> rentings;
    private boolean active;

    // Constructor for adding a Customer without renting
    public Customer(int id,int age, String name, String adress){
        super(id,age,name,adress);
        this.active = true;
        this.rentings = new ArrayList<>();
    }
    
    // Getters and Setters
    public List<Renting> getRentings() {
        return rentings;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getRentalsAcount(){
        return this.rentings.size();
    }
}
