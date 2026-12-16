import { getUsuarios } from '../../../utils/api';
import type { Usuario } from '../../../types';

const loginForm = document.getElementById('login-form') as HTMLFormElement;
const errorMessage = document.getElementById('error-message') as HTMLParagraphElement;

loginForm.addEventListener('submit', async (e) => {
  e.preventDefault();
  
  const email = (document.getElementById('email') as HTMLInputElement).value;
  const password = (document.getElementById('password') as HTMLInputElement).value;

  try {
    const usuarios = await getUsuarios();
    
    // Buscar coincidencia de credenciales
    const usuarioValido = usuarios.find(
      (u: Usuario) => u.mail === email && u.password === password
    );

    if (usuarioValido) {
      // Eliminar el password antes de guardar en localStorage
      const { password: _, ...usuarioSinPassword } = usuarioValido;
      localStorage.setItem('usuario', JSON.stringify(usuarioSinPassword));

      // Redirección según rol
      if (usuarioValido.rol === 'ADMIN') {
        window.location.href = '/src/pages/admin/adminHome/index.html';
      } else {
        window.location.href = '/src/pages/store/home/index.html';
      }
    } else {
      errorMessage.style.display = 'block';
    }
  } catch (error) {
    console.error('Error al intentar iniciar sesión', error);
  }
});