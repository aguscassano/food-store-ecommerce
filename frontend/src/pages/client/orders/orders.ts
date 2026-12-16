import { getPedidos, getProductos } from '../../../utils/api';


const usuarioStr = localStorage.getItem('usuario');
if (!usuarioStr) {
    window.location.href = '/src/pages/auth/login/index.html';
}
const usuarioActual = JSON.parse(usuarioStr!);

const ordersList = document.getElementById('orders-list') as HTMLDivElement;
const modalDetalle = document.getElementById('modal-detalle') as HTMLDialogElement;

function getBadgeColor(estado: string): string {
    switch (estado) {
        case 'PENDIENTE':
            return '#f39c12';
        case 'CONFIRMADO':
        case 'EN_PREPARACION':
            return '#2980b9';
        case 'TERMINADO':
        case 'ENTREGADO':
            return '#27ae60';
        case 'CANCELADO':
            return '#c0392b';
        default:
            return '#6c757d';
    }
}

async function cargarPedidos() {
    try {
        const pedidosBase = await getPedidos();
        const pedidosLocales = JSON.parse(localStorage.getItem('mis_pedidos') || '[]');
        const todosLosPedidos = [...pedidosBase, ...pedidosLocales];

        // Filtra soportando usuarioDto.id (JSON) e idUsuario (localStorage)
        const misPedidos = todosLosPedidos
            .filter((p: any) => (p.usuarioDto?.id ?? p.idUsuario) === usuarioActual.id)
            .sort((a: any, b: any) => new Date(b.fecha).getTime() - new Date(a.fecha).getTime());

        if (misPedidos.length === 0) {
            ordersList.innerHTML = '<p>No tienes pedidos en tu historial.</p>';
            return;
        }

        ordersList.innerHTML = '';

        misPedidos.forEach((pedido: any) => {
            const div = document.createElement('div');
            div.className = 'order-card';
            div.style.marginBottom = '1rem';

            div.innerHTML = `
        <div class="order-card-header">
          <div>
            <h3>Pedido #${pedido.id}</h3>
            <p>Fecha: ${pedido.fecha} | Total: $${pedido.total.toFixed(2)}</p>
          </div>
          <span class="badge" style="background-color: ${getBadgeColor(pedido.estado)};">
            ${pedido.estado}
          </span>
        </div>
        <button class="btn-ver-detalle btn-primary" data-id="${pedido.id}">Ver Detalle Completo</button>
      `;
            ordersList.appendChild(div);
        });

        ordersList.addEventListener('click', (e) => {
            const target = e.target as HTMLElement;
            if (target.classList.contains('btn-ver-detalle')) {
                const idPedido = Number(target.getAttribute('data-id'));
                const pedidoSeleccionado = misPedidos.find((p: any) => p.id === idPedido);
                if (pedidoSeleccionado) abrirModal(pedidoSeleccionado);
            }
        });
    } catch (error) {
        console.error('Error al cargar pedidos:', error);
    }
}

async function abrirModal(pedido: any) {
    document.getElementById('modal-id')!.innerText = pedido.id.toString();
    document.getElementById('modal-estado')!.innerText = pedido.estado;
    document.getElementById('modal-fecha')!.innerText = pedido.fecha;
    document.getElementById('modal-pago')!.innerText = pedido.formaPago;
    document.getElementById('modal-total')!.innerText = pedido.total.toFixed(2);

    const containerProductos = document.getElementById('modal-productos')!;
    containerProductos.innerHTML = '';

    try {
        const productosBase = await getProductos();

        pedido.detalles.forEach((detalle: any) => {
            // Soporta objeto producto anidado (JSON) o búsqueda por idProducto (localStorage)
            const productoInfo =
                detalle.producto || productosBase.find((p) => p.id === detalle.idProducto);
            const nombreProd = productoInfo ? productoInfo.nombre : 'Producto desconocido';

            const p = document.createElement('p');
            p.innerText = `${detalle.cantidad}x ${nombreProd} - Subtotal: $${detalle.subtotal.toFixed(2)}`;
            containerProductos.appendChild(p);
        });

        modalDetalle.showModal();
    } catch (error) {
        console.error('Error al cargar detalles de productos:', error);
    }
}

document.getElementById('btn-cerrar-modal')?.addEventListener('click', () => {
    modalDetalle.close();
});

cargarPedidos();