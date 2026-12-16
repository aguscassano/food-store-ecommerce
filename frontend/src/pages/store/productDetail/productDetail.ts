import { getProductos } from '../../../utils/api';
import type { Producto } from '../../../types';

const detailContainer = document.getElementById('detail-container') as HTMLElement;
const urlParams = new URLSearchParams(window.location.search);
const productId = Number(urlParams.get('id'));
const cartCountEl = document.getElementById('cart-count') as HTMLSpanElement;

function actualizarContadorCarrito() {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  const totalItems = carrito.reduce((acc: number, item: any) => acc + item.cantidad, 0);
  if (cartCountEl) {
    cartCountEl.innerText = `(${totalItems})`;
  }
}

async function cargarDetalle() {
  try {
    const productos = await getProductos();
    const producto = productos.find((p: Producto) => p.id === productId);

    if (!producto) {
      detailContainer.innerHTML = '<p>Producto no encontrado.</p>';
      return;
    }

    detailContainer.innerHTML = `
      <div class="detail-card">
        <img src="${producto.imagen}" alt="${producto.nombre}" class="detail-img" onerror="this.onerror=null; this.src='https://placehold.co/500x400?text=Sin+Imagen';">
        <div class="detail-info">
          <h2>${producto.nombre}</h2>
          <p>${producto.descripcion}</p>
          <h3 class="price">$${producto.precio.toFixed(2)}</h3>
          <p class="stock">Stock disponible: <span id="stock-disp">${producto.stock}</span></p>
          
          <div class="cart-controls">
            <input type="number" id="cantidad" value="1" min="1" max="${producto.stock}" class="qty-input">
            <button id="btn-add-cart" class="btn-primary" ${(!producto.disponible || producto.stock === 0) ? 'disabled' : ''}>
              Agregar al Carrito
            </button>
          </div>
          <p id="msg-confirmacion" class="msg-success" style="display: none;">¡Producto agregado!</p>
        </div>
      </div>
    `;

    document.getElementById('btn-add-cart')?.addEventListener('click', () => {
      const inputCantidad = document.getElementById('cantidad') as HTMLInputElement;
      const cantidad = parseInt(inputCantidad.value);

      if (cantidad > 0 && cantidad <= producto.stock) {
        agregarAlCarrito(producto, cantidad);
      }
    });

  } catch (error) {
    console.error('Error al cargar el detalle:', error);
  }
}

function agregarAlCarrito(producto: Producto, cantidad: number) {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  const itemExistente = carrito.find((item: any) => item.producto.id === producto.id);

  if (itemExistente) {
    itemExistente.cantidad += cantidad;
  } else {
    carrito.push({ producto, cantidad });
  }

  localStorage.setItem('carrito', JSON.stringify(carrito));
  localStorage.setItem('carrito', JSON.stringify(carrito));
  actualizarContadorCarrito(); // <-- Actualiza el número en el momento
  
  const msg = document.getElementById('msg-confirmacion');
  if (msg) {
    msg.style.display = 'block';
    setTimeout(() => msg.style.display = 'none', 3000);
  }
}

actualizarContadorCarrito();
cargarDetalle();