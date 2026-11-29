# Lp-SistemaSalud-rural-PE

## Sistema administrativo para un puesto de salud rural

### 1. Presentación del proyecto

El proyecto **Lp-SistemaSalud-rural-PE** consiste en el desarrollo de
una aplicación de escritorio con interfaz gráfica, construida en Java
Swing, destinada a apoyar la gestión administrativa de un puesto de
salud rural ficticio de nivel I-1 o I-2. Como referencia académica se
considera un establecimiento ubicado en Chetilla, Cajamarca.

En este tipo de establecimientos, el manejo manual de la información
puede ocasionar demoras en la atención administrativa, duplicidad de
registros y dificultades para consultar o consolidar datos. Frente a
esta situación, la aplicación propone digitalizar y organizar los
principales procesos administrativos mediante módulos para el registro y
búsqueda de pacientes, la programación de citas, el registro de
atenciones y la generación de reportes.

El sistema ha evolucionado por etapas. La primera versión se enfocó en
implementar las funciones administrativas esenciales y su interfaz
gráfica. En una segunda etapa se incorporaron mejoras en la persistencia
de la información mediante SQLite, así como mecanismos adicionales de
autenticación, autorización, auditoría y protección de datos. Esta
versión integrada reúne dichas funcionalidades y conserva el propósito
académico del proyecto.

La aplicación trabaja con **datos ficticios** y está diseñada para fines
de demostración y evaluación académica. No reemplaza un sistema clínico
ni contempla el registro de diagnósticos o tratamientos médicos.

### 2. Objetivos y alcance

**Objetivo general**

Desarrollar una aplicación de escritorio que facilite la administración
y consulta de información básica de un puesto de salud rural, aplicando
conceptos de programación en Java, diseño orientado a objetos,
persistencia de datos y medidas de seguridad.

**Objetivos específicos**

-   Registrar y consultar pacientes, reduciendo el riesgo de duplicidad.
-   Gestionar la programación y consulta de citas.
-   Registrar información administrativa de las atenciones realizadas.
-   Generar reportes y resúmenes de la información registrada.
-   Validar los datos ingresados para mantener la consistencia de los
    registros.
-   Incorporar controles de acceso y mecanismos de protección de
    información.

**Requerimientos funcionales contemplados**

  -----------------------------------------------------------------------
Código                  Requerimiento           Descripción
  ----------------------- ----------------------- -----------------------
RF01                    Registro de pacientes   Ingresar y guardar los
datos administrativos
de los pacientes.

RF02                    Consulta de pacientes   Buscar y visualizar
registros para
facilitar su
localización y evitar
duplicados.

RF03                    Gestión de citas        Registrar, consultar y
actualizar citas.

RF04                    Registro de atenciones  Guardar información
administrativa básica
de las atenciones
realizadas.

RF05                    Reportes                Generar resúmenes
estadísticos de
pacientes, citas y
atenciones.

RF06                    Validación              Verificar campos
obligatorios y formatos
de datos antes de
procesar los registros.
  -----------------------------------------------------------------------

**Fuera del alcance:** el sistema no realiza diagnósticos, no prescribe
tratamientos, no se conecta con plataformas del MINSA y no está
habilitado para operar con información de pacientes reales.

### 3. Integrantes y distribución de responsabilidades

El proyecto fue desarrollado por el siguiente equipo de trabajo:

| Rol Asignado | Integrante | Responsabilidades Principales |
| :--- | :--- | :--- |
| *Líder de Proyecto / Analista* | Malca Moreno Patrick Josseph | Coordinación general, requerimientos y trazabilidad con la Ley N.° 29733. |
| *Arquitecto de Datos / Funcional* | Chacon Rojas Alyer Luiz | Estructura de colecciones y funciones de orden superior (map, filter, reduce). |
| *Diseñador de Clases (UML)* | Guadalupe Cusquipoma Jhohan Antoni | Modelado de entidades (Paciente, Cita, Atencion) y patrones de diseño. |
| *Integrador / Control de Versiones / QA* | Ronald Alfredo Moreno Zavaleta | Gestión de GitHub, integración continua y verificación de criterios de éxito (CE01-CE03). |
| *Programador de Lógica (POO)* | Ticlio Moreno Luis  | Codificación del núcleo orientado a objetos en Java. |
| *Programador de Validación y Seguridad* | Cherrez Gavilan Alex | Validaciones (RF06), manejo de excepciones y protección de datos sin texto plano. |


