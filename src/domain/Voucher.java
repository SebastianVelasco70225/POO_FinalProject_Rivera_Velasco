package src.domain;
import java.io.Serializable;
import java.time.LocalDate;

public class Voucher implements Serializable{

    private static final long serialVersionUID = 1L;

    // Atributes
    private int id;
    private Renting renting;
    private float totalAmount;
    private Employee employee;
    private LocalDate isDate;

    // Constructor
    public Voucher(int id, Renting renting, float totalAmount, Employee employee, LocalDate isDate ){
        if (id <= 0) {
        throw new IllegalArgumentException("El ID del comprobante debe ser mayor que cero");
    }
    if (renting == null) {
        throw new IllegalArgumentException("El alquiler no puede ser nulo");
    }
    if (totalAmount <= 0) {
        throw new IllegalArgumentException("El importe debe ser mayor que cero");
    }
    if (isDate == null) {
        throw new IllegalArgumentException("La fecha no puede ser nula");
    }
        this.id = id;
        this.renting = renting;
        this.totalAmount = totalAmount;
        setEmployee(employee);
        this.isDate = isDate;
    }

    // Getters and Setters
    public int getId() {
        return this.id;
    }

    public Renting getRenting() {
        return this.renting;
    }

    public float getTotalAmount() {
        return this.totalAmount;
    }

    public Employee getEmployee() {
        return employee;
    }

    public LocalDate getIsDate() {
        return isDate;
    }

    public void setEmployee(Employee employee) {

        if (employee == null) {
            throw new IllegalArgumentException("Error el empleado no ha sido cargado");
        }
        this.employee = employee;
    }
    
}