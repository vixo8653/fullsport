# FullSport

Aplicación de escritorio JavaFX + MySQL para gestionar clientes y reservas deportivas.
Requiere **JDK 21**, **Maven** y **MySQL 8+**.

## Base de datos MySQL

Valores que usa la app por defecto:

| Parámetro | Valor |
|-----------|-------|
| Host      | `localhost` |
| Puerto    | `3306` |
| Base      | `fullsport` |
| Usuario   | `root` |
| Password  | `root` |

### Opción A: MySQL con Docker
```bash
docker run -d --name fullsport-mysql -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=root mysql:8
# esperar ~20 s a que arranque, luego cargar el script:
docker exec -i fullsport-mysql mysql -uroot -proot < sql/fullsport.sql
```

### Opción B: MySQL instalado localmente
Asegúrate de que el usuario `root` tenga password `root` (o usa variables de entorno, abajo) y ejecuta:
```bash
mysql -uroot -p < sql/fullsport.sql
```

> El script **borra y recrea** la base `fullsport` e incluye datos de prueba.

### Otras credenciales (opcional)
```bash
export FULLSPORT_DB_URL="jdbc:mysql://localhost:3306/fullsport?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
export FULLSPORT_DB_USER=root
export FULLSPORT_DB_PASSWORD=root
```

## Ejecutar
```bash
mvn clean javafx:run
```
o ejecutar la clase `cl.fullsports.app.MainApp` desde IntelliJ.

## Estructura
- `src/main/java`: código fuente (modelo, repositorios, controladores). Es el layout estándar de Maven.
- `src/main/resources`: vistas FXML y estilos.
- `sql/`: script de la base de datos.
- `docs/`: MER y guía del proyecto.
