import { getProductos, getCategorias } from '../../../utils/api';
import type { Producto, Categoria } from '../../../types';

const usuarioStr = localStorage.getItem('usuario');
if (!usuarioStr || JSON.parse(usuarioStr).rol !== 'ADMIN') {
    window.location.href = '/src/pages/auth/login/index.html';
}

document.getElementById('btn-logout')?.addEventListener('click', () => {
    localStorage.removeItem('usuario');
    window.location.href = '/src/pages/auth/login/index.html';
});

const tbody = document.getElementById('tabla-productos') as HTMLTableSectionElement;
const modal = document.getElementById('modal-producto') as HTMLDialogElement;
const form = document.getElementById('form-producto') as HTMLFormElement;
const selectCat = document.getElementById('prod-cat') as HTMLSelectElement;
const modalTitulo = document.getElementById('modal-titulo') as HTMLHeadingElement;

// Delegación de eventos para la tabla
tbody.addEventListener('click', (e) => {
    const target = e.target as HTMLElement;

    // Verifica si el clic fue en un botón de editar
    if (target.classList.contains('btn-edit')) {
        const id = Number(target.getAttribute('data-id'));
        console.log('Clic en Editar. ID capturado:', id); // Para verificar en consola
        abrirModal(id);
    }

    // Verifica si el clic fue en un botón de eliminar
    if (target.classList.contains('btn-delete')) {
        const id = Number(target.getAttribute('data-id'));
        if (confirm('¿Estás seguro de eliminar este producto?')) {
            eliminarProducto(id);
        }
    }
});

let productosEstado: Producto[] = [];
let categoriasEstado: Categoria[] = [];

async function inicializar() {
    try {
        // Fetch a ambos JSON
        [productosEstado, categoriasEstado] = await Promise.all([getProductos(), getCategorias()]);
        cargarOpcionesCategorias();
        renderTabla();
    } catch (error) {
        console.error('Error al cargar datos', error);
    }
}

function cargarOpcionesCategorias() {
    selectCat.innerHTML = '<option value="">Seleccione una categoría</option>';
    categoriasEstado.filter(c => !c.eliminado).forEach(cat => {
        const option = document.createElement('option');
        option.value = cat.id.toString();
        option.innerText = cat.nombre;
        selectCat.appendChild(option);
    });
}

function renderTabla() {
    tbody.innerHTML = '';
    const activos = productosEstado.filter(p => !p.eliminado);

    activos.forEach(prod => {
        // Buscar nombre de la categoría para la tabla
        const catNombre = prod.categoria?.nombre || 'Sin categoría';

        const tr = document.createElement('tr');
        tr.innerHTML = `
        <td>${prod.id}</td>
        <td><img src="${prod.imagen}" alt="${prod.nombre}" width="50" class="thumb-img" onerror="this.onerror=null; this.src='https://placehold.co/50x50?text=N/A';"></td>
        <td>${prod.nombre}</td>
        <td>${catNombre}</td>
        <td>$${prod.precio.toFixed(2)}</td>
        <td>${prod.stock}</td>
        <td>
        <span style="color: ${prod.disponible ? 'green' : 'red'}; font-weight: bold;">
        ${prod.disponible ? 'Sí' : 'No'}
        </span>
        </td>
        <td>
        <button class="btn-edit btn-warning" data-id="${prod.id}">Editar</button>
        <button class="btn-delete btn-danger" data-id="${prod.id}">Eliminar</button>
        </td>
    `;
        tbody.appendChild(tr);
    });

}



function abrirModal(id?: number) {
    form.reset();
    if (id) {
        modalTitulo.innerText = 'Editar Producto';
        const prod = productosEstado.find(p => p.id === id);
        if (prod) {
            (document.getElementById('prod-id') as HTMLInputElement).value = prod.id.toString();
            (document.getElementById('prod-nombre') as HTMLInputElement).value = prod.nombre;
            (document.getElementById('prod-desc') as HTMLTextAreaElement).value = prod.descripcion;
            (document.getElementById('prod-precio') as HTMLInputElement).value = prod.precio.toString();
            (document.getElementById('prod-stock') as HTMLInputElement).value = prod.stock.toString();
            (document.getElementById('prod-cat') as HTMLSelectElement).value = prod.categoria?.id?.toString() || '';
            (document.getElementById('prod-img') as HTMLInputElement).value = prod.imagen;
            (document.getElementById('prod-disp') as HTMLInputElement).checked = prod.disponible;
        }
    } else {
        modalTitulo.innerText = 'Nuevo Producto';
        (document.getElementById('prod-id') as HTMLInputElement).value = '';
    }
    modal.showModal();
}

document.getElementById('btn-nuevo-producto')?.addEventListener('click', () => abrirModal());
document.getElementById('btn-cancelar')?.addEventListener('click', () => modal.close());

form.addEventListener('submit', (e) => {
    e.preventDefault();

    const idInput = (document.getElementById('prod-id') as HTMLInputElement).value;
    const precio = parseFloat((document.getElementById('prod-precio') as HTMLInputElement).value);
    const stock = parseInt((document.getElementById('prod-stock') as HTMLInputElement).value);

    // Validaciones exigidas
    if (precio <= 0) return alert('El precio debe ser mayor a 0');
    if (stock < 0) return alert('El stock no puede ser negativo');



    // 1. Obtenemos el ID de la categoría seleccionada
    const catId = Number((document.getElementById('prod-cat') as HTMLSelectElement).value);
    
    // 2. Buscamos el objeto completo en el array de categorías
    const catObj = categoriasEstado.find(c => c.id === catId);

    // 3. Armamos el producto usando el objeto en vez del ID suelto
    const nuevoProducto = {
        id: idInput ? Number(idInput) : (productosEstado.length > 0 ? Math.max(...productosEstado.map(p => p.id)) + 1 : 1),
        nombre: (document.getElementById('prod-nombre') as HTMLInputElement).value,
        descripcion: (document.getElementById('prod-desc') as HTMLTextAreaElement).value,
        precio,
        stock,
        categoria: catObj, 
        imagen: (document.getElementById('prod-img') as HTMLInputElement).value,
        disponible: (document.getElementById('prod-disp') as HTMLInputElement).checked,
        eliminado: false
    } as Producto;

    if (idInput) {
        const index = productosEstado.findIndex(p => p.id === Number(idInput));
        if (index !== -1) productosEstado[index] = nuevoProducto;
    } else {
        productosEstado.push(nuevoProducto);
    }

    modal.close();
    renderTabla();
});

function eliminarProducto(id: number) {
    const index = productosEstado.findIndex(p => p.id === id);
    if (index !== -1) {
        productosEstado[index].eliminado = true;
        renderTabla();
    }
}

inicializar();