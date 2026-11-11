package clases;
import java.time.LocalDateTime;
import java.util.Scanner;
import static clases.Persona.pedirNombre;
import static clases.Persona.pedirDni;
import static clases.Persona.pedirCodigo;
import static clases.Cita.pedirFecha;
import static clases.Atencion.pedirDescripcion;

public class Principal {
	
	public static void main(String[] args) {
		
		int op;
		int codigo;
		String DNI;
		Scanner t=new Scanner(System.in);
		String nombre;
		Persona paciente;
		String regis;
		int totalPacientes;
		int cant_citas;
		int cant_citas_atendidas;
		int cant_atenciones;
		LocalDateTime fechaUsuario;
		LocalDateTime ahora = LocalDateTime.now();
		Paciente sistema = new Paciente();
		
		do {
			
			System.out.println("\n====================================");
			System.out.println("	BIENVENIDO AL SISTEMA       ");
			System.out.println("====================================");
			System.out.println("1. Registrar Paciente");
			System.out.println("2. Buscar Paciente");
			System.out.println("3. Programar cita");
			System.out.println("4. Registrar atención");
			System.out.println("5. Reportes");		
			System.out.println("6. Ver lista de pacientes");
			System.out.println("7. Ver lista de Citas");
			System.out.println("8. Ver lista de Atenciones");
			System.out.println("9. Salir");

			System.out.print("Elija una opcion: ");
			
			op=t.nextInt();
			t.nextLine();
			
			switch(op) {
				case 1:
					do {
						codigo=pedirCodigo();
						nombre=pedirNombre();
						DNI=pedirDni();
						 
						paciente = new Persona(codigo,nombre, DNI);
						System.out.println("\n ¡Paciente registrado con éxito!");
						 
						sistema.agregarPaciente(paciente);
						
						System.out.print("Desea registrar otro paciente?: ");
						regis=t.nextLine();
						 
					}while(!regis.equalsIgnoreCase("no"));
					break;
					
				case 2:
					codigo=pedirCodigo();
					Persona encontrado = sistema.buscar(codigo);
					if (encontrado!=null) {
						System.out.println("\n ¡Paciente encontrado!");
				        System.out.println("Nombre: " + encontrado.getNombre());
				        System.out.println("DNI: " + encontrado.getDocumentoDni());
				        System.out.println("Código: " + encontrado.getCodigo());
					}else {
						System.out.println("No se encontro al paciente");
					}
					break;
					
				case 3:
					do {
						System.out.println("\n--- RESERVAR CITA ---");
						codigo = pedirCodigo();
						Persona pacienteExistente = sistema.buscar(codigo);
						
						if (pacienteExistente != null) {
							fechaUsuario = pedirFecha();
							ahora = LocalDateTime.now(); 
							
							sistema.agregarCitas(pacienteExistente, fechaUsuario, ahora);
						} else {
							System.out.println("Error: El paciente con código " + codigo + " no está registrado.");
							System.out.println("Primero debe registrarlo en la opción 1.");
						}
						
						System.out.print("¿Desea registrar otra cita? (si/no): ");
						regis = t.nextLine().trim();
						
					} while(!regis.equalsIgnoreCase("no"));
					break;
				
				case 4:
					do {
						System.out.println("\n--- REGISTRAR ATENCION ---");
						codigo = pedirCodigo();
						Persona pacienteExistente = sistema.buscar(codigo);
						
						if (pacienteExistente != null) {
							fechaUsuario = pedirFecha();
							String a=pedirDescripcion();
							sistema.agregarAtencion(pacienteExistente, fechaUsuario, a);
							
						}else {
							System.out.println("Error: El paciente con código " + codigo + " no está registrado.");
							System.out.println("Primero debe registrarlo en la opción 1.");
						}
						
						System.out.print("¿Desea registrar otra atencion? (si/no): ");
						regis = t.nextLine().trim();
						
					}while(!regis.equalsIgnoreCase("no"));
					break;
					
				case 5:
					sistema.generarReporte();
					break;
					
				case 6:
					sistema.mostrarPacientes();
					break;
					
				case 7:
					 sistema.mostrarCitas();
					break;
					
				case 8:
					sistema.mostrarAtencion();
					break;
					
				case 9:
					System.out.println("Vuelva Pronto");
					break;
					
				default:
					System.out.println("Opción no válida.");
					break;
			}
		}while(op!=9);
		t.close();
	}
}
