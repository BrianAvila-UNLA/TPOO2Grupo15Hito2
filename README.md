# TPOO2Grupo15Hito2

Trabajo Práctico de la cátedra de Orientación a Objetos 2 de la Universidad Nacional de Lanús (Hito 2).

## Grupo 15

Miembros de este grupo:

* Avila, Brian
* Romero, Gabriel Omar
* Vega, Ignacio David

## Para iniciar la aplicación

### Paso 1: Crear la base de datos

Crear únicamente la base de datos utilizando el script que se encuentra en la carpeta raíz del proyecto.

### Paso 2: Ejecutar Spring con Java 17

Ejecutar los siguientes comandos en PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-17.0.20.1"

$env:Path="$env:JAVA_HOME\bin;$env:Path"

$env:DB_URL="jdbc:mysql://localhost:3306/bd_tp_oo2"

$env:DB_USERNAME="TU_USUARIO_MYSQL"

$env:DB_PASSWORD="TU_PASSWORD_MYSQL"

$env:MAIL_USERNAME="TU_CORREO@gmail.com"

$env:MAIL_PASSWORD="TU_PASSWORD_DE_APLICACION"

.\grupo15\mvnw.cmd -f .\grupo15\pom.xml spring-boot:run
```

> **Nota:** Generalmente el JDK se encuentra en `C:\Program Files\Java\`.  
> Si Java 17 está instalado en otra ubicación, modificar el valor de `JAVA_HOME`.

### Paso 3: Ejecutar el resto del script de la base de datos

Una vez iniciada la aplicación, ejecutar el resto del script correspondiente a la base de datos.

### Paso 4: Abrir la aplicación

Ingresar desde el navegador a:

http://localhost:8080/

## API REST

La documentación interactiva Swagger está disponible en
http://localhost:8080/swagger-ui/index.html. Los endpoints `/api/**` son públicos
para poder probarlos desde Swagger; el resto de la aplicación mantiene su
autenticación.

### Crear un plato

`POST /api/platos`

```json
{
  "nombrePlato": "Hamburguesa",
  "precioVenta": 2500.00,
  "costoProduccion": 1200.00,
  "unidadVentaId": 1
}
```

Una creación exitosa responde `201 Created`. El identificador de unidad debe
corresponder a una unidad existente.

### Buscar platos

`GET /api/platos?nombre=hamburguesa&unidadVentaId=1&activo=true`

El GET filtra por nombre (coincidencia parcial), unidad de venta y estado activo.

### Pedidos — Brian Avila (`PedidoRestController`)

#### Registrar un pedido

`POST /api/pedidos`

```json
{
  "unidadVentaId": 1,
  "productos": {
    "1": 2,
    "2": 1
  }
}
```

El pedido se registra con la fecha actual y el festival asignado a la unidad de
venta. Solo se aceptan platos activos de esa unidad y dentro de las fechas del
festival. Una creación exitosa responde `201 Created`.

#### Buscar pedidos

`GET /api/pedidos?unidadVentaId=1&festivalId=1&fechaDesde=2026-10-24&fechaHasta=2026-12-31`

El GET requiere los cuatro filtros: unidad de venta, festival y rango de fechas
(ambos extremos incluidos). Las fechas deben enviarse en formato `AAAA-MM-DD`.

--------------------------------------------------------------------------------------------

### Unidades de venta (ROMERO GABRIEL OMAR)

### Detalles del controlador

El controlador `UnidadVentaRestController` maneja las operaciones REST de
UnidadVenta en la ruta base `/api/unidades`.

- `POST /api/unidades`: crea una unidad de venta de tipo `FOODTRUCK` o `PUESTO`.
- `GET /api/unidades`: busca unidades mediante tres filtros: nombre comercial,
  código único y tipo.
- El nombre comercial admite coincidencia parcial.
- El código único se compara de forma exacta.
- El tipo debe ser `FOODTRUCK` o `PUESTO`.
- La respuesta incluye solamente los datos correspondientes al tipo creado o
  encontrado.
- Una creación correcta responde `201 Created`.
- Una búsqueda correcta responde `200 OK`; si no hay coincidencias devuelve
  una lista vacía.
- Los datos inválidos responden `400 Bad Request`.
- Un festival inexistente responde `404 Not Found`.

#### Crear una unidad de venta

`POST /api/unidades`

Una creación exitosa responde 201 Created. El identificador del festival debe
corresponder a un festival existente.

Para crear un puesto desarmable, se debe
usar "tipo": "PUESTO", cantidadCarpas y tiempoMontaje. 

Para crear un foodtruck, se debe 
usar "tipo": "FOODTRUCK", "patente": "string" e indicar si hay conexión eléctrica "conexionElectrica": true / false.

Ejemplo para un puesto desarmable:

```json
{
  "tipo": "PUESTO",
  "nombreComercial": "Morada",
  "superficie": 30,
  "codigoUnico": "MM-1111111",
  "festivalId": 1,
  "patente": "string",
  "conexionElectrica": false,
  "cantidadCarpas": 4,
  "tiempoMontaje": 120
}
```
Ejemplo para un foodtruck:

```json
{
  "tipo": "FOODTRUCK",
  "nombreComercial": "Carrusel",
  "superficie": 10,
  "codigoUnico": "LM-1221011",
  "festivalId": 1,
  "patente": "OI888LL",
  "conexionElectrica": true,
  "cantidadCarpas": 0,
  "tiempoMontaje": 0
}
```

## Buscar unidades de venta

`GET /api/unidades?nombreComercial=Morada&superficieMin=20&superficieMax=40&tipo=PUESTO`

`GET /api/unidades?nombreComercial=Carrusel&superficieMin=5&superficieMax=15&tipo=FOODTRUCK`

El GET requiere cuatro filtros: nombre comercial, superficie mínima, superficie
máxima y tipo.

- El nombre comercial admite coincidencia parcial. 
- La superficie mínima y máxima se incluyen en el rango, por lo que una unidad cuya superficie sea igual a
  cualquiera de esos valores también será encontrada.
- El tipo debe ser FOODTRUCK o PUESTO.
- Si la superficie mínima es mayor que la superficie máxima, responde 400 Bad Request.
- Si no encuentra unidades, responde 200 OK con una lista vacía.

-------------------------------------------------------------------------------------------------
## Casos de Uso Implementados - Pull Request

* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/1 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/2 (Romero Gabriel Omar)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/3 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/4 (Romero Gabriel Omar)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/5 (Romero Gabriel Omar)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/6 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/7 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/8 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/9 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/10 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/11 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/12 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/13 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/14 (Romero Gabriel Omar)
* (https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/commit/52da581487ced0f0b2b35fb6e04c338eea11cfe6) Commit para corregir el código debido a error inesperado. El fix se hizo sobre el main luego del merge.
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/15 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/16 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/17 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/18 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/19 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/20 (Brian Avila)

## API REST - Pull Request

* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/21 (Ignacio David Vega)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/22 (Brian Avila)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/23 (Romero Gabriel Omar)
* https://github.com/BrianAvila-UNLA/TPOO2Grupo15Hito2/pull/24 (Romero Gabriel Omar - Modificación porque la busqueda por código único no me convencio)
