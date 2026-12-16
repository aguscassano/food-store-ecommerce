package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Usuario. Además del CRUD heredado implementa la búsqueda de
 * un usuario activo por su mail y la consulta de los pedidos de un usuario.
 *
 * Nota de diseño: como la relación es unidireccional y Usuario es el dueño de
 * la colección Set<Pedido>, la navegación se hace desde Usuario hacia sus
 * pedidos (p. ej. JPQL con JOIN sobre u.pedidos).
 */
public class UsuarioRepository extends BaseRepository<Usuario> {

    public UsuarioRepository() {
        super(Usuario.class);
    }

    /**
     * Retorna el usuario activo con el mail indicado.
     */
    public Optional<Usuario> buscarPorMail(String mail) {
        EntityManager em = emf.createEntityManager();
        try {
            // Consulta JPQL: busca un usuario activo por su dirección de correo electrónico.
            // Usa parámetro nombrado :mail, filtra por u.eliminado = false y retorna
            // Optional para manejar de forma segura el caso en que no exista.
            String jpql = "SELECT u FROM Usuario u WHERE u.mail = :mail AND u.eliminado = false";
            TypedQuery<Usuario> query = em.createQuery(jpql, Usuario.class);
            query.setParameter("mail", mail);
            List<Usuario> resultados = query.getResultList();
            return resultados.isEmpty() ? Optional.empty() : Optional.of(resultados.get(0));
        } finally {
            em.close();
        }
    }

    /**
     * Retorna los pedidos activos del usuario indicado.
     */
    public List<Pedido> buscarPedidosPorUsuario(Long idUsuario) {
        EntityManager em = emf.createEntityManager();
        try {
            // Consulta JPQL: retorna los pedidos activos de un usuario.
            // Como la relación es unidireccional y Usuario es el dueño, se navega
            // desde Usuario hacia su colección u.pedidos mediante JOIN, filtrando
            // por u.id = :uid y p.eliminado = false para excluir bajas lógicas.
            String jpql = "SELECT p FROM Usuario u JOIN u.pedidos p "
                    + "WHERE u.id = :uid AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("uid", idUsuario)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}