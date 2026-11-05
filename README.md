# Lp-Sistema-rural-PE

## 1. Descripción del Proyecto
En los puestos de salud rurales de nivel I-1 e I-2 (como el caso de estudio ficticio ubicado en Chetilla, Cajamarca), el registro manual en papel genera retrasos, duplicidad y pérdida de información[span_4](start_span)[span_4](end_span). *SistemaRural-PE* digitaliza y agiliza tres procesos administrativos fundamentales:
* *RF01 y RF02:* Registro y consulta rápida de pacientes (evitando duplicados)[span_5](start_span)[span_5](end_span).
* *RF03:* Gestión y programación de citas médicas[span_6](start_span)[span_6](end_span).
* *RF04 y RF05:* Registro de atenciones y generación de reportes de seguimiento[span_7](start_span)[span_7](end_span).
* *RF06:* Validación estricta de campos obligatorios y formatos de fecha[span_8](start_span)[span_8](end_span).

---

## 2. Integrantes y Roles del Equipo
El proyecto es desarrollado por el siguiente equipo de trabajo:

| Rol Asignado | Integrante | Responsabilidades Principales |
| :--- | :--- | :--- |
| *Líder de Proyecto / Analista* | Malca Moreno Patrick Josseph | Coordinación general, requerimientos y trazabilidad con la Ley N.° 29733[span_9](start_span)[span_9](end_span). |
| *Arquitecto de Datos / Funcional* | Chacon Rojas Alyer Luiz | Estructura de colecciones y funciones de orden superior (map, filter, reduce)[span_10](start_span)[span_10](end_span). |
| *Diseñador de Clases (UML)* | Guadalupe Cusquipoma Jhohan Antoni | Modelado de entidades (Paciente, Cita, Atencion) y patrones de diseño[span_11](start_span)[span_11](end_span). |
| *Integrador / Control de Versiones / QA* | Ronald Alfredo Moreno Zavaleta | Gestión de GitHub, integración continua y verificación de criterios de éxito (CE01-CE03)[span_12](start_span)[span_12](end_span). |
| *Programador de Lógica (POO)* | Méndez Florián Anderson Elisban | Codificación del núcleo orientado a objetos en Java[span_13](start_span)[span_13](end_span). |
| *Programador de Validación y Seguridad* | Ponce Gutierrez Darwin Yefry | Validaciones (RF06), manejo de excepciones y protección de datos sin texto plano[span_14](start_span)[span_14](end_span). |

---

## 3. Tecnologías y Restricciones Técnicas
* *Lenguaje:* Java (OpenJDK)[span_15](start_span)[span_15](end_span).
* *Entorno de Desarrollo:* Visual Studio Code[span_16](start_span)[span_16](end_span).
* *Paradigmas:* Programación Orientada a Objetos (POO) como base y Programación Funcional para consultas y reportes.
* *Seguridad y Normativa:* Cumplimiento de la *Ley N.° 29733 (Ley de Protección de Datos Personales)*, evitando almacenar información sensible en texto plano[span_17](start_span)[span_17](end_span). Uso exclusivo de datos ficticios para pruebas[span_18](start_span)[span_18](end_span).

---

## 4. Criterios de Éxito del Módulo (QA)
El sistema se validará mediante las pruebas de integración a cargo del área de QA[span_19](start_span)[span_19](end_span):
* *CE01:* Registro correcto y búsqueda de al menos 20 pacientes ficticios sin duplicar identificadores[span_20](start_span)[span_20](end_span).
* *CE02:* Programación y consulta de al menos 10 citas médicas verificando estados y fechas[span_21](start_span)[span_21](end_span).
* *CE03:* Generación de un reporte resumen que contabilice correctamente un conjunto de prueba de al menos 10 atenciones[span_22](start_span)[span_22](end_span).
