import { getCategorias, getProductos, getPedidos } from '../../../utils/api';
import type { Categoria, Producto } from '../../../types';

const usuarioStr = localStorage.getItem('usuario');
if (!usuarioStr) {
    window.location.href = '/src/pages/auth/login/index.html';
} else {
    const usuarioActual = JSON.parse(usuarioStr);
    if (usuarioActual.rol !== 'ADMIN') {
        window.location.href = '/src/pages/store/home/index.html';
    }
}

document.getElementById('btn-logout')?.addEventListener('click', () => {
    localStorage.removeItem('usuario');
    window.location.href = '/src/pages/auth/login/index.html';
});

async function cargarEstadisticas() {
    try {
        const [categorias, productos, pedidosBase] = await Promise.all([
            getCategorias(),
            getProductos(),
            getPedidos()
        ]);

        const categoriasActivas = categorias.filter((c: Categoria) => !c.eliminado).length;
        const productosActivos = productos.filter((p: Producto) => !p.eliminado);
        const prodDisponibles = productosActivos.filter((p: Producto) => p.disponible).length;

        const pedidosLocales = JSON.parse(localStorage.getItem('mis_pedidos') || '[]');
        const totalPedidos = pedidosBase.length + pedidosLocales.length;

        document.getElementById('stat-categorias')!.innerText = categoriasActivas.toString();
        document.getElementById('stat-productos')!.innerText = productosActivos.length.toString();
        document.getElementById('stat-disponibles')!.innerText = prodDisponibles.toString();
        document.getElementById('stat-pedidos')!.innerText = totalPedidos.toString();

    } catch (error) {
        console.error('Error al cargar estadísticas del dashboard:', error);
    }
}

cargarEstadisticas();