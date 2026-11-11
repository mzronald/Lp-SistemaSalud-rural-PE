package clases;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Paciente {
	private ArrayList<Persona>Pacientes;
	private ArrayList<Cita> Citas;
	private ArrayList<Atencion> Atenciones;
	
	public Paciente() {
		this.Pacientes = new ArrayList<>(); 
		this.Citas = new ArrayList<>();
	    this.Atenciones = new ArrayList<>();
	}
	
    public void agregarPaciente(Persona nuevoPaciente) {
        this.Pacientes.add(nuevoPaciente);
    }
    
    public void mostrarPacientes() {
    
        if (this.Pacientes.isEmpty()) {
            System.out.println("No hay pacientes registrados.");
            return;
        }

        System.out.println("\\n--- LISTA DE PACIENTES ---");
        for (Persona p : this.Pacientes) {
  
            System.out.println("Codigo: "+p.getCodigo()+"| Nombre: " + p.getNombre() + " | DNI: " + p.getDocumentoDni());
        }
    }
    
    public void mostrarCitas() {
        
        if (this.Citas.isEmpty()) {
            System.out.println("No hay citas registrados.");
            return;
        }

        System.out.println("--- LISTA DE CITAS ---");
        
        java.time.format.DateTimeFormatter formateador = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
        
        for (Cita c : this.Citas) {
        	Persona p = c.getPaciente(); 
        	String fechaAtencion = c.getFecha().format(formateador);
        	 String fechaRegistro = c.getFechaHoy().format(formateador);
        	 
            System.out.println("Fecha/Hora de la Cita: " + fechaAtencion + " | Código: " + p.getCodigo() + " | Paciente: " + p.getNombre() + 
            		" | DNI: " + p.getDocumentoDni() +" |  Fecha de Creacion: "+ fechaRegistro);
        }
    }
    
    public Persona buscar(int codigoBuscar) {
        for (Persona p : this.Pacientes) {
             
            if (p.getCodigo()==codigoBuscar) { 
                return p; 
            }
        }
        return null; 
    }
    
    public void agregarCitas(Persona cita_paciente, LocalDateTime fecha, LocalDateTime fecha_hoy) {
        Cita nuevaCita = new Cita(cita_paciente, fecha, fecha_hoy);
        this.Citas.add(nuevaCita);
        System.out.println("Cita agregada con éxito.");
    }
    
    public void agregarAtencion(Persona perso_Atencion, LocalDateTime fecha, String Desc) {
    	Atencion nuevaAtencion= new Atencion(perso_Atencion,fecha,Desc);
    	this.Atenciones.add(nuevaAtencion);
    	System.out.println("Atención agregada con éxito.");
    }
    
    public void mostrarAtencion() {
    	if(this.Atenciones.isEmpty()) {
    		System.out.println("No hay Atenciones registradas");
    		return;
    	}
    	
    	System.out.println("--- LISTA DE ATENCIONES ---");
    	
    	java.time.format.DateTimeFormatter formateador = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");
    	
    	for(Atencion i: this.Atenciones) {
    		Persona person =i.getPersonaAtendida();
    		String fechaAtencion = i.getFechaAtencion().format(formateador);
    		String descrip = i.getdDescripcion();
    		
            System.out.println("Fecha/Hora de la Atencion: " + fechaAtencion + " | Código: " + person.getCodigo() + " | Paciente: " + person.getNombre() + 
            		" | DNI: " + person.getDocumentoDni() +" |  Descripcion: "+ descrip);
    	}
    }
    
    public void generarReporte() {

    	    System.out.println("\n========== REPORTE GENERAL ==========");
    	    System.out.println("Total de pacientes registrados: " + Pacientes.size());
    	    System.out.println("Total de citas : " + Citas.size());
    	    System.out.println("Total de Atenciones: " + Atenciones.size());
    	    System.out.println("=====================================");
    }
}
