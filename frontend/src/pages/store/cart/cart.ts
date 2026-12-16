import type { Pedido, Producto } from '../../../types';

const cartItemsContainer = document.getElementById('cart-items') as HTMLDivElement;
const subtotalEl = document.getElementById('subtotal') as HTMLSpanElement;
const envioEl = document.getElementById('envio') as HTMLSpanElement;
const totalEl = document.getElementById('total') as HTMLSpanElement;
const checkoutForm = document.getElementById('checkout-form') as HTMLFormElement;

const COSTO_ENVIO = 500; // Valor fijo de envío para esta iteración
let productosCatalogo: Producto[] = [];

async function inicializarCarrito() {
  try {
    const response = await fetch('/data/productos.json');
    if (response.ok) {
      productosCatalogo = await response.json();
    }
  } catch (error) {
    console.error('Error al obtener el stock actualizado de productos:', error);
  }
  cargarCarrito();
}

function obtenerStockDisponible(item: any): number {
  const prodActualizado = productosCatalogo.find((p) => p.id === item.producto.id);
  if (prodActualizado && typeof prodActualizado.stock === 'number') {
    return prodActualizado.stock;
  }
  return typeof item.producto.stock === 'number' ? item.producto.stock : Infinity;
}

function cargarCarrito() {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  cartItemsContainer.innerHTML = '';
  let subtotal = 0;

  if (carrito.length === 0) {
    cartItemsContainer.innerHTML = '<p>Tu carrito está vacío.</p>';
    checkoutForm.style.display = 'none';
  } else {
    checkoutForm.style.display = 'block';

    carrito.forEach((item: any, index: number) => {
      const itemSubtotal = item.producto.precio * item.cantidad;
      subtotal += itemSubtotal;

      const stockMax = obtenerStockDisponible(item);
      const alcanzarMaxStock = item.cantidad >= stockMax;

      const div = document.createElement('div');
      div.className = 'cart-item-row';

      div.innerHTML = `
        <div class="cart-item-details">
          <h4>${item.producto.nombre}</h4>
          <p>Precio Unitario: $${item.producto.precio.toFixed(2)}</p>
          <p><strong>Subtotal: $${itemSubtotal.toFixed(2)}</strong></p>
        </div>
        <div class="cart-item-actions">
          <button
            type="button"
            class="btn-qty"
            onclick="cambiarCantidad(${index}, -1)"
            ${item.cantidad <= 1 ? 'disabled' : ''}
          >-</button>
          <span class="qty-count">${item.cantidad}</span>
          <button
            type="button"
            class="btn-qty"
            onclick="cambiarCantidad(${index}, 1)"
            ${alcanzarMaxStock ? 'disabled' : ''}
          >+</button>
          <button
            type="button"
            class="btn-delete"
            onclick="eliminarItem(${index})"
          >Eliminar</button>
        </div>
      `;
      cartItemsContainer.appendChild(div);
    });
  }

  const envioMostrar = subtotal > 0 ? COSTO_ENVIO : 0;
  const total = subtotal + envioMostrar;

  subtotalEl.innerText = subtotal.toFixed(2);
  envioEl.innerText = envioMostrar.toFixed(2);
  totalEl.innerText = total.toFixed(2);
}

// Función global para sumar o restar cantidad respetando el stock
(window as any).cambiarCantidad = (index: number, delta: number) => {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  const item = carrito[index];
  if (!item) return;

  const nuevaCantidad = item.cantidad + delta;
  if (nuevaCantidad < 1) return;

  const stockMax = obtenerStockDisponible(item);
  if (nuevaCantidad > stockMax) {
    alert(`Stock máximo alcanzado (${stockMax} unidades disponibles).`);
    return;
  }

  carrito[index].cantidad = nuevaCantidad;
  localStorage.setItem('carrito', JSON.stringify(carrito));
  cargarCarrito();
};

// Función global para eliminar desde el HTML inyectado
(window as any).eliminarItem = (index: number) => {
  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  carrito.splice(index, 1);
  localStorage.setItem('carrito', JSON.stringify(carrito));
  cargarCarrito();
};

checkoutForm.addEventListener('submit', (e) => {
  e.preventDefault();

  const carrito = JSON.parse(localStorage.getItem('carrito') || '[]');
  const usuario = JSON.parse(localStorage.getItem('usuario') || '{}');

  if (carrito.length === 0) return;

  const formaPago = (document.getElementById('forma-pago') as HTMLSelectElement).value;
  const total = parseFloat(totalEl.innerText);

  // Construcción del objeto pedido
  const nuevoPedido: Pedido = {
    id: Date.now(),
    fecha: new Date().toISOString().split('T')[0],
    estado: 'PENDIENTE',
    total: total,
    formaPago: formaPago as any,
    idUsuario: usuario.id,
    detalles: carrito.map((item: any) => ({
      idProducto: item.producto.id,
      cantidad: item.cantidad,
      subtotal: item.producto.precio * item.cantidad
    }))
  };

  // Persistir pedido en memoria local para la demo
  const pedidosLocales = JSON.parse(localStorage.getItem('mis_pedidos') || '[]');
  pedidosLocales.push(nuevoPedido);
  localStorage.setItem('mis_pedidos', JSON.stringify(pedidosLocales));

  // Limpiar carrito y redirigir
  localStorage.removeItem('carrito');
  alert('¡Pedido confirmado con éxito!');
  window.location.href = '../../client/orders/index.html';
});

inicializarCarrito();