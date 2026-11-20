PROYECTO: Sistema de Gestión de Salud - Java Swing
Java: 21
IDE: Visual Studio Code/Eclipse/IntelliJ IDEA

FUNCIONALIDADES
1. Pacientes: registrar, buscar por código o DNI, mostrar registros.
2. Citas: programar, listar y actualizar estado.
3. Atenciones: registrar y consultar.
4. Reportes: conteos y promedio de edad.
5. Validaciones: campos obligatorios, DNI de 8 dígitos, edad y fechas.

SEGURIDAD DEL DNI
- El DNI se valida al registrarlo y se transforma en una huella HMAC-SHA256.
- La clase seguridad.ProteccionDni genera y compara las huellas.
- La clase clases.Paciente conserva la huella y el DNI enmascarado, no el DNI original.
- La clave se configura mediante la variable de entorno SISTEMA_RURAL_HMAC_KEY.
- Consulte README.md para generar y configurar una clave de al menos 32 bytes.
- HMAC no es cifrado reversible ni cifra una base de datos.

IMPORTANTE
- Los datos se guardan en memoria y se pierden al cerrar la aplicación.
- Utiliza únicamente datos ficticios. No introducir datos reales.
- El sistema no realiza diagnósticos ni se conecta al MINSA.
