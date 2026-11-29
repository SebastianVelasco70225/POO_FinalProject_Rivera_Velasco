package src.data;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import src.domain.*;

public class CsvExport {

    private static final String EXPORT_FOLDER = "src/data/exports/";

    private static BufferedWriter createWriter(String fileName) throws IOException {
        if (!fileName.toLowerCase().endsWith(".csv")) {
            fileName += ".csv";
        }
        File file = new File(EXPORT_FOLDER + fileName);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8));
        writer.write('\uFEFF');
        return writer;
    }

    private static String clean(String text) {
        if (text == null) return "N/A";
        return text.replace("\r", "").replace("\n", " | ").replace(";", ",");
    }

    public static void exportsMovies(List<Movie> movies, String fileName) throws IOException {
        try (BufferedWriter writer = createWriter(fileName)) {
            writer.write("ID;Titulo;Pegi;Release;Categoria;Disponible;Activa");
            writer.newLine();

            for (Movie m : movies) {
                writer.write(
                    m.getId() + ";" +
                    clean(m.getTitle()) + ";" +
                    m.getPegi() + ";" +
                    m.getRelease() + ";" +
                    clean(String.valueOf(m.getCategory())) + ";" +
                    m.isAvailable() + ";" +
                    m.isActive()
                );
                writer.newLine();
            }
        }
    }

    public static void exportReport(List<Report> reports, String fileName) throws IOException {
        try (BufferedWriter writer = createWriter(fileName)) {
            writer.write("ID;Titulo;Tipo;Fecha;Empleado;Contenido");
            writer.newLine();

            for (Report r : reports) {
                String employeeName = (r.getEmployee() != null) ? clean(r.getEmployee().getName()) : "N/A";

                writer.write(
                    r.getId() + ";" +
                    clean(r.getTitle()) + ";" +
                    clean(String.valueOf(r.getType())) + ";" +
                    r.getIsDate() + ";" +
                    employeeName + ";" +
                    clean(r.getContent())
                );
                writer.newLine();
            }
        }
    }

    public static void exportRenting(List<Renting> rentings, String fileName) throws IOException {
        try (BufferedWriter writer = createWriter(fileName)) {
            writer.write("ID;Cliente;Pelicula;Dias;CostoTotal;FechaInicio;FechaPrevista;FechaDevolucion;Estado;DevolucionTarde");
            writer.newLine();

            for (Renting r : rentings) {
                String customerName = (r.getCustomer() != null) ? clean(r.getCustomer().getName()) : "N/A";
                String movieTitle = (r.getMovie() != null) ? clean(r.getMovie().getTitle()) : "N/A";
                String returnDate = (r.getActualReturnDate() != null) ? r.getActualReturnDate().toString() : "Pendiente";
                String status = r.isState() ? "Activo" : "Devuelto";
                String late = r.getReturnLate() ? "Si" : "No";

                writer.write(
                    r.getIdRenting() + ";" +
                    customerName + ";" +
                    movieTitle + ";" +
                    r.getRentalDays() + ";" +
                    r.getTotalCost() + ";" +
                    r.getStartDate() + ";" +
                    r.getExpectedEndDate() + ";" +
                    returnDate + ";" +
                    status + ";" +
                    late
                );
                writer.newLine();
            }
        }
    }

    public static void exportCustomers(List<Customer> customers, String fileName) throws IOException {
        try (BufferedWriter writer = createWriter(fileName)) {
            writer.write("ID;Nombre;Edad;Direccion;Estado;CantidadAlquileres");
            writer.newLine();

            for (Customer c : customers) {
                String status = c.isActive() ? "Activo" : "Inactivo";
                int totalRentings = (c.getRentings() != null) ? c.getRentings().size() : 0;

                writer.write(
                    c.getIdentificationNumber() + ";" +
                    clean(c.getName()) + ";" +
                    c.getAge() + ";" +
                    clean(c.getAddress()) + ";" +
                    status + ";" +
                    totalRentings
                );
                writer.newLine();
            }
        }
    }
}