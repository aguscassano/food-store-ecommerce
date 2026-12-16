package com.tp.jpa;

import com.tp.jpa.model.*;
import com.tp.jpa.model.enums.EstadoPedido;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.model.enums.Rol;
import com.tp.jpa.repository.CategoriaRepository;
import com.tp.jpa.repository.PedidoRepository;
import com.tp.jpa.repository.ProductoRepository;
import com.tp.jpa.repository.UsuarioRepository;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Scanner;

/**
 * Clase principal: menú de consola del sistema Food Store.
 * Orden de uso natural: Categorías -> Productos -> Usuarios -> Pedidos.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    // Clase auxiliar para acumular ítems en memoria antes de abrir la transacción del pedido
    private static class ItemPedidoTemp {
        Long idProducto;
        int cantidad;

        ItemPedidoTemp(Long idProducto, int cantidad) {
            this.idProducto = idProducto;
            this.cantidad = cantidad;
        }
    }

    public static void main(String[] args) {
        boolean salir = false;
        while (!salir) {
            System.out.println();
            System.out.println("===== FOOD STORE - MENÚ PRINCIPAL =====");
            System.out.println("1. Gestionar Categorías");
            System.out.println("2. Gestionar Productos");
            System.out.println("3. Gestionar Usuarios");
            System.out.println("4. Gestionar Pedidos");
            System.out.println("5. Reportes");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();
            switch (op) {
                case "1": menuCategorias(); break;
                case "2": menuProductos(); break;
                case "3": menuUsuarios(); break;
                case "4": menuPedidos(); break;
                case "5": menuReportes(); break;
                case "0": salir = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
        JPAUtil.close();
        System.out.println("Aplicación finalizada.");
    }

    // ── 1. Submenú Categorías ────────────────────────────────────

    private static void menuCategorias() {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("--- GESTIÓN DE CATEGORÍAS ---");
            System.out.println("1. Alta de categoría");
            System.out.println("2. Modificar categoría");
            System.out.println("3. Baja lógica de categoría");
            System.out.println("4. Listado de categorías activas");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": altaCategoria(); break;
                case "2": modificarCategoria(); break;
                case "3": bajaCategoria(); break;
                case "4": listarCategorias(); break;
                case "0": volver = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void altaCategoria() {
        System.out.print("Nombre de la categoría (obligatorio): ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Error: el nombre de la categoría no puede estar vacío.");
            return;
        }

        System.out.print("Descripción (opcional): ");
        String descripcion = sc.nextLine().trim();

        Categoria nueva = Categoria.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .build();

        Categoria guardada = categoriaRepo.guardar(nueva);
        System.out.println("Categoría creada exitosamente con ID: " + guardada.getId());
    }

    private static void modificarCategoria() {
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) {
            System.out.println("No hay categorías activas para modificar.");
            return;
        }
        listarCategorias();

        Long id = leerLong("Ingrese el ID de la categoría a modificar: ");
        if (id == null) return;

        Optional<Categoria> optCat = categoriaRepo.buscarPorId(id);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: no existe una categoría activa con ID " + id);
            return;
        }

        Categoria cat = optCat.get();
        System.out.println("Valores actuales -> Nombre: " + cat.getNombre() + " | Descripción: " + cat.getDescripcion());

        System.out.print("Nuevo nombre (Enter para conservar '" + cat.getNombre() + "'): ");
        String nuevoNombre = sc.nextLine().trim();
        if (!nuevoNombre.isEmpty()) {
            cat.setNombre(nuevoNombre);
        }

        System.out.print("Nueva descripción (Enter para conservar '" + cat.getDescripcion() + "'): ");
        String nuevaDesc = sc.nextLine().trim();
        if (!nuevaDesc.isEmpty()) {
            cat.setDescripcion(nuevaDesc);
        }

        categoriaRepo.guardar(cat);
        System.out.println("Categoría ID " + cat.getId() + " actualizada correctamente.");
    }

    private static void bajaCategoria() {
        if (categoriaRepo.listarActivos().isEmpty()) {
            System.out.println("No hay categorías activas para dar de baja.");
            return;
        }
        listarCategorias();

        Long id = leerLong("Ingrese el ID de la categoría a dar de baja: ");
        if (id == null) return;

        Optional<Categoria> optCat = categoriaRepo.buscarPorId(id);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: la categoría no existe o ya se encuentra dada de baja.");
            return;
        }

        // Verificar que no tenga productos activos antes de dar de baja
        List<Producto> productosActivos = categoriaRepo.buscarProductosPorCategoria(id);
        if (!productosActivos.isEmpty()) {
            System.out.println("Error: no se puede dar de baja la categoría porque tiene "
                    + productosActivos.size() + " producto(s) activo(s). Debe dar de baja sus productos primero.");
            return;
        }

        boolean eliminada = categoriaRepo.eliminarLogico(id);
        if (eliminada) {
            System.out.println("Categoría '" + optCat.get().getNombre() + "' dada de baja lógicamente.");
        } else {
            System.out.println("Error: no se pudo dar de baja la categoría.");
        }
    }

    private static void listarCategorias() {
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) {
            System.out.println("No hay categorías activas registradas.");
            return;
        }
        System.out.println("\n--- Categorías Activas ---");
        for (Categoria c : activas) {
            System.out.printf("ID: %d | Nombre: %s | Descripción: %s%n",
                    c.getId(), c.getNombre(), c.getDescripcion() != null ? c.getDescripcion() : "-");
        }
    }

    // ── 2. Submenú Productos ─────────────────────────────────────

    private static void menuProductos() {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("--- GESTIÓN DE PRODUCTOS ---");
            System.out.println("1. Alta de producto");
            System.out.println("2. Modificar producto");
            System.out.println("3. Baja lógica de producto");
            System.out.println("4. Listado de productos activos (por categoría)");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": altaProducto(); break;
                case "2": modificarProducto(); break;
                case "3": bajaProducto(); break;
                case "4": listarProductos(); break;
                case "0": volver = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void altaProducto() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("Error: no existen categorías activas. Cree al menos una categoría antes de cargar productos.");
            return;
        }

        listarCategorias();
        Long idCategoria = leerLong("Seleccione el ID de la categoría para el producto: ");
        if (idCategoria == null) return;

        Optional<Categoria> optCat = categoriaRepo.buscarPorId(idCategoria);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: categoría no encontrada o dada de baja.");
            return;
        }

        System.out.print("Nombre del producto (obligatorio): ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) {
            System.out.println("Error: el nombre del producto es obligatorio.");
            return;
        }

        System.out.print("Descripción (opcional): ");
        String descripcion = sc.nextLine().trim();

        Double precio = leerDouble("Precio (mayor a 0): ");
        if (precio == null || precio <= 0) {
            System.out.println("Error: el precio debe ser un número mayor a 0.");
            return;
        }

        Integer stock = leerInt("Stock inicial (mayor o igual a 0): ");
        if (stock == null || stock < 0) {
            System.out.println("Error: el stock debe ser un entero mayor o igual a 0.");
            return;
        }

        System.out.print("URL de imagen (opcional): ");
        String imagen = sc.nextLine().trim();

        System.out.print("¿Disponible para la venta? (S/N, Enter = S): ");
        String dispStr = sc.nextLine().trim();
        boolean disponible = !dispStr.equalsIgnoreCase("N");

        Producto nuevo = Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .stock(stock)
                .imagen(imagen)
                .disponible(disponible)
                .build();

        try {
            Producto guardado = categoriaRepo.agregarProducto(idCategoria, nuevo);
            System.out.println("Producto creado con ID: " + guardado.getId()
                    + " | Asignado a categoría: " + optCat.get().getNombre());
        } catch (RuntimeException e) {
            System.out.println("Error al guardar el producto: " + e.getMessage());
        }
    }

    private static void modificarProducto() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay productos activos para modificar.");
            return;
        }

        System.out.println("\n--- Productos Activos ---");
        for (Producto p : activos) {
            System.out.printf(Locale.US, "ID: %d | %s | Precio: $%.2f | Stock: %d%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock());
        }

        Long id = leerLong("Ingrese el ID del producto a modificar: ");
        if (id == null) return;

        Optional<Producto> optProd = productoRepo.buscarPorId(id);
        if (optProd.isEmpty() || optProd.get().isEliminado()) {
            System.out.println("Error: no existe un producto activo con ID " + id);
            return;
        }

        Producto prod = optProd.get();
        System.out.printf(Locale.US, "Valores actuales -> Nombre: %s | Precio: $%.2f | Stock: %d%n",
                prod.getNombre(), prod.getPrecio(), prod.getStock());

        System.out.print("Nuevo nombre (Enter para conservar '" + prod.getNombre() + "'): ");
        String nuevoNombre = sc.nextLine().trim();
        if (!nuevoNombre.isEmpty()) {
            prod.setNombre(nuevoNombre);
        }

        System.out.print("Nuevo precio (Enter para conservar " + prod.getPrecio() + "): ");
        String precioStr = sc.nextLine().trim();
        if (!precioStr.isEmpty()) {
            try {
                double nuevoPrecio = Double.parseDouble(precioStr);
                if (nuevoPrecio <= 0) {
                    System.out.println("Error: el precio debe ser mayor a 0. Operación cancelada.");
                    return;
                }
                prod.setPrecio(nuevoPrecio);
            } catch (NumberFormatException e) {
                System.out.println("Error: formato de precio inválido. Operación cancelada.");
                return;
            }
        }

        System.out.print("Nuevo stock (Enter para conservar " + prod.getStock() + "): ");
        String stockStr = sc.nextLine().trim();
        if (!stockStr.isEmpty()) {
            try {
                int nuevoStock = Integer.parseInt(stockStr);
                if (nuevoStock < 0) {
                    System.out.println("Error: el stock no puede ser negativo. Operación cancelada.");
                    return;
                }
                prod.setStock(nuevoStock);
            } catch (NumberFormatException e) {
                System.out.println("Error: formato de stock inválido. Operación cancelada.");
                return;
            }
        }

        productoRepo.guardar(prod);
        System.out.println("Producto ID " + prod.getId() + " actualizado correctamente.");
    }

    private static void bajaProducto() {
        List<Producto> activos = productoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay productos activos para dar de baja.");
            return;
        }

        System.out.println("\n--- Productos Activos ---");
        for (Producto p : activos) {
            String disp = Boolean.TRUE.equals(p.getDisponible()) ? "Disponible" : "No disponible";
            System.out.printf(Locale.US, "ID: %d | %s | Precio: $%.2f | Stock: %d | %s%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), disp);
        }

        Long id = leerLong("Ingrese el ID del producto a dar de baja: ");
        if (id == null) return;

        Optional<Producto> optProd = productoRepo.buscarPorId(id);
        if (optProd.isEmpty() || optProd.get().isEliminado()) {
            System.out.println("Error: el producto no existe o ya se encuentra dado de baja.");
            return;
        }

        boolean eliminado = productoRepo.eliminarLogico(id);
        if (eliminado) {
            System.out.println("Producto '" + optProd.get().getNombre() + "' dado de baja lógicamente.");
        } else {
            System.out.println("Error: no se pudo dar de baja el producto.");
        }
    }

    private static void listarProductos() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorías ni productos activos registrados.");
            return;
        }

        System.out.println("\n--- Listado de Productos Activos por Categoría ---");
        boolean hayProductos = false;
        for (Categoria cat : categorias) {
            List<Producto> prods = categoriaRepo.buscarProductosPorCategoria(cat.getId());
            for (Producto p : prods) {
                hayProductos = true;
                String dispTexto = Boolean.TRUE.equals(p.getDisponible()) ? "Disponible" : "No disponible";
                System.out.printf(Locale.US, "ID: %d | %s | Precio: $%.2f | Stock: %d | Estado: %s | Categoría: %s%n",
                        p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), dispTexto, cat.getNombre());
            }
        }
        if (!hayProductos) {
            System.out.println("No hay productos activos asociados a categorías.");
        }
    }

    // ── 3. Submenú Usuarios ──────────────────────────────────────

    private static void menuUsuarios() {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("--- GESTIÓN DE USUARIOS ---");
            System.out.println("1. Alta de usuario");
            System.out.println("2. Modificar usuario");
            System.out.println("3. Baja lógica de usuario");
            System.out.println("4. Listado de usuarios activos");
            System.out.println("5. Buscar usuario por mail");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": altaUsuario(); break;
                case "2": modificarUsuario(); break;
                case "3": bajaUsuario(); break;
                case "4": listarUsuarios(); break;
                case "5": buscarUsuarioPorMail(); break;
                case "0": volver = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void altaUsuario() {
        System.out.print("Nombre (obligatorio): ");
        String nombre = sc.nextLine().trim();
        System.out.print("Apellido (obligatorio): ");
        String apellido = sc.nextLine().trim();
        System.out.print("Mail (obligatorio): ");
        String mail = sc.nextLine().trim();

        if (nombre.isEmpty() || apellido.isEmpty() || mail.isEmpty()) {
            System.out.println("Error: nombre, apellido y mail son obligatorios.");
            return;
        }

        if (usuarioRepo.buscarPorMail(mail).isPresent()) {
            System.out.println("Error: ya existe un usuario activo registrado con el mail '" + mail + "'.");
            return;
        }

        System.out.print("Celular (opcional): ");
        String celular = sc.nextLine().trim();

        System.out.print("Contraseña (obligatorio): ");
        String contrasena = sc.nextLine().trim();
        if (contrasena.isEmpty()) {
            System.out.println("Error: la contraseña no puede estar vacía.");
            return;
        }

        Rol rol = seleccionarRol();
        if (rol == null) return;

        Usuario nuevo = Usuario.builder()
                .nombre(nombre)
                .apellido(apellido)
                .mail(mail)
                .celular(celular)
                .contrasena(contrasena)
                .rol(rol)
                .build();

        Usuario guardado = usuarioRepo.guardar(nuevo);
        System.out.println("Usuario creado exitosamente con ID: " + guardado.getId());
    }

    private static void modificarUsuario() {
        List<Usuario> activos = usuarioRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay usuarios activos para modificar.");
            return;
        }
        listarUsuarios();

        Long id = leerLong("Ingrese el ID del usuario a modificar: ");
        if (id == null) return;

        Optional<Usuario> optUser = usuarioRepo.buscarPorId(id);
        if (optUser.isEmpty() || optUser.get().isEliminado()) {
            System.out.println("Error: no existe un usuario activo con ID " + id);
            return;
        }

        Usuario u = optUser.get();
        System.out.println("Valores actuales -> Nombre: " + u.getNombre()
                + " | Apellido: " + u.getApellido()
                + " | Mail: " + u.getMail()
                + " | Celular: " + u.getCelular());

        System.out.print("Nuevo nombre (Enter para conservar '" + u.getNombre() + "'): ");
        String nombre = sc.nextLine().trim();
        if (!nombre.isEmpty()) u.setNombre(nombre);

        System.out.print("Nuevo apellido (Enter para conservar '" + u.getApellido() + "'): ");
        String apellido = sc.nextLine().trim();
        if (!apellido.isEmpty()) u.setApellido(apellido);

        System.out.print("Nuevo mail (Enter para conservar '" + u.getMail() + "'): ");
        String nuevoMail = sc.nextLine().trim();
        if (!nuevoMail.isEmpty() && !nuevoMail.equalsIgnoreCase(u.getMail())) {
            Optional<Usuario> existente = usuarioRepo.buscarPorMail(nuevoMail);
            if (existente.isPresent() && !existente.get().getId().equals(u.getId())) {
                System.out.println("Error: el mail '" + nuevoMail + "' ya está en uso por otro usuario activo.");
                return;
            }
            u.setMail(nuevoMail);
        }

        System.out.print("Nuevo celular (Enter para conservar '" + u.getCelular() + "'): ");
        String celular = sc.nextLine().trim();
        if (!celular.isEmpty()) u.setCelular(celular);

        System.out.print("Nueva contraseña (Enter para conservar la actual): ");
        String pass = sc.nextLine().trim();
        if (!pass.isEmpty()) u.setContrasena(pass);

        usuarioRepo.guardar(u);
        System.out.println("Usuario ID " + u.getId() + " actualizado correctamente.");
    }

    private static void bajaUsuario() {
        if (usuarioRepo.listarActivos().isEmpty()) {
            System.out.println("No hay usuarios activos para dar de baja.");
            return;
        }
        listarUsuarios();

        Long id = leerLong("Ingrese el ID del usuario a dar de baja: ");
        if (id == null) return;

        Optional<Usuario> optUser = usuarioRepo.buscarPorId(id);
        if (optUser.isEmpty() || optUser.get().isEliminado()) {
            System.out.println("Error: el usuario no existe o ya se encuentra dado de baja.");
            return;
        }

        boolean eliminado = usuarioRepo.eliminarLogico(id);
        if (eliminado) {
            System.out.println("Usuario '" + optUser.get().getNombre() + " " + optUser.get().getApellido()
                    + "' dado de baja lógicamente.");
        } else {
            System.out.println("Error: no se pudo dar de baja el usuario.");
        }
    }

    private static void listarUsuarios() {
        List<Usuario> activos = usuarioRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay usuarios activos registrados.");
            return;
        }
        System.out.println("\n--- Usuarios Activos ---");
        for (Usuario u : activos) {
            System.out.printf("ID: %d | %s %s | Mail: %s | Rol: %s%n",
                    u.getId(), u.getNombre(), u.getApellido(), u.getMail(), u.getRol());
        }
    }

    private static void buscarUsuarioPorMail() {
        System.out.print("Ingrese el mail a buscar: ");
        String mail = sc.nextLine().trim();
        if (mail.isEmpty()) {
            System.out.println("Error: debe ingresar un mail.");
            return;
        }

        Optional<Usuario> optUser = usuarioRepo.buscarPorMail(mail);
        if (optUser.isPresent()) {
            Usuario u = optUser.get();
            System.out.println("\n--- Usuario Encontrado ---");
            System.out.println("ID: " + u.getId());
            System.out.println("Nombre completo: " + u.getNombre() + " " + u.getApellido());
            System.out.println("Mail: " + u.getMail());
            System.out.println("Celular: " + (u.getCelular() != null && !u.getCelular().isEmpty() ? u.getCelular() : "-"));
            System.out.println("Rol: " + u.getRol());
        } else {
            System.out.println("No existe ningún usuario activo con el mail '" + mail + "'.");
        }
    }

    // ── 4. Submenú Pedidos ───────────────────────────────────────

    private static void menuPedidos() {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("--- GESTIÓN DE PEDIDOS ---");
            System.out.println("1. Alta de pedido");
            System.out.println("2. Cambiar estado de pedido");
            System.out.println("3. Baja lógica de pedido");
            System.out.println("4. Listado de pedidos activos");
            System.out.println("5. Pedidos por usuario");
            System.out.println("6. Pedidos por estado");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": altaPedido(); break;
                case "2": cambiarEstadoPedido(); break;
                case "3": bajaPedido(); break;
                case "4": listarPedidos(); break;
                case "5": listarPedidosPorUsuario(); break;
                case "6": listarPedidosPorEstado(); break;
                case "0": volver = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void altaPedido() {
        List<Usuario> usuariosActivos = usuarioRepo.listarActivos();
        if (usuariosActivos.isEmpty()) {
            System.out.println("Error: no existen usuarios activos. Cree al menos un usuario antes de registrar un pedido.");
            return;
        }

        listarUsuarios();
        Long idUsuario = leerLong("Seleccione el ID del usuario cliente: ");
        if (idUsuario == null) return;

        Optional<Usuario> optUser = usuarioRepo.buscarPorId(idUsuario);
        if (optUser.isEmpty() || optUser.get().isEliminado()) {
            System.out.println("Error: usuario no encontrado o dado de baja.");
            return;
        }

        FormaPago formaPago = seleccionarFormaPago();
        if (formaPago == null) return;

        // Lista temporal de ítems en memoria (solo ID y cantidad)
        List<ItemPedidoTemp> itemsTemp = new ArrayList<>();
        boolean agregarMas = true;

        while (agregarMas) {
            List<Producto> productosActivos = productoRepo.listarActivos();
            if (productosActivos.isEmpty()) {
                System.out.println("No hay productos activos disponibles en el catálogo.");
                break;
            }

            System.out.println("\n--- Catálogo de Productos Activos ---");
            for (Producto p : productosActivos) {
                String disp = Boolean.TRUE.equals(p.getDisponible()) ? "Sí" : "No";
                System.out.printf(Locale.US, "ID: %d | %s | Precio: $%.2f | Stock: %d | Disponible: %s%n",
                        p.getId(), p.getNombre(), p.getPrecio(), p.getStock(), disp);
            }

            Long idProd = leerLong("Ingrese el ID del producto a agregar: ");
            if (idProd == null) continue;

            Optional<Producto> optProd = productoRepo.buscarPorId(idProd);
            if (optProd.isEmpty() || optProd.get().isEliminado()) {
                System.out.println("Error: producto no encontrado o dado de baja.");
            } else {
                Producto prod = optProd.get();
                if (!Boolean.TRUE.equals(prod.getDisponible())) {
                    System.out.println("Error: el producto '" + prod.getNombre() + "' no está disponible para la venta.");
                } else {
                    Integer cantidad = leerInt("Cantidad (mayor a 0): ");
                    if (cantidad == null || cantidad <= 0) {
                        System.out.println("Error: la cantidad debe ser mayor a 0.");
                    } else {
                        // Calcular cantidad ya acumulada si el producto ya estaba en la lista temporal
                        ItemPedidoTemp existente = itemsTemp.stream()
                                .filter(i -> i.idProducto.equals(idProd))
                                .findFirst()
                                .orElse(null);
                        int cantidadPrevia = existente != null ? existente.cantidad : 0;

                        if (prod.getStock() < (cantidadPrevia + cantidad)) {
                            System.out.println("Error: stock insuficiente para '" + prod.getNombre()
                                    + "'. Stock disponible: " + prod.getStock()
                                    + (cantidadPrevia > 0 ? " (ya agregaste " + cantidadPrevia + ")" : ""));
                        } else {
                            if (existente != null) {
                                existente.cantidad += cantidad;
                            } else {
                                itemsTemp.add(new ItemPedidoTemp(idProd, cantidad));
                            }
                            System.out.println("Ítem agregado a la orden.");
                        }
                    }
                }
            }

            System.out.print("¿Desea agregar otro producto al pedido? (S/N): ");
            String resp = sc.nextLine().trim();
            agregarMas = resp.equalsIgnoreCase("S");
        }

        if (itemsTemp.isEmpty()) {
            System.out.println("Error: el pedido debe tener al menos un detalle. Operación cancelada.");
            return;
        }

        // Ejecución en una ÚNICA transacción atómica
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Usuario usuarioManaged = em.find(Usuario.class, idUsuario);
            if (usuarioManaged == null || usuarioManaged.isEliminado()) {
                throw new IllegalStateException("El usuario seleccionado ya no se encuentra activo.");
            }

            Pedido pedido = Pedido.builder()
                    .fecha(LocalDate.now())
                    .estado(EstadoPedido.PENDIENTE)
                    .formaPago(formaPago)
                    .build();

            for (ItemPedidoTemp item : itemsTemp) {
                Producto prodManaged = em.find(Producto.class, item.idProducto);
                if (prodManaged == null || prodManaged.isEliminado()) {
                    throw new IllegalStateException("El producto ID " + item.idProducto + " no existe o fue dado de baja.");
                }
                if (!Boolean.TRUE.equals(prodManaged.getDisponible())) {
                    throw new IllegalStateException("El producto '" + prodManaged.getNombre() + "' dejó de estar disponible.");
                }
                if (prodManaged.getStock() < item.cantidad) {
                    throw new IllegalStateException("Stock insuficiente para '" + prodManaged.getNombre()
                            + "' (disponible: " + prodManaged.getStock() + ").");
                }

                pedido.addDetallePedido(item.cantidad, prodManaged);
                prodManaged.setStock(prodManaged.getStock() - item.cantidad);
            }

            pedido.calcularTotal();
            em.persist(pedido);
            usuarioManaged.getPedidos().add(pedido);

            tx.commit();

            // Mostrar resumen completo de confirmación
            System.out.println("\n===== PEDIDO CONFIRMADO EXITOSAMENTE =====");
            System.out.println("ID Pedido: " + pedido.getId());
            System.out.println("Fecha: " + pedido.getFecha());
            System.out.println("Cliente: " + usuarioManaged.getNombre() + " " + usuarioManaged.getApellido());
            System.out.println("Forma de Pago: " + pedido.getFormaPago());
            System.out.println("Estado: " + pedido.getEstado());
            System.out.println("Detalle de productos:");
            for (DetallePedido det : pedido.getDetalles()) {
                System.out.printf(Locale.US, "  - %dx %s -> Subtotal: $%.2f%n",
                        det.getCantidad(), det.getProducto().getNombre(), det.getSubtotal());
            }
            System.out.printf(Locale.US, "TOTAL DEL PEDIDO: $%.2f%n", pedido.getTotal());

        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            System.out.println("Error al procesar el pedido (transacción revertida): " + e.getMessage());
        } finally {
            em.close();
        }
    }

    private static void cambiarEstadoPedido() {
        if (pedidoRepo.listarActivos().isEmpty()) {
            System.out.println("No hay pedidos activos para modificar.");
            return;
        }
        listarPedidos();

        Long id = leerLong("Ingrese el ID del pedido: ");
        if (id == null) return;

        Optional<Pedido> optPed = pedidoRepo.buscarPorId(id);
        if (optPed.isEmpty() || optPed.get().isEliminado()) {
            System.out.println("Error: no existe un pedido activo con ID " + id);
            return;
        }

        Pedido pedido = optPed.get();
        System.out.println("Estado actual del pedido #" + pedido.getId() + ": " + pedido.getEstado());

        EstadoPedido nuevoEstado = seleccionarEstadoPedido();
        if (nuevoEstado == null) return;

        pedido.setEstado(nuevoEstado);
        pedidoRepo.guardar(pedido);
        System.out.println("Pedido #" + pedido.getId() + " actualizado al estado: " + pedido.getEstado());
    }

    private static void bajaPedido() {
        if (pedidoRepo.listarActivos().isEmpty()) {
            System.out.println("No hay pedidos activos para dar de baja.");
            return;
        }
        listarPedidos();

        Long id = leerLong("Ingrese el ID del pedido a dar de baja: ");
        if (id == null) return;

        Optional<Pedido> optPed = pedidoRepo.buscarPorId(id);
        if (optPed.isEmpty() || optPed.get().isEliminado()) {
            System.out.println("Error: el pedido no existe o ya se encuentra dado de baja.");
            return;
        }

        double totalPedido = optPed.get().getTotal() != null ? optPed.get().getTotal() : 0.0;
        boolean eliminado = pedidoRepo.eliminarLogico(id);
        if (eliminado) {
            System.out.printf(Locale.US, "Pedido #%d (Total: $%.2f) dado de baja lógicamente.%n", id, totalPedido);
        } else {
            System.out.println("Error: no se pudo dar de baja el pedido.");
        }
    }

    private static void listarPedidos() {
        List<Pedido> activos = pedidoRepo.listarActivos();
        if (activos.isEmpty()) {
            System.out.println("No hay pedidos activos registrados.");
            return;
        }
        System.out.println("\n--- Listado de Pedidos Activos ---");
        for (Pedido p : activos) {
            System.out.printf(Locale.US, "ID: %d | Fecha: %s | Estado: %s | Pago: %s | Total: $%.2f%n",
                    p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(), p.getTotal());
        }
    }

    private static void listarPedidosPorUsuario() {
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos registrados.");
            return;
        }
        listarUsuarios();

        Long idUsuario = leerLong("Seleccione el ID del usuario: ");
        if (idUsuario == null) return;

        Optional<Usuario> optUser = usuarioRepo.buscarPorId(idUsuario);
        if (optUser.isEmpty() || optUser.get().isEliminado()) {
            System.out.println("Error: usuario no encontrado o dado de baja.");
            return;
        }

        Usuario u = optUser.get();
        List<Pedido> pedidos = usuarioRepo.buscarPedidosPorUsuario(idUsuario);
        System.out.println("\n--- Pedidos de " + u.getNombre() + " " + u.getApellido() + " ---");
        if (pedidos.isEmpty()) {
            System.out.println("El usuario no posee pedidos activos.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.printf(Locale.US, "ID: %d | Fecha: %s | Estado: %s | Total: $%.2f%n",
                    p.getId(), p.getFecha(), p.getEstado(), p.getTotal());
        }
    }

    private static void listarPedidosPorEstado() {
        EstadoPedido estado = seleccionarEstadoPedido();
        if (estado == null) return;

        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(estado);
        System.out.println("\n--- Pedidos con Estado " + estado + " ---");
        if (pedidos.isEmpty()) {
            System.out.println("No hay pedidos activos en estado " + estado + ".");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.printf(Locale.US, "ID: %d | Fecha: %s | Pago: %s | Total: $%.2f%n",
                    p.getId(), p.getFecha(), p.getFormaPago(), p.getTotal());
        }
    }

    // ── 5. Submenú Reportes ──────────────────────────────────────

    private static void menuReportes() {
        boolean volver = false;
        while (!volver) {
            System.out.println();
            System.out.println("--- REPORTES DEL SISTEMA ---");
            System.out.println("1. Productos por categoría");
            System.out.println("2. Pedidos por usuario");
            System.out.println("3. Pedidos por estado");
            System.out.println("4. Total facturado (Pedidos TERMINADOS)");
            System.out.println("0. Volver");
            System.out.print("Opción: ");
            String op = sc.nextLine().trim();

            switch (op) {
                case "1": reporteProductosPorCategoria(); break;
                case "2": reportePedidosPorUsuario(); break;
                case "3": listarPedidosPorEstado(); break;
                case "4": reporteTotalFacturado(); break;
                case "0": volver = true; break;
                default: System.out.println("Opción inválida.");
            }
        }
    }

    private static void reporteProductosPorCategoria() {
        List<Categoria> categorias = categoriaRepo.listarActivos();
        if (categorias.isEmpty()) {
            System.out.println("No hay categorías activas registradas.");
            return;
        }
        listarCategorias();

        Long idCat = leerLong("Seleccione el ID de la categoría: ");
        if (idCat == null) return;

        Optional<Categoria> optCat = categoriaRepo.buscarPorId(idCat);
        if (optCat.isEmpty() || optCat.get().isEliminado()) {
            System.out.println("Error: categoría no encontrada o dada de baja.");
            return;
        }

        List<Producto> productos = categoriaRepo.buscarProductosPorCategoria(idCat);
        System.out.println("\n--- Productos en Categoría: " + optCat.get().getNombre() + " ---");
        if (productos.isEmpty()) {
            System.out.println("No hay productos activos en esta categoría.");
            return;
        }
        for (Producto p : productos) {
            System.out.printf(Locale.US, "ID: %d | %s | Precio: $%.2f | Stock: %d%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock());
        }
    }

    private static void reportePedidosPorUsuario() {
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios activos registrados.");
            return;
        }
        listarUsuarios();

        Long idUsuario = leerLong("Seleccione el ID del usuario: ");
        if (idUsuario == null) return;

        Optional<Usuario> optUser = usuarioRepo.buscarPorId(idUsuario);
        if (optUser.isEmpty() || optUser.get().isEliminado()) {
            System.out.println("Error: usuario no encontrado o dado de baja.");
            return;
        }

        List<Pedido> pedidos = usuarioRepo.buscarPedidosPorUsuario(idUsuario);
        System.out.println("\n--- Reporte de Pedidos de " + optUser.get().getNombre() + " " + optUser.get().getApellido() + " ---");
        if (pedidos.isEmpty()) {
            System.out.println("El usuario no posee pedidos activos.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.printf(Locale.US, "ID: %d | Fecha: %s | Estado: %s | Pago: %s | Total: $%.2f%n",
                    p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(), p.getTotal());
        }
    }

    private static void reporteTotalFacturado() {
        List<Pedido> terminados = pedidoRepo.buscarPorEstado(EstadoPedido.TERMINADO);
        double total = terminados.stream()
                .mapToDouble(p -> p.getTotal() != null ? p.getTotal() : 0.0)
                .sum();
        System.out.println(String.format(Locale.US, "Total facturado: $%.2f", total));
    }

    // ── Helpers de Entrada y Selección de Enums ──────────────────

    private static Long leerLong(String mensaje) {
        System.out.print(mensaje);
        try {
            return Long.parseLong(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: debe ingresar un número entero válido.");
            return null;
        }
    }

    private static Integer leerInt(String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: debe ingresar un número entero válido.");
            return null;
        }
    }

    private static Double leerDouble(String mensaje) {
        System.out.print(mensaje);
        try {
            return Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: debe ingresar un valor numérico válido.");
            return null;
        }
    }

    private static Rol seleccionarRol() {
        System.out.println("Seleccione el rol:");
        System.out.println("1. ADMIN");
        System.out.println("2. USUARIO");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();
        switch (op) {
            case "1": return Rol.ADMIN;
            case "2": return Rol.USUARIO;
            default:
                System.out.println("Error: opción de rol inválida.");
                return null;
        }
    }

    private static FormaPago seleccionarFormaPago() {
        System.out.println("Seleccione la forma de pago:");
        System.out.println("1. TARJETA");
        System.out.println("2. TRANSFERENCIA");
        System.out.println("3. EFECTIVO");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();
        switch (op) {
            case "1": return FormaPago.TARJETA;
            case "2": return FormaPago.TRANSFERENCIA;
            case "3": return FormaPago.EFECTIVO;
            default:
                System.out.println("Error: opción de forma de pago inválida.");
                return null;
        }
    }

    private static EstadoPedido seleccionarEstadoPedido() {
        System.out.println("Seleccione el estado del pedido:");
        System.out.println("1. PENDIENTE");
        System.out.println("2. CONFIRMADO");
        System.out.println("3. TERMINADO");
        System.out.println("4. CANCELADO");
        System.out.print("Opción: ");
        String op = sc.nextLine().trim();
        switch (op) {
            case "1": return EstadoPedido.PENDIENTE;
            case "2": return EstadoPedido.CONFIRMADO;
            case "3": return EstadoPedido.TERMINADO;
            case "4": return EstadoPedido.CANCELADO;
            default:
                System.out.println("Error: opción de estado inválida.");
                return null;
        }
    }
}