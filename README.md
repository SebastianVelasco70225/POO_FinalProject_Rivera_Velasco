# Sistema de Gestión de Tienda de Películas (PeliPlus)

## Integrantes
* **Leonardo Antonio Rivera Higidio** — Código: `71484`
* **Sebastian Velasco Pérez** — Código: `70225`

---

## Descripción General del Sistema

**PeliPlus** es una aplicación de consola desarrollada en **Java** bajo el paradigma de Programación Orientada a Objetos (POO) para administrar las operaciones diarias de una tienda de alquiler de películas.

El sistema cuenta con persistencia automática mediante serialización de objetos en archivos binarios (`.dat`) a través de `FileManager`, soporte completo para caracteres en español (`UTF-8`) en terminal y una arquitectura dividida en capas (`src.ui`, `src.domain` y `src.data`).

### Módulos y funcionalidades principales
1. **Gestión de Películas:** Registro de ejemplares con ID autoincremental, listado de catálogo activo, búsqueda por título o ID, filtrado por categoría y disponibilidad, actualización de datos y eliminación lógica/física según historial de alquileres.
2. **Gestión de Clientes:** Registro con validación de identificación única, consulta de clientes activos o totales, búsqueda por ID o nombre, edición de datos, historial de alquileres por cliente y desactivación segura.
3. **Alquileres y Devoluciones:** Creación de alquileres con validación de **control parental (PEGI)**, cálculo dinámico de tarifas según año de estreno y días de renta, emisión de comprobantes (`Voucher`), registro de devoluciones y cálculo automático de multas por mora.
4. **Apoyo a Decisiones (Alertas):** Monitoreo de alquileres vencidos (en mora), alquileres próximos a vencer ($\le 2$ días) y alertas de inventario crítico (películas con 1 sola copia disponible).
5. **Reportes y Exportación:** Generación de reportes financieros (ingresos y transacciones), de inventario, de alquileres y devoluciones por rango de fechas, y reportes generales con notas manuales.
6. **Simulación del Paso del Tiempo:** Control de fecha interna del sistema (`currentDate`) para avanzar días y probar vencimientos, multas por retraso y tarifas de estreno sin depender del reloj del sistema operativo.

---

## Instrucciones para Ejecutar

### Requisitos previos
* **Java Development Kit (JDK)** versión 17 o superior instalado y configurado en las variables de entorno (`PATH`).
* Terminal con soporte UTF-8 (el programa configura automáticamente `chcp 65001` en Windows al iniciar).

### Compilación y ejecución desde consola
1. Abre una terminal en la carpeta raíz del proyecto (donde se encuentra la carpeta `src`).
2. Compila todos los archivos fuente en un directorio de salida (por ejemplo, `bin`):
   ```bash
   javac -encoding UTF-8 -d bin src/data/*.java src/domain/*.java src/ui/*.java
   ```
3. Ejecuta la clase principal `Main`:
   ```bash
   java -Dfile.encoding=UTF-8 -cp bin src.ui.Main
   ```

*(Si utilizas **Visual Studio Code** con el paquete Extension Pack for Java, también puedes abrir el proyecto y presionar **Run** directamente sobre `src/ui/Main.java`).*

---

## Ejemplo de Entrada / Salida

### Inicio del sistema y registro de alquiler
```text
Cargado exitósamente
Tienda: PeliPlus
Fecha actual: 2026-11-28
Ingresa una de las siguientes opciones.
1. Gestión de películas
2. Gestión de clientes
3. Alquileres y devoluciones
4. Apoyo a decisiones (Alertas)
5. Reportes y exportación
6. Simular paso del tiempo
7. Guardar y salir
> 3

--- ALQUILERES Y DEVOLUCIONES ---
1: Registrar nuevo alquiler
2: Registrar devolución
3: Listar todos los alquileres
4: Buscar alquiler (por ID o cliente)
5: Filtrar alquileres (activos / devueltos / vencidos)
0: Volver al menú principal
> 1
Ingrese el id de la pelicula (o ingrese -1 para cancelar)
> 1
Ingrese el id de el cliente
> 1001
Ingrese el id de el empleado
> 1
Ingrese el numero de dias que quiere rentar la pelicula
> 5
Alquiler registrado con exito
```

### Consulta de alquileres registrados
```text
--- ALQUILERES Y DEVOLUCIONES ---
1: Registrar nuevo alquiler
2: Registrar devolución
3: Listar todos los alquileres
4: Buscar alquiler (por ID o cliente)
5: Filtrar alquileres (activos / devueltos / vencidos)
0: Volver al menú principal
> 3
----------------------------------------
ID Alquiler: 1
Película: Inception (ID: 1)
Cliente: Carlos Gómez (ID: 1001)
Estado: Activo
Fecha esperada de devolución: 2026-12-03
Fecha real de devolución: Pendiente
Costo total: $26000.0
Devuelto con retraso: No
----------------------------------------
```

---

## Diagrama de Clases

```mermaid
classDiagram
    direction TB

    %% Herencia
    Person <|-- Customer : hereda
    Person <|-- Employee : hereda

    %% Composición / Agregación desde StoreMovie
    StoreMovie "1" *-- "0..*" Movie : administra
    StoreMovie "1" o-- "0..*" Customer : registra
    StoreMovie "1" o-- "1..*" Employee : emplea
    StoreMovie "1" *-- "0..*" Renting : gestiona
    StoreMovie "1" *-- "0..*" Voucher : emite
    StoreMovie "1" *-- "0..*" Report : genera

    %% Asociaciones entre entidades del dominio
    Customer "1" o-- "0..*" Renting : historial
    Renting "0..*" --> "1" Movie : alquila
    Renting "0..*" --> "1" Customer : realizado por
    Renting "1" *-- "1" ModelRent : calcula tarifa con
    Voucher "0..*" --> "1" Renting : respalda
    Voucher "0..*" --> "1" Employee : emitido por
    Report "0..*" --> "1" Employee : generado por