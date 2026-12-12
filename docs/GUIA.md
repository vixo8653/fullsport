# Guía de estudio y defensa técnica

## 1. Programación orientada a objetos
- `Reserva` es abstracta porque reúne datos comunes y obliga a cada subtipo a definir `calcularCosto()`.
- `TiempoLibre` y `Clases` heredan de `Reserva` y calculan el precio de manera distinta.
- `Comprobable` define un contrato compartido: abono inicial y resumen.
- El polimorfismo se observa cuando el sistema trabaja con referencias de tipo `Reserva` y ejecuta el cálculo correspondiente al subtipo real.
- Los atributos son privados y se acceden mediante getters/setters. Las validaciones se ubican en setters y constructores.

## 2. MVC
- Vista: `main.fxml`, contiene controles visuales y declara el controlador.
- Controlador: `MainController`, recibe eventos, valida la selección y llama al Repository.
- Modelo: `Cliente`, `Reserva`, `TiempoLibre`, `Clases` y enumeraciones.
- El controlador no conoce SQL ni crea conexiones.

## 3. DAO y Repository
- Las interfaces `ClienteDAO` y `ReservaDAO` definen operaciones.
- Las clases `*DAOImpl` ejecutan SQL mediante `PreparedStatement`.
- `Repository` centraliza operaciones y reglas del caso.
- `Conexion` centraliza URL y credenciales. Cada operación usa try-with-resources para cerrar conexión, sentencia y resultados.

## 4. Flujo de alta de cliente
Usuario completa formulario → JavaFX dispara `guardarCliente` → controlador construye `Cliente` → `ClienteRepository.guardar` → `ClienteDAOImpl.insertar/actualizar` → `PreparedStatement` → MySQL → controlador recarga la tabla observable.

## 5. Ventana secundaria (navegación entre vistas)
`MainController.abrirFormularioReserva` carga `reserva-form.fxml`, obtiene su controlador con `loader.getController()`,
le envía clientes, código y reserva con `setDatos(...)`, abre la ventana modal con `showAndWait()` y, al cerrarse,
recibe la reserva con `getResultado()` para guardarla mediante `ReservaRepository`.

## 6. Pendiente
Git: repositorio con ramas y commits de ambos integrantes, con el docente invitado como colaborador.

## 7. Pruebas manuales sugeridas
1. Crear cliente con teléfono de 8 dígitos: debe rechazarlo.
2. Crear cliente con teléfono de 9 dígitos: debe guardarlo.
3. Intentar duplicar RUT: MySQL lo rechaza por UNIQUE y la app muestra "Ya existe un cliente con el RUT...".
3b. Ingresar un RUT con dígito verificador incorrecto (12345678-9): debe rechazarlo.
4. Crear Tiempo Libre de 2 horas, nocturno y con implementos: total $38.000; abono $11.400.
5. Crear Clase avanzada de 2 horas, nocturna: total $49.000; abono $14.700.
6. Intentar superar límites por cliente/tipo: Repository debe rechazarlo.
7. Eliminar cliente con reservas asociadas: la FK lo impide y la app muestra un mensaje claro.
8. Editar una reserva de un cliente que ya tiene 3 activas (por ejemplo, cambiar su estado): debe permitirlo.
9. Escribir en el buscador de cada tabla: debe filtrar mientras se escribe.
