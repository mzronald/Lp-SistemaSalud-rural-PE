package clases;
import java.util.Scanner;
public class Persona {
	private String nombre;
	private String documento_dni;
	private int codigo;
	private static Scanner t=new Scanner(System.in);
	
	public Persona(int codigo,String nombre, String documento_dni) {
		this.nombre=nombre;
		this.documento_dni=documento_dni;
		this.codigo=codigo;
	}
	
	public String getNombre() {
		return nombre;
	}
	
	public void setNombre(String nombre) {
		if(nombre.trim().isEmpty()) {
			System.out.println("Este campo no puede estar vacio");
	
		}else {
			this.nombre=nombre;
		}
		
	}
    public String getDocumentoDni() {
        return documento_dni;
    }

    public void setDocumentoDni(String documento_dni) {    
		if(documento_dni.trim().isEmpty()) {
			System.out.println("Este campo no puede estar vacio");
	
		}else {
			this.documento_dni = documento_dni;
		}

    }    
    
    public static String pedirNombre() {
    	System.out.print("Ingrese su nombre completo: ");
    	String nombre=t.nextLine();
    	
		while(nombre.trim().isEmpty()) {
			System.out.println("Este campo no puede estar vacio");
	    	System.out.print("Ingrese su nombre completo: ");
	    	nombre=t.nextLine();
		}
		return nombre;
    }
    
    
    public int getCodigo() {
    	return codigo;
    }
    
    public void setCodigo(int codigo) {
    	this.codigo=codigo;
    }
    
    
    public static String pedirDni() {
    	String dni= "";
    	boolean esValido = false;
    	
    	while(!esValido) {
    		
	    	System.out.print("Ingrese su DNI (8 dígitos): ");
	    	dni= t.nextLine().trim();
	    	
	    	if (dni.length()!=8) {
	    		System.out.println("Error: El DNI debe tener exactamente 8 dígitos.");
	            continue;
	    	}
	    	
	    	try {
	            Integer.parseInt(dni);
	            esValido = true;
	            
	        } catch (NumberFormatException e) {
	            System.out.println("Error: El DNI solo puede contener números (sin letras ni espacios).");
	        }
    	}
        return dni;
    } 
    
    public static int pedirCodigo() {
        int codigo = 0;
        boolean esValido = false;
        
        while (!esValido) {
            System.out.print("Ingrese el Codigo del paciente: ");
            String entrada = t.nextLine().trim();
            
            if (entrada.isEmpty()) {
                continue;
            }
            
            try {
                codigo = Integer.parseInt(entrada);
                esValido = true;
            } catch (NumberFormatException e) {
                System.out.println("Error: El código debe ser un número entero válido.");
            }
        }
        return codigo;
    }

}
