# Modelo Entidad-Relación — FullSport

```mermaid
erDiagram
    CLIENTE ||--o{ RESERVA : "realiza"

    CLIENTE {
        BIGINT id PK
        VARCHAR rut UK "12345678-5"
        VARCHAR nombre_completo
        CHAR telefono "9 dígitos"
        ENUM tipo "PARTICULAR, CLUB, INSTITUCION"
    }

    RESERVA {
        BIGINT id PK
        VARCHAR codigo UK "RES-0001"
        BIGINT cliente_id FK
        ENUM tipo_reserva "TIEMPO_LIBRE, CLASES"
        ENUM deporte "BASQUETBOL, VOLEIBOL, FUTBOL"
        TINYINT duracion_horas "1 a 4"
        ENUM horario "DIURNO, NOCTURNO"
        ENUM estado "RESERVADA, CONFIRMADA, EN_USO, FINALIZADA"
        TINYINT cantidad_jugadores "solo Tiempo Libre, 4 a 14"
        BOOLEAN arrienda_implementos "solo Tiempo Libre"
        VARCHAR entrenador "solo Clases"
        ENUM nivel "solo Clases"
        INT costo_total
        TIMESTAMP fecha_creacion
    }
```

## Relación
- Un **cliente** puede tener **cero o muchas** reservas.
- Cada **reserva** pertenece a **un solo** cliente (`cliente_id` → `cliente.id`).
- La clave foránea impide borrar un cliente que tiene reservas.

## Decisiones de diseño
- **Herencia en una sola tabla:** `TiempoLibre` y `Clases` se guardan en `reserva`; la columna
  `tipo_reserva` indica la subclase. Las columnas propias de cada subtipo quedan en `NULL` en el otro.
- **3FN:** el abono (30% del costo) no se guarda porque se calcula desde `costo_total`;
  guardarlo sería una dependencia transitiva.
- `costo_total` sí se guarda para conservar el precio cobrado aunque cambien las tarifas.
