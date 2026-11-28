# Lp-SistemaSalud-rural-PE

Aplicación administrativa Java Swing para un puesto de salud rural ficticio. Incluye registro y búsqueda de pacientes, citas, atenciones administrativas y reportes; persistencia SQLite; y controles de seguridad y privacidad para una demostración académica.

## Requisitos y apertura

- JDK 21.
- Maven 3.9 o superior.
- IntelliJ IDEA (abrir la carpeta que contiene `pom.xml` como proyecto Maven).
- Conexión a Internet la primera vez para que Maven descargue dependencias.

La estructura usa las rutas Maven estándar `src/main/java` y `src/test/java`. En IntelliJ, use **Reload All Maven Projects** si cambia el `pom.xml`.

## Claves obligatorias

La aplicación no contiene claves por defecto. Configure estas variables de entorno en la configuración de ejecución de IntelliJ (Run > Edit Configurations > Environment variables):

- `SISTEMA_RURAL_HMAC_KEY`: clave aleatoria Base64 de al menos 32 bytes. No la cambie una vez que existan pacientes, porque se perderá la capacidad de buscar sus DNI por HMAC.
- `SISTEMA_RURAL_AES_KEY`: clave aleatoria Base64 de exactamente 32 bytes. Protege nombres, descripciones administrativas, solicitudes ARCO y respaldos cifrados. No la pierda ni la cambie sin un plan de rotación/migración.

Ejemplo para generar claves en PowerShell (ejecute por separado para cada clave y guarde los resultados en un gestor seguro):

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

No publique las claves, no las incluya en Git y no las envíe por chat. `.gitignore` excluye datos locales, respaldos y archivos de secretos.

## Primer inicio y autenticación

1. Configure ambas variables de entorno.
2. Ejecute `clases.Principal` desde IntelliJ o `mvn clean compile exec:java`.
3. En el primer inicio, el sistema solicitará crear la cuenta inicial de administrador. No existe una contraseña predeterminada.
4. Inicie sesión con esa cuenta. Cree cuentas adicionales desde la pestaña **Administración y privacidad**.

Las contraseñas se almacenan como derivaciones PBKDF2-HMAC-SHA256 con sal aleatoria individual (no se almacenan en texto plano). Se exige un mínimo de 12 caracteres, con mayúscula, minúscula, número y símbolo.

## Roles

- **ADMINISTRADOR:** operaciones de pacientes/citas/atenciones, gestión de usuarios, solicitudes ARCO, consulta de auditoría y respaldos.
- **REGISTRADOR:** registro y consulta operativa de pacientes, citas y atenciones.
- **CONSULTA:** lectura de registros y reportes; no puede ejecutar operaciones de escritura.

Las operaciones de escritura del servicio `GestorSalud` verifican el rol de la sesión cuando se usa desde la aplicación autenticada.

## Seguridad y privacidad implementadas

- AES-256-GCM para los nombres de pacientes y las descripciones administrativas de atenciones.
- HMAC-SHA256 del DNI para búsqueda por huella, sin conservar el DNI completo; se muestra solo enmascarado.
- Migración de esquema v1 a v2 para cifrar datos que ya existían; la v3 agrega usuarios, auditoría y solicitudes ARCO. Al iniciar, también se revisan de forma transaccional e idempotente los campos personales conocidos para cifrar filas antiguas en texto claro que hayan quedado en bases con versión 2/3. Las filas que ya tienen el prefijo `enc:v1:` no se vuelven a cifrar. **Haga una copia de la base antes de actualizar y conserve las claves existentes.**
- Inicio de sesión, roles, alta/desactivación de usuarios y control de permisos de escritura.
- Auditoría de accesos y operaciones administrativas. La tabla de auditoría es de solo anexado mediante triggers SQLite; no se guardan contraseñas ni el contenido de datos personales en los detalles de auditoría.
- Registro y seguimiento de solicitudes ARCO (acceso, rectificación, cancelación y oposición). La aplicación registra, clasifica y permite documentar su atención; no determina por sí sola la procedencia legal ni ejecuta automáticamente la supresión/rectificación de expedientes.
- Respaldos de la base SQLite cifrados con AES-256-GCM. La restauración se realiza a un archivo nuevo, no reemplaza automáticamente la base activa.

## Límites de seguridad importantes

SQLite JDBC usado aquí no cifra integralmente el archivo activo de base de datos. Se cifran determinados campos y los respaldos exportados, pero algunos metadatos (códigos, edades, fechas, DNI enmascarado y relaciones) siguen visibles en el archivo SQLite. La protección de la base activa completa requiere una solución de cifrado de base de datos/disco (por ejemplo, SQLCipher o cifrado de volumen) y una validación específica del entorno.

El módulo ARCO es un registro de solicitudes y seguimiento administrativo, no una garantía automática de cumplimiento legal. Antes de usar datos reales se requiere evaluación jurídica y de seguridad, avisos y base legal, plazos de conservación, procedimiento de atención, control de acceso físico, protección del equipo, gestión de incidentes y revisión de la normativa peruana aplicable (Ley N.° 29733 y su Reglamento). Esta entrega es para pruebas con datos ficticios; no usar con pacientes reales.

La descripción de atención debe ser exclusivamente administrativa. No introduzca diagnósticos, tratamientos ni información clínica.

## Ejecución

Desde IntelliJ: ejecutar `clases.Principal`.

Desde terminal, en la carpeta que contiene `pom.xml`:

```bash
mvn clean test
mvn clean compile exec:java
```

## Pruebas

```bash
mvn test
```

Las pruebas usan bases de datos temporales y datos ficticios. Los resultados quedan en `target/surefire-reports/`.

## Estructura

```text
src/
 ├── main/java/
 │   ├── clases/       # Entidades y punto de entrada
 │   ├── persistencia/ # SQLite, conexión, migraciones y repositorio
 │   ├── seguridad/    # Cifrado, HMAC, autenticación, roles, auditoría, ARCO y respaldos
 │   ├── servicios/    # Reglas de negocio, fábrica y reportes
 │   └── ui/           # Swing, acceso y administración
 └── test/java/        # Pruebas JUnit 5
```
