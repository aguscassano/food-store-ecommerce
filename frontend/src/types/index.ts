export interface Categoria {
    id: number;
    nombre: string;
    descripcion: string;
    eliminado: boolean;
}

export interface Producto {
    id: number;
    nombre: string;
    precio: number;
    descripcion: string;
    stock: number;
    imagen: string;
    disponible: boolean;
    eliminado: boolean;
    categoria: Categoria;
}

export interface Usuario {
    id: number;
    nombre: string;
    apellido: string;
    mail: string;
    celular: string;
    password?: string; // Opcional para omitirlo al guardar la sesion
    rol: 'ADMIN' | 'USUARIO';
}

export interface DetallePedido {
    idProducto: number;
    cantidad: number;
    subtotal: number;
}

export interface Pedido {
    id: number;
    fecha: string;
    estado: 'PENDIENTE' | 'CONFIRMADO' | 'TERMINADO' | 'CANCELADO';
    total: number;
    formaPago: 'TARJETA' | 'TRANSFERENCIA' | 'EFECTIVO';
    idUsuario: number;
    detalles: DetallePedido[];
}