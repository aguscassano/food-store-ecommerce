import { getCategorias, getProductos } from '../../../utils/api';
import type { Categoria, Producto } from '../../../types';

const usuarioActual = localStorage.getItem('usuario');
if (!usuarioActual) {
  window.location.href = '/src/pages/auth/login/index.html';
}

document.getElementById('btn-logout')?.addEventListener('click', () => {
  localStorage.removeItem('usuario');
  window.location.href = '/src/pages/auth/login/index.html';
});

const gridProductos = document.getElementById('grid-productos') as HTMLDivElement;
const listaCategorias = document.getElementById('lista-categorias') as HTMLUListElement;
const inputBusqueda = document.getElementById('input-busqueda') as HTMLInputElement;
const selectOrden = document.getElementById('select-orden') as HTMLSelectElement;
const cartCountEl = document.getElementById('cart-count') as HTMLSpanElement;

// Estado en memoria para filtrar sin volver a hacer fetch
let todosLosProductos: Producto[] = [];
let categoriaSeleccionadaId: number | null = null;

function actualizarContadorCarrito() {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  const totalItems = carrito.reduce((acc: number, item: any) => acc + item.cantidad, 0);
  cartCountEl.innerText = `(${totalItems})`;
}

async function inicializarCatalogo() {
  actualizarContadorCarrito();

  try {
    const [categorias, productos] = await Promise.all([getCategorias(), getProductos()]);

    // Guardamos solo los válidos según regla de negocio
    todosLosProductos = productos.filter((p: Producto) => p.disponible && !p.eliminado);

    renderSidebarCategorias(categorias.filter((c: Categoria) => !c.eliminado));
    aplicarFiltrosYRenderizar();
  } catch (error) {
    console.error('Error al cargar el catálogo:', error);
  }
}

function renderSidebarCategorias(categorias: Categoria[]) {
  listaCategorias.innerHTML = '';

  // Opción para mostrar todas
  const liTodas = document.createElement('li');
  liTodas.innerHTML = `<a href="#" class="category-link active" data-id="">Todas las categorías</a>`;
  listaCategorias.appendChild(liTodas);

  categorias.forEach((cat: Categoria) => {
    const li = document.createElement('li');
    li.innerHTML = `<a href="#" class="category-link" data-id="${cat.id}">${cat.nombre}</a>`;
    listaCategorias.appendChild(li);
  });
}

// Delegación de clics en las categorías del sidebar
listaCategorias.addEventListener('click', (e) => {
  e.preventDefault();
  const target = e.target as HTMLElement;
  if (target.classList.contains('category-link')) {
    document.querySelectorAll('.category-link').forEach(el => el.classList.remove('active'));
    target.classList.add('active');

    const idAttr = target.getAttribute('data-id');
    categoriaSeleccionadaId = idAttr ? Number(idAttr) : null;
    aplicarFiltrosYRenderizar();
  }
});

function aplicarFiltrosYRenderizar() {
  const textoBusqueda = inputBusqueda.value.toLowerCase().trim();
  const criterioOrden = selectOrden.value;

  // 1. Filtrar por categoría (usando el objeto anidado categoria.id) y por texto
  let filtrados = todosLosProductos.filter(prod => {
    const coincideCategoria = categoriaSeleccionadaId === null || prod.categoria?.id === categoriaSeleccionadaId;
    const coincideTexto = prod.nombre.toLowerCase().includes(textoBusqueda);
    return coincideCategoria && coincideTexto;
  });

  // 2. Ordenar según selección
  if (criterioOrden === 'az') {
    filtrados.sort((a, b) => a.nombre.localeCompare(b.nombre));
  } else if (criterioOrden === 'za') {
    filtrados.sort((a, b) => b.nombre.localeCompare(a.nombre));
  } else if (criterioOrden === 'precio-asc') {
    filtrados.sort((a, b) => a.precio - b.precio);
  } else if (criterioOrden === 'precio-desc') {
    filtrados.sort((a, b) => b.precio - a.precio);
  }

  renderProductos(filtrados);
}

function renderProductos(lista: Producto[]) {
  gridProductos.innerHTML = '';

  if (lista.length === 0) {
    gridProductos.innerHTML = '<p>No se encontraron productos con esos filtros.</p>';
    return;
  }

  lista.forEach((prod: Producto) => {
    const card = document.createElement('div');
    card.classList.add('product-card');

    card.innerHTML = `
      <img src="${prod.imagen}" alt="${prod.nombre}" class="product-img" onerror="this.onerror=null; this.src='https://placehold.co/400x300?text=Sin+Imagen';">
      <span class="product-category">${prod.categoria?.nombre || ''}</span>
      <h4 class="product-title">${prod.nombre}</h4>
      <p class="product-desc">${prod.descripcion}</p>
      <p class="product-price">$${prod.precio.toFixed(2)}</p>
      <span class="badge badge-disponible">Disponible</span>
      <button onclick="window.location.href='/src/pages/store/productDetail/index.html?id=${prod.id}'" class="btn-detail">
        Ver Detalle
      </button>
    `;
    gridProductos.appendChild(card);
  });
}

// Eventos en tiempo real
inputBusqueda.addEventListener('input', aplicarFiltrosYRenderizar);
selectOrden.addEventListener('change', aplicarFiltrosYRenderizar);

inicializarCatalogo();