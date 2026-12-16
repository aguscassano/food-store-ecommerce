# Food Store — Frontend Web (Parte 1)

Aplicación web frontend para el sistema de gestión de pedidos de comida **Food Store**, desarrollada con **TypeScript**, **Vite**, **HTML5** y **CSS3**.

En esta iteración, la aplicación consume datos estáticos desde archivos `.json` ubicados en `public/data/` mediante `fetch()` y gestiona la sesión activa, el carrito de compras y las operaciones locales mediante `localStorage` y estado en memoria, dejando aislada la capa de acceso a datos para su futura integración con una API REST.

---

## Requisitos Previos

* **Node.js** (versión 18 o superior)
* **npm** (incluido con Node.js)

---

## Instalación y Ejecución

1. Ubicarse dentro de la carpeta `frontend/`:
   ```bash
   cd frontend
   ```
2. Instalar las dependencias del proyecto:
   ```bash
   npm install
   ```
3. Iniciar el servidor de desarrollo:
   ```bash
   npm run dev
   ```
4. Abrir en el navegador la URL local indicada por Vite (habitualmente `http://localhost:5173`).

---

## Credenciales de Prueba

Los usuarios iniciales se encuentran definidos en `public/data/usuarios.json`. Puede ingresar con las siguientes cuentas de prueba según el rol:

| Rol | Email | Contraseña | Acceso |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@food.com` | `admin123` | Panel de Administración (Dashboard, Categorías, Productos y Pedidos) |
| **USUARIO** | `cliente@food.com` | `cliente123` | Tienda (Catálogo, Detalle de producto, Carrito, Checkout y Mis Pedidos) |

*(Nota: También es posible registrar nuevos clientes desde la pantalla de **Registro**, a los cuales se les asigna automáticamente el rol `USUARIO`).*

---

## Configuración del Costo de Envío

En el módulo del carrito de compras (`src/pages/store/cart/`), el cálculo del monto final de cada orden responde a la fórmula:

$$\text{Total} = \text{Subtotal} + \text{Envío}$$

* **Valor de la constante de envío:** `$500.00` (valor fijo aplicado por pedido en la lógica de checkout del carrito).

---

## Estructura del Proyecto

```text
frontend/
├── index.html                  # Punto de entrada y redirección a Login
├── package.json                # Dependencias y scripts de Vite/TypeScript
├── tsconfig.json               # Configuración del compilador TypeScript
├── vite.config.ts              # Configuración multi-página de Vite
├── public/
│   └── data/                   # Fuente de datos simulada (JSON)
│       ├── categorias.json
│       ├── productos.json
│       ├── usuarios.json
│       └── pedidos.json
└── src/
    ├── main.ts
    ├── style.css               # Estilos globales de la aplicación
    ├── types/                  # Interfaces y tipos TypeScript
    ├── utils/                  # Helpers aislados (api/fetch, auth, carrito)
    └── pages/
        ├── auth/               # Login y Registro
        ├── store/              # Catálogo (home), Detalle de producto y Carrito
        ├── client/             # Historial de pedidos del cliente
        └── admin/              # Dashboard y CRUDs de Categorías, Productos y Pedidos
```

---

## Consideraciones Técnicas

* **Capa de datos desacoplada:** Todas las peticiones `fetch()` apuntan a `/data/*.json` desde `src/utils/api.ts`, lo que permite migrar a un backend REST reemplazando únicamente las rutas de origen.
* **Persistencia en navegador:** El carrito de compras y los nuevos pedidos generados durante la sesión se almacenan en `localStorage`, mientras que las altas, ediciones y bajas del panel de administración operan sobre el estado en memoria de la sesión actual.