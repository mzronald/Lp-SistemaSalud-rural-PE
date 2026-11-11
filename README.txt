PROYECTO: Sistema de Gestión de Salud - Java Swing
Java: 21
IDE: Eclipse
Proyecto: Proyecto_Salud_Java21

FUNCIONALIDADES
1. Pacientes: registrar, buscar por código o DNI, mostrar registros.
2. Citas: programar, listar y actualizar estado.
3. Atenciones: registrar y consultar.
4. Reportes: conteos y promedio de edad.
5. Validaciones: campos obligatorios, DNI de 8 dígitos, edad y fechas.

IMPORTAR EN ECLIPSE
1. Descomprime Proyecto_Salud_Java21_Swing.zip.
2. En Eclipse: File > Import > Existing Projects into Workspace.
3. Selecciona la carpeta Proyecto_Salud_Java21.
4. Configura JDK 21 en Project > Properties > Java Build Path.
5. Ejecuta src/clases/Principal.java (Run As > Java Application).

NOTAS
- Los datos se guardan en memoria y se pierden al cerrar la aplicación.
- Utiliza únicamente datos ficticios. No introducir datos reales.
- El DNI se enmascara en la tabla, pero todavía no se cifra físicamente.
- El sistema no realiza diagnósticos ni se conecta al MINSA.
- El almacenamiento cifrado y el patrón Repository serán etapas siguientes.
