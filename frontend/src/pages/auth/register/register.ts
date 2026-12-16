import { getUsuarios } from '../../../utils/api';
import type { Usuario } from '../../../types';

const form = document.getElementById('register-form') as HTMLFormElement;
const errorEl = document.getElementById('reg-error') as HTMLParagraphElement;

form.addEventListener('submit', async (e) => {
    e.preventDefault();
    errorEl.innerText = '';

    const nombre = (document.getElementById('reg-nombre') as HTMLInputElement).value.trim();
    const mail = (document.getElementById('reg-email') as HTMLInputElement).value.trim();
    const password = (document.getElementById('reg-password') as HTMLInputElement).value;

    if (password.length < 6) {
        errorEl.innerText = 'La contraseña debe tener al menos 6 caracteres.';
        return;
    }

    try {
        const usuarios = await getUsuarios();
        const existe = usuarios.some((u: Usuario) => u.mail.toLowerCase() === mail.toLowerCase());

        if (existe) {
            errorEl.innerText = 'Ese correo electrónico ya está registrado.';
            return;
        }

        // Crear sesión local sin persistir en el JSON ni guardar password
        const nuevoUsuario: Omit<Usuario, 'password'> = {
            id: Date.now(),
            nombre,
            apellido: '',
            mail,
            celular: '',
            rol: 'USUARIO'
        };

        localStorage.setItem('usuario', JSON.stringify(nuevoUsuario));
        window.location.href = '/src/pages/store/home/index.html';
    } catch (error) {
        console.error('Error en el registro:', error);
        errorEl.innerText = 'Error al procesar el registro.';
    }
});