La distribución representa las responsabilidades asignadas durante el
desarrollo; las tareas de implementación e integración pueden haber sido
compartidas entre los integrantes.

### 4. Tecnologías y criterios de diseño

-   **Lenguaje:** Java (el proyecto se configura para JDK 21).
-   **Interfaz gráfica:** Java Swing.
-   **Persistencia:** SQLite mediante JDBC.
-   **Gestión de dependencias y construcción:** Maven 3.9 o superior.
-   **Pruebas:** JUnit 5.
-   **IDE recomendado para la versión integrada:** IntelliJ IDEA. El
    proyecto utiliza una estructura Maven estándar y puede abrirse en
    otros entornos compatibles con Maven y Java.
-   **Control de versiones:** Git y GitHub.

**Paradigmas de programación**

La arquitectura utiliza la **Programación Orientada a Objetos (POO)**
como enfoque principal: las entidades y componentes del sistema se
representan mediante clases con responsabilidades definidas. También se
aplican recursos de la **programación funcional**, especialmente para
operaciones de consulta, procesamiento y elaboración de reportes cuando
corresponde.

### 5. Organización general del sistema

El código fuente se organiza por paquetes, separando las
responsabilidades principales:

-   `clases`: entidades del dominio y punto de entrada de la aplicación.
-   `persistencia`: conexión con SQLite, repositorios y migraciones de
    la base de datos.
-   `seguridad`: cifrado, huellas HMAC, autenticación, roles, auditoría,
    solicitudes ARCO y respaldos.
-   `servicios`: reglas de negocio, gestión de operaciones, fábrica y
    generación de reportes.
-   `ui`: ventanas, formularios e interfaz Swing, incluido el acceso y
    la administración.
-   `src/test/java`: pruebas automatizadas con JUnit 5.

Esta separación permite distinguir la presentación visual, las reglas
del sistema, el almacenamiento de datos y los mecanismos de seguridad,
facilitando el mantenimiento y la ampliación del proyecto.

### 6. Seguridad y privacidad

La versión integrada incorpora medidas destinadas a reducir la
exposición de información:

-   **Protección de datos personales:** determinados campos, como
    nombres y descripciones administrativas de atenciones, se protegen
    mediante AES-256-GCM.
-   **Identificación por DNI:** se genera una huella HMAC-SHA256 para
    realizar búsquedas sin conservar el DNI completo; la interfaz
    utiliza una versión enmascarada.
-   **Autenticación:** las contraseñas se almacenan mediante
    derivaciones PBKDF2-HMAC-SHA256 con sal aleatoria individual, no
    como texto plano.
-   **Control de acceso:** existen perfiles de administrador,
    registrador y consulta, con permisos diferenciados.
-   **Auditoría:** se registran accesos y operaciones administrativas
    sin incluir contraseñas ni datos personales en los detalles de
    auditoría.
-   **Solicitudes ARCO:** se permite registrar y dar seguimiento
    administrativo a solicitudes de acceso, rectificación, cancelación y
    oposición.
-   **Respaldos:** se pueden generar respaldos cifrados de la base de
    datos.

Las claves criptográficas se configuran mediante variables de entorno y
no deben incluirse en el repositorio. La clave HMAC debe mantenerse
estable para conservar la capacidad de búsqueda de los registros
existentes; la clave AES también debe conservarse para poder descifrar
los datos protegidos. Se recomienda guardar ambas en un gestor seguro y
realizar copias de seguridad antes de actualizar la aplicación o la base
de datos.

**Consideraciones y límites:** SQLite JDBC no cifra por sí solo la
totalidad del archivo activo de base de datos. Aunque determinados
campos y los respaldos exportados están cifrados, algunos metadatos y
relaciones pueden permanecer visibles. Asimismo, el módulo ARCO facilita
el registro y seguimiento, pero no determina automáticamente la
procedencia legal de una solicitud ni ejecuta por sí solo la supresión o
rectificación de expedientes.

Por estas razones, la aplicación es una entrega académica con datos
ficticios. Su utilización en un entorno real requeriría una evaluación
técnica, jurídica y operativa, además de revisar la normativa peruana
aplicable, incluida la Ley N.° 29733 y su Reglamento.

La descripción de una atención debe ser exclusivamente administrativa.
No se deben introducir diagnósticos, tratamientos ni otra información
clínica.

### 7. Criterios de verificación y pruebas

Como referencia para comprobar el funcionamiento de los módulos, se
consideran los siguientes criterios de éxito:

