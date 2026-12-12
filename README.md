# FullSport — proyecto de práctica

Aplicación de escritorio JavaFX + MySQL con Maven. Requiere JDK 21, IntelliJ IDEA y MySQL 8+.

## Configuración
1. Abra la carpeta `FullSport` en IntelliJ como proyecto Maven.
2. Ejecute `sql/fullsport.sql` en MySQL Workbench o consola MySQL (`mysql -uroot -p < sql/fullsport.sql`). **Ojo:** el script borra y vuelve a crear la base `fullsport`, e incluye datos de prueba.
3. Configure credenciales mediante variables de entorno:
   - `FULLSPORT_DB_URL` (opcional; por defecto `jdbc:mysql://localhost:3306/fullsport?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`)
   - `FULLSPORT_DB_USER` (por defecto `root`)
   - `FULLSPORT_DB_PASSWORD` (por defecto `root`; cambie esto según su instalación).
4. Recargue Maven y ejecute `mvn clean javafx:run` o la clase `cl.fullsports.app.MainApp`.

## Estado de esta entrega
- Modelo OOP: clase abstracta `Reserva`, subclases `TiempoLibre` y `Clases`, interfaz `Comprobable`, enums y validaciones (RUT con dígito verificador, teléfono, campos obligatorios).
- Polimorfismo: `calcularCosto()` y `getDetalle()` según el subtipo; sobrecarga en `calcularAbonoInicial()` / `calcularAbonoInicial(double)`.
- JavaFX + MVC: CRUD de clientes y de reservas, búsqueda en tiempo real (`FilteredList`) en ambas tablas.
- Ventana secundaria `reserva-form.fxml` (nueva/editar reserva) que recibe y devuelve datos al controlador principal, con vista previa del costo.
- DAO/Repository con JDBC, `PreparedStatement` y try-with-resources; límites de negocio en `ReservaRepository`.
- Manejo de excepciones específicas: validación (`IllegalArgumentException`), RUT duplicado / cliente con reservas (`SQLIntegrityConstraintViolationException`), errores de conexión (`SQLException`).
- MER en `docs/MER.md`.

**Pendiente:** repositorio Git con commits de ambos integrantes y el docente como colaborador.

## Variantes asignadas (ver `Caso examen transversal.docx`)
- **R2:** máximo 3 reservas no finalizadas por cliente → `ReservaRepository.guardar`.
- **R3:** máximo 8 reservas de Tiempo Libre y 5 de Clases no finalizadas → `ReservaRepository.guardar`.
- El caso no asigna una variante de interfaz (I1–I4).

## Reglas del caso implementadas en el modelo
- Tiempo Libre: $15.000 por hora + $3.000 por implementos + $5.000 nocturno.
- Clases: $20.000 por hora + $4.000 nivel avanzado + $5.000 nocturno.
- Abono: 30% del costo calculado.
- Duración: 1 a 4 horas. Tiempo Libre: 4 a 14 jugadores. Teléfono: 9 dígitos.
- Código `RES-` + 4 dígitos (C5), validado en `Reserva.setCodigo`.
- Los estados solo avanzan en orden (C6): `Reserva.cambiarEstado`; el formulario solo ofrece el estado actual y los siguientes.
- Límites de negocio: máximo 3 reservas activas por cliente, 8 activas de Tiempo Libre y 5 de Clases. El estado Finalizada no cuenta.

## Nota sobre estados
Se usa el orden completo de cuatro estados que aparece en la descripción principal del caso: RESERVADA, CONFIRMADA, EN_USO, FINALIZADA. En el documento del caso aparece también una variante abreviada; se adopta la lista de cuatro estados.
