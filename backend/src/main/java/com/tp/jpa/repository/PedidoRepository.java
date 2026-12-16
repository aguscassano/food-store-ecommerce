package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.enums.EstadoPedido;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Repositorio de Pedido. Además del CRUD heredado implementa la consulta de
 * pedidos por estado.
 *
 * Nota de diseño: la búsqueda de pedidos por usuario NO vive aquí porque la
 * relación Usuario–Pedido es unidireccional y la dueña es Usuario (es Usuario
 * quien posee el Set<Pedido>). Pedido no conoce a su usuario, por lo que esa
 * consulta se ubica en UsuarioRepository.
 */
public class PedidoRepository extends BaseRepository<Pedido> {

    public PedidoRepository() {
        super(Pedido.class);
    }

    /**
     * Retorna los pedidos activos que coinciden con el estado indicado.
     */
    public List<Pedido> buscarPorEstado(EstadoPedido estadoPedido) {
        EntityManager em = emf.createEntityManager();
        try {
            // Consulta JPQL: retorna todos los pedidos activos con un estado específico
            // (PENDIENTE, CONFIRMADO, TERMINADO o CANCELADO) usando el parámetro
            // nombrado :estado y excluyendo registros con eliminado = true.
            String jpql = "SELECT p FROM Pedido p WHERE p.estado = :estado AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("estado", estadoPedido)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}