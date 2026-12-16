# Food Store — Backend JPA + Hibernate + H2 (Parte 2)

Sistema de gestión de pedidos de comida **Food Store** desarrollado en **Java** utilizando **JPA (Jakarta Persistence)**, **Hibernate ORM** y base de datos **H2** persistida en archivo, con interacción completa a través de un menú de consola navegable.

## Requisitos Previos

* **Java JDK 17** o superior

* **Gradle** (o utilizar el wrapper `./gradlew` incluido en el proyecto)

## Instalación y Ejecución

1. Ubicarse dentro de la carpeta `backend/`:

   ```
   cd backend
   
   
   
   ```

2. Compilar el proyecto desde la línea de comandos:

   * **Linux / macOS:**

     ```
     ./gradlew build
     
     
     
     ```

   * **Windows:**

     ```
     gradlew.bat build
     
     
     
     ```

3. Ejecutar la aplicación de consola:

   * **Linux / macOS:**

     ```
     ./gradlew run --console=plain
     
     
     
     ```

   * **Windows:**

     ```
     gradlew.bat run --console=plain
     
     
     
     ```

## Configuración de Base de Datos

La configuración de persistencia se encuentra en `src/main/resources/META-INF/persistence.xml`:

* **Unidad de persistencia:** `foodstorePU`

* **Motor y modo:** H2 Database en archivo local (`jdbc:h2:file:./data/jpa_db`)

* **Usuario / Contraseña:** `sa` / *(vacío)*

* **Estrategia de esquema:** `hibernate.hbm2ddl.auto = update` (crea y actualiza las tablas automáticamente manteniendo los datos entre ejecuciones).

## Estructura de Paquetes

```
backend/
├── build.gradle
├── settings.gradle
└── src/main/
    ├── java/com/tp/jpa/
    │   ├── Main.java                       # Menú principal de consola y submenús
    │   ├── model/
    │   │   ├── Base.java                   # @MappedSuperclass (id, eliminado, createdAt)
    │   │   ├── Calculable.java             # Interfaz con calcularTotal()
    │   │   ├── Categoria.java
    │   │   ├── Producto.java
    │   │   ├── Usuario.java
    │   │   ├── Pedido.java
    │   │   ├── DetallePedido.java
    │   │   └── enums/
    │   │       ├── Rol.java                # ADMIN, USUARIO
    │   │       ├── EstadoPedido.java       # PENDIENTE, CONFIRMADO, TERMINADO, CANCELADO
    │   │       └── FormaPago.java          # TARJETA, TRANSFERENCIA, EFECTIVO
    │   ├── repository/
    │   │   ├── BaseRepository.java         # CRUD genérico con bajas lógicas
    │   │   ├── CategoriaRepository.java    # Consultas JPQL y alta de productos por categoría
    │   │   ├── ProductoRepository.java
    │   │   ├── UsuarioRepository.java      # Búsqueda por mail y pedidos por usuario
    │   │   └── PedidoRepository.java       # Búsqueda de pedidos por estado
    │   └── util/
    │       └── JPAUtil.java                # Singleton de EntityManagerFactory
    └── resources/META-INF/
        └── persistence.xml



```

## Flujo de Uso y Reglas de Negocio

Para operar el sistema por primera vez sobre una base de datos vacía, se recomienda seguir el orden natural del menú:

1. **Gestionar Categorías:** Crear al menos una categoría activa (el nombre es obligatorio; no se permite dar de baja una categoría que tenga productos activos).

2. **Gestionar Productos:** Dar de alta productos asociándolos a una categoría existente (validando precio $> 0$ y stock $\ge 0$).

3. **Gestionar Usuarios:** Registrar usuarios con rol `ADMIN` o `USUARIO` (validando unicidad de correo electrónico).

4. **Gestionar Pedidos:**

   * Seleccionar un usuario activo y una forma de pago (`TARJETA`, `TRANSFERENCIA` o `EFECTIVO`).

   * Agregar productos activos y disponibles verificando stock suficiente.

   * La confirmación se ejecuta en una **única transacción atómica** que revalida disponibilidad y stock, crea los `DetallePedido`, descuenta inventario, calcula el total y asocia el pedido al usuario (ejecutando `rollback` completo ante cualquier error).

   * La baja lógica de un pedido (`eliminado = true`) no restaura el stock descontado.

5. **Reportes:** Consultas JPQL tipadas para listar productos por categoría, pedidos por usuario, pedidos por estado y el total facturado (suma de pedidos en estado `TERMINADO`).

6. **Salir (Opción 0):** Cierra correctamente el `EntityManagerFactory` invocando `JPAUtil.close()`.