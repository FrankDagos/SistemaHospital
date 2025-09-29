# Sistema de Hospital con Lombock - UTN

**Franco D'Agostino**

**Legajo 47761**

Proyecto de práctica para la materia **Desarrollo de Software** (UTN - FRM).

Sistema académico que **modela y gestiona la operación básica de un hospital**. Permite **registrar hospitales, departamentos y salas**, **dar de alta médicos y pacientes**, y **programar citas médicas** garantizando reglas de negocio (validaciones y disponibilidad). Incluye **persistencia simple a CSV** para las citas y repositorios en memoria para simular la capa de datos.

## Funcionamiento del sistema
- **Estructura hospitalaria:** Hospital → Departamentos (por especialidad) → Salas.  
- **Actores:** Médicos (con matrícula y especialidad) y Pacientes (con Historia Clínica).  
- **Citas médicas:** creación y consulta de citas por paciente/médico/sala.  
- **Reglas/validaciones:**  
  - No se permite **cita en el pasado**.  
  - **Costo > 0**.  
  - **Compatibilidad** entre **especialidad del médico** y **departamento de la sala**.  
  - **Disponibilidad** de médico y sala con **ventana de 120 minutos** entre citas.  
- **Persistencia:** guardado/carga de citas en **CSV** (para pruebas de persistencia).  
- **Repositorios:** `InMemoryRepository<T>` asigna IDs y actúa como almacenamiento en memoria.
