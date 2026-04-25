# Sistema de Gestión de Inventarios — Parcial PWBE

Sistema web para que pequeños emprendimientos gestionen productos, proveedores, clientes, pedidos y entregas.

**Fundación Universitaria Compensar — Programación Web Backend**

---

## 1. Stack tecnológico

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Servidor | Apache Tomcat 11 |
| API REST | Jakarta EE 10 + Jersey 3.1 (JAX-RS) |
| Persistencia | JPA 3.1 (Jakarta Persistence) + Hibernate 6.5 |
| Base de datos | MySQL 8 |
| JSON | Jackson |
| Frontend | HTML + CSS + JavaScript puro (Fetch API) |
| Build | Maven |

---

## 2. Cómo funciona el flujo de pedidos y entregas

El parcial pide que el sistema gestione "entregas con su estado e historial". El flujo automático es:

1. Se crea un **pedido** → se descuenta el stock automáticamente Y se inserta una entrada en `historial_entregas` con estado `pendiente`.
2. Se cambia el estado del pedido (botón "En proceso" o "Marcar entregado") → se inserta otra entrada en `historial_entregas` con la fecha y el nuevo estado.
3. La pestaña **Historial Entregas** es de solo consulta: muestra todas las entregas registradas y permite filtrar por cliente.

Esto garantiza que cada cambio en el ciclo de vida del pedido queda trazado.

---

## 3. Estructura del proyecto

```
inventario-app/
├── pom.xml                          # Dependencias Maven
├── database.sql                     # Script de creación de BD
├── src/main/java/co/edu/compensar/inventario/
│   ├── config/
│   │   ├── ApplicationConfig.java   # Configuración Jersey + JSON
│   │   ├── CorsFilter.java          # Filtro CORS
│   │   └── JpaUtil.java             # Singleton EntityManagerFactory
│   ├── model/                       # 6 entidades JPA
│   │   ├── Producto.java
│   │   ├── Proveedor.java
│   │   ├── Cliente.java
│   │   ├── Pedido.java
│   │   ├── DetallePedido.java
│   │   └── HistorialEntrega.java
│   ├── dto/
│   │   ├── PedidoRequest.java       # Body JSON al crear pedido
│   │   ├── DetalleRequest.java
│   │   └── EntregaRequest.java
│   ├── service/                     # Lógica de negocio
│   │   ├── ProductoService.java
│   │   ├── ProveedorService.java
│   │   ├── ClienteService.java
│   │   ├── PedidoService.java       # Descuenta stock + crea entregas
│   │   └── EntregaService.java      # Solo consulta del historial
│   └── resource/                    # Endpoints REST
│       ├── ProductoResource.java
│       ├── ProveedorResource.java
│       ├── ClienteResource.java
│       ├── PedidoResource.java
│       └── EntregaResource.java
├── src/main/resources/META-INF/
│   └── persistence.xml              # Config JPA/Hibernate
└── src/main/webapp/
    ├── WEB-INF/web.xml
    ├── index.html                   # Frontend con CRUD + historial
    ├── css/styles.css
    └── js/app.js                    # Consume API con fetch
```

---

## 4. Requisitos previos

1. **JDK 21** (`java -version` debe mostrar 21+).
2. **Apache Tomcat 11** desde https://tomcat.apache.org/download-11.cgi
3. **MySQL 8** corriendo en `localhost:3306`.
4. **Maven 3.9+** (NetBeans lo trae integrado).
5. **NetBeans 21+** con soporte Maven y Tomcat.

---

## 5. Credenciales de la base de datos

Por defecto en `src/main/resources/META-INF/persistence.xml`:

```
URL:      jdbc:mysql://localhost:3306/inventario_db
Usuario:  root
Password: root
```

Si tu MySQL usa otras credenciales, edita esas dos líneas.

---

## 6. Pasos de instalación y despliegue

### 6.1. Crear la base de datos

```bash
mysql -u root -p < database.sql
```

O ábrelo en MySQL Workbench y ejecuta. Crea la BD `inventario_db`, las 6 tablas y datos de ejemplo (3 proveedores, 5 productos, 3 clientes).

### 6.2. Configurar Tomcat 11 en NetBeans

1. **Tools → Servers → Add Server → Apache Tomcat or TomEE**.
2. Apuntar al directorio donde descomprimiste Tomcat 11.
3. Username / password de admin (ej: `admin / admin`).

### 6.3. Abrir el proyecto en NetBeans

1. **File → Open Project** → seleccionar la carpeta `inventario-app`.
2. NetBeans detecta el `pom.xml` y descarga las dependencias.
3. Click derecho en el proyecto → **Properties → Run** → Server: **Apache Tomcat**.
4. En el campo **Context Path** escribe: `/inventario-app`

### 6.4. Compilar y desplegar

* Click derecho → **Clean and Build**
* Click derecho → **Run** → abre `http://localhost:8080/inventario-app/`

---

## 7. Endpoints REST

Base URL: `http://localhost:8080/inventario-app/api`

### Productos (CRUD completo)
| Método | Path | Descripción |
|---|---|---|
| GET    | `/productos`        | Listar |
| GET    | `/productos/{id}`   | Buscar por ID |
| POST   | `/productos`        | Crear |
| **PUT**| `/productos/{id}`   | **Actualizar (precio, stock, etc.)** |
| DELETE | `/productos/{id}`   | Eliminar |

### Proveedores (CRUD completo)
| Método | Path |
|---|---|
| GET    | `/proveedores` / `/proveedores/{id}` |
| POST   | `/proveedores` |
| PUT    | `/proveedores/{id}` |
| DELETE | `/proveedores/{id}` |

### Clientes (CRUD completo)
| Método | Path |
|---|---|
| GET    | `/clientes` / `/clientes/{id}` |
| POST   | `/clientes` |
| PUT    | `/clientes/{id}` |
| DELETE | `/clientes/{id}` |

### Pedidos
| Método | Path | Descripción |
|---|---|---|
| GET  | `/pedidos`                        | Listar |
| GET  | `/pedidos/{id}`                   | Detalle |
| GET  | `/pedidos/cliente/{idCliente}`    | Pedidos de un cliente |
| POST | `/pedidos`                        | **Crear (descuenta stock + crea entrega pendiente)** |
| PUT  | `/pedidos/{id}/estado?valor=...`  | **Cambiar estado (registra en historial)** |

### Entregas (solo consulta)
| Método | Path | Descripción |
|---|---|---|
| GET  | `/entregas`                        | Historial completo |
| GET  | `/entregas/cliente/{idCliente}`    | **Historial por cliente** |
| GET  | `/entregas/pedido/{idPedido}`      | Historial de un pedido |

---

## 8. Ejemplos de uso (curl)

### Crear un pedido (descuenta stock + crea entrega pendiente)
```bash
curl -X POST http://localhost:8080/inventario-app/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "idCliente": 1,
    "detalles": [
      {"idProducto": 1, "cantidad": 5},
      {"idProducto": 3, "cantidad": 2}
    ]
  }'
```

### Cambiar estado del pedido (registra en historial)
```bash
curl -X PUT "http://localhost:8080/inventario-app/api/pedidos/1/estado?valor=entregado"
```

### Editar el stock o precio de un producto
```bash
curl -X PUT http://localhost:8080/inventario-app/api/productos/1 \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Cuaderno 100 hojas","descripcion":"Tapa dura","precio":9000,"stock":200,"proveedor":{"idProveedor":1}}'
```

### Historial de entregas por cliente
```bash
curl http://localhost:8080/inventario-app/api/entregas/cliente/1
```

