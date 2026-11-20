# Lp-SistemaSalud-rural-PE

## 1. Descripción del Proyecto
En los puestos de salud rurales de nivel I-1 e I-2 (como el caso de estudio ficticio ubicado en Chetilla, Cajamarca), el registro manual en papel genera retrasos, duplicidad y pérdida de información. *Lp-SistemaSalud-Rural-PE* digitaliza y agiliza tres procesos administrativos fundamentales:
* *RF01 y RF02:* Registro y consulta rápida de pacientes (evitando duplicados).
* *RF03:* Gestión y programación de citas médicas.
* *RF04 y RF05:* Registro de atenciones y generación de reportes de seguimiento.
* *RF06:* Validación estricta de campos obligatorios y formatos de fecha.

---

## 2. Integrantes y Roles del Equipo
El proyecto es desarrollado por el siguiente equipo de trabajo:

| Rol Asignado | Integrante | Responsabilidades Principales |
| :--- | :--- | :--- |
| *Líder de Proyecto / Analista* | Malca Moreno Patrick Josseph | Coordinación general, requerimientos y trazabilidad con la Ley N.° 29733. |
| *Arquitecto de Datos / Funcional* | Chacon Rojas Alyer Luiz | Estructura de colecciones y funciones de orden superior (map, filter, reduce). |
| *Diseñador de Clases (UML)* | Guadalupe Cusquipoma Jhohan Antoni | Modelado de entidades (Paciente, Cita, Atencion) y patrones de diseño. |
| *Integrador / Control de Versiones / QA* | Ronald Alfredo Moreno Zavaleta | Gestión de GitHub, integración continua y verificación de criterios de éxito (CE01-CE03). |
| *Programador de Lógica (POO)* | Méndez Florián Anderson Elisban | Codificación del núcleo orientado a objetos en Java. |
| *Programador de Validación y Seguridad* | Ponce Gutierrez Darwin Yefry | Validaciones (RF06), manejo de excepciones y protección de datos sin texto plano. |

---

## 3. Tecnologías y Restricciones Técnicas
* *Lenguaje:* Java 21 (OpenJDK).
* *IDE recomendado:* Eclipse IDE (también puede abrirse en otros IDE compatibles).
* *Entorno de Desarrollo:* Visual Studio Code.
* *Paradigmas:* Programación Orientada a Objetos (POO) como base y Programación Funcional para consultas y reportes.
* *Seguridad y Normativa:* Para la identificación por DNI se utiliza una huella HMAC-SHA256 con una clave externa configurada mediante variable de entorno. El DNI original no se conserva en el objeto Paciente; solo se mantiene la huella y una versión enmascarada para mostrarla. El proyecto utiliza datos ficticios y esta medida no equivale a cifrar una base de datos ni acredita por sí sola el cumplimiento integral de la Ley N.° 29733.

---

## 4. Criterios de Éxito del Módulo (QA)
El sistema se validará mediante las pruebas de integración a cargo del área de QA:
* *CE01:* Registro correcto y búsqueda de al menos 20 pacientes ficticios sin duplicar identificadores.
* *CE02:* Programación y consulta de al menos 10 citas médicas verificando estados y fechas.
* *CE03:* Generación de un reporte resumen que contabilice correctamente un conjunto de prueba de al menos 10 atenciones.

---

## 5. Instrucciones de Configuración y Uso
1. *Clonar el repositorio:*
   ```bash
   https://github.com/mzronald/Lp-SistemaSalud-rural-PE.git

2. *Cada integrante trabaja sobre su propia rama*
Antes de Escribir código o hacer cualquier cambio deberan crear una rama propia para no comprometer "main", posteriormente guardar cambios y subir la rama a Github

3. *Solicitar integración o pull request*
Al subir los cambios a GitHub aparecerá la opción de "pull request", quien subió los cambios debe solicitarla para que el encargado de integración y QA pueda revisarlo antes de fusionarlo con main


## 6. Configuración de la clave HMAC-SHA256

La aplicación necesita una clave secreta externa para generar y comparar las huellas de DNI. No se incluye una clave dentro del código ni del repositorio. Genere una clave aleatoria de al menos 32 bytes y guárdela de forma privada.

### Windows PowerShell (sesión actual)

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
$env:SISTEMA_RURAL_HMAC_KEY = [Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Mantenga esa misma variable configurada mientras ejecuta la aplicación. Si cierra la terminal, deberá volver a cargar la misma clave secreta; no genere una nueva si necesita conservar los datos de una misma ejecución o futura persistencia.

### Linux (sesión actual)

```bash
export SISTEMA_RURAL_HMAC_KEY="$(openssl rand -base64 32)"
```

### ¿Dónde se aplica?

- `seguridad/ProteccionDni.java`: método `generarHmac()` aplica HMAC-SHA256 y `coincidenHuellas()` compara dos huellas de forma resistente a diferencias de tiempo. La clave se lee desde `SISTEMA_RURAL_HMAC_KEY`.
- `clases/Paciente.java`: `setDni()` genera y conserva la huella y el DNI enmascarado; no guarda el DNI original.
- `servicios/GestorSalud.java`: `buscarPacientePorDni()` genera la huella del DNI ingresado y la compara con la huella del paciente. `registrarPaciente()` también comprueba duplicados usando las huellas.

**Importante:** HMAC es un mecanismo de autenticación/huella con clave, no cifrado reversible. Si en el futuro se necesita recuperar el DNI original, deberá diseñarse un mecanismo de cifrado separado y una gestión segura de claves.


## 7. Ejecución en Eclipse con Java 21

1. Descomprima el proyecto manteniendo la carpeta `Lp-SistemaSalud-rural-PE`.
2. En Eclipse, seleccione **File > Import > Existing Projects into Workspace**.
3. Seleccione la carpeta del proyecto y finalice la importación.
4. Configure el JDK 21 en **Project > Properties > Java Build Path** y compruebe que el nivel del compilador sea 21.
5. Configure primero la variable `SISTEMA_RURAL_HMAC_KEY` siguiendo el apartado anterior.
6. Ejecute `src/clases/Principal.java` como **Java Application**.

La aplicación mantiene los registros en memoria: al cerrarla, los datos de prueba se pierden.
