# Food Store — E-Commerce System

**Food Store** is a full-stack academic e-commerce project built as the capstone assignment (*Trabajo Práctico Integrador*) for **Programming III** in the *Tecnicatura Universitaria en Programación* program at **Universidad Tecnológica Nacional (UTN)**.

The repository is structured as **two independent, decoupled modules**:
- **Frontend:** A modular web storefront and admin dashboard built with **Vite** and **TypeScript**, consuming local static JSON data through an isolated `fetch` layer and persisting session/cart state in `localStorage`.
- **Backend:** A console-based management system built with **Java**, **JPA / Hibernate**, **Lombok**, and a file-based **H2** database, implementing unidirectional entity relationships, soft deletes, typed JPQL queries, and atomic transactions.

> **Demo Video (20 min walkthrough):** [Watch the full presentation here] (https://www.youtube.com/watch?v=Ja5hvkRs50Y)

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | Vite, TypeScript, HTML5, CSS3, Fetch API, `localStorage` |
| **Backend** | Java, Gradle (Wrapper), JPA, Hibernate, H2 Database, Lombok |
| **Architecture** | Modular SPA-style multi-page frontend · Layered console backend (Model, Repository, Util) |

---

## Project Structure

```text
food-store-ecommerce/
├── frontend/
│   ├── public/
│   │   └── data/                  # Static JSON datasets (categories, products, users, orders)
│   ├── src/
│   │   ├── types/                 # TypeScript domain interfaces
│   │   ├── utils/                 # Isolated fetch API layer, auth, and cart helpers
│   │   └── pages/                 # auth, store, client, and admin views
│   └── README.md                  # Module-specific documentation
├── backend/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/tp/jpa/
│   │       │   ├── model/         # Entities, Base (@MappedSuperclass), Calculable & enums
│   │       │   ├── repository/    # Generic BaseRepository & custom JPQL repositories
│   │       │   ├── util/          # JPAUtil (singleton EntityManagerFactory)
│   │       │   └── Main.java      # Interactive console menus & atomic order transaction
│   │       └── resources/
│   │           └── META-INF/
│   │               └── persistence.xml
│   ├── gradle/                    # Gradle Wrapper files
│   └── README.md                  # Module-specific documentation
├── .gitignore
└── README.md
```

---

## Key Features

### Frontend (`./frontend`)
- **Authentication & Role Guards:** Login and registration validating against `usuarios.json`, saving session state in `localStorage` (omitting passwords), and restricting protected routes by role (`ADMIN` vs. `USUARIO`).
- **Storefront Catalog:** Category sidebar filtering, real-time search by product name, and sorting by name or price.
- **Product Details:** Full description and stock-capped quantity selector before adding items to the cart.
- **Shopping Cart & Checkout:** Persistent `localStorage` cart with `-` / `+` quantity controls validated against real stock from `productos.json`, item removal, automatic recalculation of item subtotals, shipping (`COSTO_ENVIO`), and order total, plus payment method selection on checkout.
- **Client Order History:** Filtered view of the logged-in user's orders with status badges and a line-item detail modal.
- **Admin Dashboard:** Summary cards by status and entity count, in-memory CRUD for Categories and Products, and Order Management with status filtering and updates.

### Backend (`./backend`)
- **Interactive Console Menus:**
  1. **Categories:** Create, update (pressing `Enter` keeps current values), soft delete (blocked while active products exist), and list active records.
  2. **Products:** Create linked to an active category (`price > 0`, `stock >= 0`), update, soft delete, and list active products grouped by category.
  3. **Users:** Create (with unique email validation), update (validating uniqueness on email change), soft delete, list active users, and search by email without printing passwords.
  4. **Orders:** Multi-product order creation in a single atomic transaction, status transitions (`PENDIENTE`, `CONFIRMADO`, `TERMINADO`, `CANCELADO`), soft delete (without restoring stock), list active orders, and filter by user or status.
  5. **Reports:** Products by category, orders by user, orders by status, and total revenue calculated strictly from `TERMINADO` orders.
  0. **Exit:** Closes `EntityManagerFactory` cleanly via `JPAUtil.close()`.
- **Domain Model (`com.tp.jpa.model`):**
  - `Base` (`@MappedSuperclass` with `id`, `eliminado`, `createdAt`, and Lombok `@SuperBuilder`)
  - `Calculable` interface (`void calcularTotal()`)
  - Entities: `Categoria`, `Producto`, `Usuario`, `Pedido` (implements `Calculable`), `DetallePedido`
  - Enums: `Rol`, `EstadoPedido`, `FormaPago`
- **Repository Layer (`com.tp.jpa.repository`):**
  - `BaseRepository<T extends Base>` implementing `guardar` (`persist`/`merge`), `buscarPorId` (`Optional`), `listarActivos` (`eliminado = false`), and `eliminarLogico` (soft delete returning `false` if missing or already deleted).
  - `CategoriaRepository`: `buscarProductosPorCategoria(:catId)` and transactional `agregarProducto(...)`.
  - `ProductoRepository`: Inherits generic CRUD from `BaseRepository`.
  - `UsuarioRepository`: `buscarPorMail(:mail)` and `buscarPedidosPorUsuario(:uid)`.
  - `PedidoRepository`: `buscarPorEstado(:estado)`.

---

## Architectural Highlights

- **Decoupled Data Layer (Frontend):** All data loading is isolated inside `src/utils/api.ts` using asynchronous `fetch()` calls against `/data/*.json`. Migrating to a live REST API requires replacing only those endpoints rather than rewriting view logic.
- **Unidirectional JPA Relationships:** Entities map relationships strictly from the owning side via `@OneToMany` + `@JoinColumn` (`Categoria → Producto`, `Usuario → Pedido`, `Pedido → DetallePedido`, and `DetallePedido → Producto`), navigating collections through `JOIN` in JPQL queries.
- **Soft Deletes:** Physical `em.remove()` is never used. Records are flagged with `eliminado = true` to preserve historical integrity, while active queries explicitly filter `eliminado = false`.
- **Atomic Order Creation:** During console input, `Main.altaPedido()` buffers only product IDs and quantities in memory. On confirmation, it opens a single `EntityManager` and transaction to re-validate user activity, product availability, and stock, create `DetallePedido` lines, deduct stock, compute totals, and link the order to the `Usuario`—rolling back completely if any check fails.
- **JSON vs. JPA Schema Awareness:** Frontend JSON datasets represent relationships with flat IDs (`categoriaId`, `idUsuario`), whereas the JPA model owns collections on parent entities. Integrating both modules through a REST API would handle this mapping at the DTO/serialization layer.

---

## Getting Started

Clone the repository:

```bash
git clone [https://github.com/aguscassano/food-store-ecommerce.git](https://github.com/aguscassano/food-store-ecommerce.git)
cd food-store-ecommerce
```

### Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

Open the local URL printed by Vite (default: `http://localhost:5173`).

> See [`frontend/README.md`](./frontend/frontend_readme.md) for module details, shipping constant configuration, and dataset notes.

#### Demo Credentials (Frontend)
| Role | Email | Password |
| :--- | :--- | :--- |
| `ADMIN` | `admin@food.com` | `admin123` |
| `USUARIO` | `cliente@food.com` | `cliente123` |

*(Verify these match your local `frontend/public/data/usuarios.json`.)*

### Run the Backend

The backend uses an H2 file database configured in `persistence.xml` (`foodstorePU`, `jdbc:h2:file:./data/jpa_db`, `hbm2ddl.auto=update`). Tables are created automatically on first run inside `backend/data/`.

- **From IntelliJ IDEA:** Open the `backend/` folder as a Gradle project and run `com.tp.jpa.Main`.
- **From Terminal:** Inside `backend/`, run `./gradlew run` (or `gradlew.bat run` on Windows) if the Gradle `application` plugin is configured.

To reset the database for a clean demo, stop the application and delete the `backend/data/` folder.

> See [`backend/README.md`](./backend/backend_readme.md) for full backend documentation.


---

## Possible Next Steps

- Expose the backend repositories and business rules through a REST API (e.g., Spring Boot or Javalin) and point `frontend/src/utils/api.ts` to live endpoints.
- Replace plain-text demo credentials with hashed passwords and token-based authentication.
- Add automated unit and integration tests for transactional order logic and JPQL queries.

---

## Author

**Agustín Cassano**  
*Tecnicatura Universitaria en Programación (TUPaD) — UTN*