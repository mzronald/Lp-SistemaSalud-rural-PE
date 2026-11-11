package clases;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Cita {
    private Persona paciente;
    private LocalDateTime fecha;
    private LocalDateTime fechaHoy;

    public Cita(Persona paciente, LocalDateTime fecha, LocalDateTime fechaHoy) {
        this.paciente = paciente;
        this.fecha = fecha;
        this.fechaHoy = fechaHoy;
    }


    public Persona getPaciente() { 
    	return paciente; 
    }
    
    public LocalDateTime getFecha() { 
    	return fecha; 
    }


    public static LocalDateTime pedirFecha() {
    	Scanner t = new Scanner(System.in);
    	String patron = "dd/MM/uuuu HH:mm";
    	
    	DateTimeFormatter formateador = DateTimeFormatter.ofPattern(patron).withResolverStyle(ResolverStyle.STRICT);
        LocalDateTime fechaUsuario = null;
        boolean esValida = false;

        while (!esValida) {
            System.out.print("Por favor, introduce la fecha y hora en formato (" + patron+") ");
            String entrada = t.nextLine().trim();
            if (entrada.isEmpty()) {
                continue; 
            }
            try {
                fechaUsuario = LocalDateTime.parse(entrada, formateador);
                
                if (fechaUsuario.isBefore(LocalDateTime.now())) {
                    System.out.println(" Error: No puedes registrar una fecha/hora que ya pasó.");
                    
                } else {
                    esValida = true; 
                    
                }
                
            } catch (DateTimeParseException e) {
                System.out.println(" Error: Formato incorrecto o fecha/hora inválida. Inténtalo de nuevo.");
            }
        }
        return fechaUsuario;
    }
    public LocalDateTime getFechaHoy() {
    	return fechaHoy;
    }
}