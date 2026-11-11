package clases;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Atencion {
    private Persona persona_atendida;
    private LocalDateTime fecha_Atencion;
    private String descripcion;
    
    public Atencion(Persona persona_atendida,LocalDateTime fecha_Atencion, String descripcion) {
    	this.persona_atendida=persona_atendida;
    	this.fecha_Atencion=fecha_Atencion;
    	this.descripcion=descripcion;
    }
    
    public Persona getPersonaAtendida() { 
    	return persona_atendida; 
    }
    
    public LocalDateTime getFechaAtencion() { 
    	return fecha_Atencion; 
    }
    
    public String getdDescripcion() { 
    	return descripcion; 
    }
    
    public static String pedirDescripcion() {
    	Scanner t = new Scanner(System.in);
    	String a="";
    	do {
    		System.out.print("Ingrese la descripcion de la Atencion realizada: ");
    		a=t.nextLine();

    	} while(a.trim().isEmpty());
    	
    	return a;
    	
    }
}
