import { getCategorias } from '../../../utils/api';
import type { Categoria } from '../../../types';

// Validar acceso Admin
const usuarioStr = localStorage.getItem('usuario');
if (!usuarioStr || JSON.parse(usuarioStr).rol !== 'ADMIN') {
    window.location.href = '/src/pages/auth/login/index.html';
}

document.getElementById('btn-logout')?.addEventListener('click', () => {
    localStorage.removeItem('usuario');
    window.location.href = '/src/pages/auth/login/index.html';
});

// Elementos del DOM
const tbody = document.getElementById('tabla-categorias') as HTMLTableSectionElement;
const modal = document.getElementById('modal-categoria') as HTMLDialogElement;
const form = document.getElementById('form-categoria') as HTMLFormElement;
const btnNueva = document.getElementById('btn-nueva-categoria') as HTMLButtonElement;
const btnCancelar = document.getElementById('btn-cancelar') as HTMLButtonElement;
const modalTitulo = document.getElementById('modal-titulo') as HTMLHeadingElement;

// Estado en memoria
let categoriasEstado: Categoria[] = [];

async function inicializar() {
    try {
        categoriasEstado = await getCategorias();
        renderTabla();
    } catch (error) {
        console.error('Error al cargar categorías', error);
    }
}

function renderTabla() {
    tbody.innerHTML = '';
    // Filtramos las que no estén dadas de baja lógica
    const activas = categoriasEstado.filter(c => !c.eliminado);

    activas.forEach(cat => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
        <td>${cat.id}</td>
        <td>${cat.nombre}</td>
        <td>${cat.descripcion}</td>
        <td>
        <button class="btn-edit btn-warning" data-id="${cat.id}">Editar</button>
        <button class="btn-delete btn-danger" data-id="${cat.id}">Eliminar</button>
        </td>
    `;
        tbody.appendChild(tr);
    });

    asignarEventosBotones();
}

function asignarEventosBotones() {
    document.querySelectorAll('.btn-edit').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = Number((e.target as HTMLButtonElement).getAttribute('data-id'));
            abrirModal(id);
        });
    });

    document.querySelectorAll('.btn-delete').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const id = Number((e.target as HTMLButtonElement).getAttribute('data-id'));
            if (confirm('¿Estás seguro de eliminar esta categoría?')) {
                eliminarCategoria(id);
            }
        });
    });
}

// Abrir modal para Crear (id undefined) o Editar (id existente)
function abrirModal(id?: number) {
    form.reset();
    if (id) {
        modalTitulo.innerText = 'Editar Categoría';
        const cat = categoriasEstado.find(c => c.id === id);
        if (cat) {
            (document.getElementById('cat-id') as HTMLInputElement).value = cat.id.toString();
            (document.getElementById('cat-nombre') as HTMLInputElement).value = cat.nombre;
            (document.getElementById('cat-desc') as HTMLTextAreaElement).value = cat.descripcion;
        }
    } else {
        modalTitulo.innerText = 'Nueva Categoría';
        (document.getElementById('cat-id') as HTMLInputElement).value = '';
    }
    modal.showModal();
}

btnNueva.addEventListener('click', () => abrirModal());
btnCancelar.addEventListener('click', () => modal.close());

form.addEventListener('submit', (e) => {
    e.preventDefault();

    const idInput = (document.getElementById('cat-id') as HTMLInputElement).value;
    const nombre = (document.getElementById('cat-nombre') as HTMLInputElement).value;
    const descripcion = (document.getElementById('cat-desc') as HTMLTextAreaElement).value;

    if (idInput) {
        // Editar
        const index = categoriasEstado.findIndex(c => c.id === Number(idInput));
        if (index !== -1) {
            categoriasEstado[index] = { ...categoriasEstado[index], nombre, descripcion};
        }
    } else {
        // Crear (simulando ID autoincremental)
        const nuevoId = categoriasEstado.length > 0 ? Math.max(...categoriasEstado.map(c => c.id)) + 1 : 1;
        categoriasEstado.push({ id: nuevoId, nombre, descripcion, eliminado: false });
    }

    modal.close();
    renderTabla();
});

// Baja lógica
function eliminarCategoria(id: number) {
    const index = categoriasEstado.findIndex(c => c.id === id);
    if (index !== -1) {
        categoriasEstado[index].eliminado = true;
        renderTabla();
    }
}

inicializar();