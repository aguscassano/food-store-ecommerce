import type { Categoria, Producto, Usuario, Pedido } from '../types';

// Función genérica tipada para obtener datos
async function fetchData<T>(endpoint: string): Promise<T> {
  try {
    const response = await fetch(endpoint);
    if (!response.ok) {
      throw new Error(`Error HTTP: ${response.status}`);
    }
    return await response.json();
  } catch (error) {
    console.error(`Error al obtener datos de ${endpoint}:`, error);
    throw error;
  }
}

// Helpers específicos para cada entidad
export const getCategorias = () => fetchData<Categoria[]>('/data/categorias.json');
export const getProductos = () => fetchData<Producto[]>('/data/productos.json');
export const getUsuarios = () => fetchData<Usuario[]>('/data/usuarios.json');
export const getPedidos = () => fetchData<Pedido[]>('/data/pedidos.json');