-   **CE01 -- Pacientes:** registrar y buscar al menos 20 pacientes
    ficticios, verificando que no se dupliquen sus identificadores.
-   **CE02 -- Citas:** programar y consultar al menos 10 citas,
    comprobando fechas y estados.
-   **CE03 -- Atenciones y reportes:** registrar un conjunto de prueba
    de al menos 10 atenciones y comprobar que el reporte resumen
    contabilice correctamente la información.

La versión integrada incluye pruebas automatizadas con JUnit 5. Estas
utilizan bases de datos temporales y datos ficticios; los resultados de
ejecución se almacenan en `target/surefire-reports/`.

### 8. Requisitos previos

Antes de ejecutar el proyecto, se requiere:

-   JDK 21.
-   Maven 3.9 o superior.
-   IntelliJ IDEA u otro IDE compatible con proyectos Maven.
-   Conexión a Internet durante la primera compilación para descargar
    las dependencias.

La estructura del proyecto sigue las rutas estándar de Maven:
`src/main/java` y `src/test/java`.

### 9. Configuración inicial

**9.1. Obtener el proyecto**

Clonar el repositorio:

``` bash
git clone https://github.com/mzronald/Lp-SistemaSalud-rural-PE.git
```

Abrir en IntelliJ IDEA la carpeta que contiene el archivo `pom.xml`. Si
se modifican las dependencias, utilizar la opción **Reload All Maven
Projects**.

**9.2. Configurar las claves de seguridad**

La aplicación no incluye claves predeterminadas. Configure las
siguientes variables de entorno en la configuración de ejecución de
IntelliJ (**Run \> Edit Configurations \> Environment variables**):

-   `SISTEMA_RURAL_HMAC_KEY`: clave aleatoria codificada en Base64, de
    al menos 32 bytes. No debe cambiarse cuando ya existan pacientes
    registrados, porque se perdería la capacidad de generar las mismas
    huellas para las búsquedas.
-   `SISTEMA_RURAL_AES_KEY`: clave aleatoria codificada en Base64, de
    exactamente 32 bytes. Se utiliza para proteger determinados datos y
    respaldos cifrados. No debe perderse ni cambiarse sin un
    procedimiento de migración o rotación.

Para generar una clave aleatoria en PowerShell, ejecute el siguiente
bloque por separado para cada variable y guarde los resultados en un
gestor seguro:

``` powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Copie el resultado correspondiente en la variable de entorno. No
publique las claves, no las envíe por chat y no las incluya en Git. El
archivo `.gitignore` excluye datos locales, respaldos y archivos de
secretos.

**Importante:** antes de actualizar una instalación que ya contiene
información, realice una copia de la base de datos y conserve las claves
originales. Cambiar o perder las claves puede impedir la búsqueda o el
descifrado de datos previamente almacenados.

### 10. Primer inicio y ejecución

1.  Configure las dos variables de entorno indicadas.
2.  Ejecute la clase `clases.Principal` desde el IDE o utilice Maven
    desde la carpeta que contiene `pom.xml`.
3.  En el primer inicio, la aplicación solicitará crear la cuenta
    inicial de administrador. No existe una contraseña predeterminada.
4.  Inicie sesión con la cuenta creada. Las cuentas adicionales se
    pueden gestionar desde la pestaña **Administración y privacidad**.

Comandos disponibles desde una terminal:

``` bash
mvn clean test
mvn clean compile exec:java
```

También puede ejecutar las pruebas por separado:

``` bash
mvn test
```

### 11. Trabajo colaborativo y control de versiones

El repositorio del proyecto se gestiona mediante Git y GitHub. Para
mantener un historial ordenado y reducir conflictos durante el
desarrollo, se recomienda que cada integrante trabaje en una rama
propia, realice commits descriptivos y solicite la integración de sus
cambios mediante un **Pull Request**. Los cambios deben revisarse antes
de fusionarse con la rama principal.

### 12. Consideraciones finales

**Lp-SistemaSalud-rural-PE** integra en una sola aplicación los módulos
administrativos desarrollados durante sus etapas de evolución, junto con
persistencia local y controles de seguridad. El proyecto permite
demostrar la aplicación práctica de Java, Swing, SQLite, Maven, POO,
recursos funcionales, validación de datos, pruebas y trabajo
colaborativo con control de versiones.

Su finalidad es académica y demostrativa. Los datos utilizados deben ser
ficticios y la aplicación no debe considerarse un sistema clínico ni una
solución lista para el tratamiento de información sanitaria real.
