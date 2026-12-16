import { getPedidos, getUsuarios, getProductos } from '../../../utils/api';
import type { Pedido, Usuario, Producto } from '../../../types';

// Validar acceso Admin
const usuarioStr = localStorage.getItem('usuario');
if (!usuarioStr || JSON.parse(usuarioStr).rol !== 'ADMIN') {
    window.location.href = '/src/pages/auth/login/index.html';
}

document.getElementById('btn-logout')?.addEventListener('click', () => {
    localStorage.removeItem('usuario');
    window.location.href = '/src/pages/auth/login/index.html';
});

// Elementos DOM
const listaPedidosEl = document.getElementById('lista-pedidos-admin') as HTMLDivElement;
const filtroEstadoSelect = document.getElementById('filtro-estado') as HTMLSelectElement;
const modal = document.getElementById('modal-pedido-admin') as HTMLDialogElement;
const formEstado = document.getElementById('form-estado-pedido') as HTMLFormElement;

// Estado en memoria
let pedidosEstado: Pedido[] = [];
let usuariosEstado: Usuario[] = [];
let productosEstado: Producto[] = [];

async function inicializar() {
    try {
        const [pedidosBase, usuarios, productos] = await Promise.all([
            getPedidos(),
            getUsuarios(),
            getProductos()
        ]);

        const pedidosLocales: Pedido[] = JSON.parse(localStorage.getItem('mis_pedidos') || '[]');

        // Unir base + locales y ordenar más recientes primero
        pedidosEstado = [...pedidosBase, ...pedidosLocales].sort(
            (a, b) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime()
        );

        usuariosEstado = usuarios;
        productosEstado = productos;

        renderPedidos();
    } catch (error) {
        console.error('Error al cargar gestión de pedidos:', error);
    }
}

function obtenerNombreCliente(pedido: any): string {
    // 1. Estructura real de pedidos.json (usuarioDto)
    if (pedido.usuarioDto?.nombre) {
        return `${pedido.usuarioDto.nombre} ${pedido.usuarioDto.apellido || ''}`.trim();
    }
    // 2. Pedidos creados en localStorage desde el carrito (idUsuario)
    const user = usuariosEstado.find(u => u.id === pedido.idUsuario);
    if (user) {
        return `${user.nombre} ${user.apellido || ''}`.trim();
    }
    // 3. Usuario actualmente logueado en sesión (si fue creado por registro)
    const sesion = JSON.parse(localStorage.getItem('usuario') || '{}');
    if (sesion.id === pedido.idUsuario && sesion.nombre) {
        return `${sesion.nombre} ${sesion.apellido || ''}`.trim();
    }
    return 'Cliente Desconocido';
}

function renderPedidos() {
    listaPedidosEl.innerHTML = '';
    const filtro = filtroEstadoSelect.value;

    const filtrados = filtro === 'TODOS'
        ? pedidosEstado
        : pedidosEstado.filter(p => p.estado === filtro);

    if (filtrados.length === 0) {
        listaPedidosEl.innerHTML = '<p>No hay pedidos que coincidan con el filtro seleccionado.</p>';
        return;
    }

    filtrados.forEach(pedido => {
        const card = document.createElement('div');
        card.className = 'order-card';
        card.innerHTML = `
      <div class="order-card-header">
        <h3>Pedido #${pedido.id}</h3>
        <span class="badge badge-${pedido.estado.toLowerCase()}">${pedido.estado}</span>
      </div>
       <p><strong>Cliente:</strong> ${obtenerNombreCliente(pedido)}</p>
      <p><strong>Fecha:</strong> ${pedido.fecha}</p>
      <p><strong>Productos:</strong> ${pedido.detalles.length} ítem(s)</p>
      <p class="order-total"><strong>Total:</strong> $${pedido.total.toFixed(2)}</p>
      <button class="btn-ver-pedido btn-primary" data-id="${pedido.id}">Gestionar Pedido</button>
    `;
        listaPedidosEl.appendChild(card);
    });
}

// Delegación de eventos para abrir modal
listaPedidosEl.addEventListener('click', (e) => {
    const target = e.target as HTMLElement;
    if (target.classList.contains('btn-ver-pedido')) {
        const id = Number(target.getAttribute('data-id'));
        const pedido = pedidosEstado.find(p => p.id === id);
        if (pedido) abrirModal(pedido);
    }
});

function abrirModal(pedido: Pedido) {
    (document.getElementById('edit-ord-id') as HTMLInputElement).value = pedido.id.toString();
    document.getElementById('modal-ord-id')!.innerText = pedido.id.toString();
    document.getElementById('modal-ord-cliente')!.innerText = obtenerNombreCliente(pedido);
    document.getElementById('modal-ord-fecha')!.innerText = pedido.fecha;
    document.getElementById('modal-ord-pago')!.innerText = pedido.formaPago;
    document.getElementById('modal-ord-total')!.innerText = pedido.total.toFixed(2);
    (document.getElementById('select-nuevo-estado') as HTMLSelectElement).value = pedido.estado;

    const prodContainer = document.getElementById('modal-ord-productos')!;
    prodContainer.innerHTML = '';

    pedido.detalles.forEach((det: any) => {
        const prod = det.producto || productosEstado.find(p => p.id === det.idProducto);
        const nombre = prod ? prod.nombre : `Producto #${det.idProducto}`;
        const p = document.createElement('p');
        p.innerText = `${det.cantidad}x ${nombre} ($${det.subtotal.toFixed(2)})`;
        prodContainer.appendChild(p);
    });

    modal.showModal();
}

// Filtro en tiempo real
filtroEstadoSelect.addEventListener('change', renderPedidos);

// Guardar cambio de estado en memoria
formEstado.addEventListener('submit', (e) => {
    e.preventDefault();
    const id = Number((document.getElementById('edit-ord-id') as HTMLInputElement).value);
    const nuevoEstado = (document.getElementById('select-nuevo-estado') as HTMLSelectElement).value as Pedido['estado'];

    const index = pedidosEstado.findIndex(p => p.id === id);
    if (index !== -1) {
        pedidosEstado[index].estado = nuevoEstado;
    }

    modal.close();
    renderPedidos();
});

document.getElementById('btn-cerrar-modal')?.addEventListener('click', () => modal.close());

inicializar();