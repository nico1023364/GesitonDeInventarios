package co.edu.compensar.inventario.service;

import co.edu.compensar.inventario.config.JpaUtil;
import co.edu.compensar.inventario.dto.EntregaRequest;
import co.edu.compensar.inventario.model.HistorialEntrega;
import co.edu.compensar.inventario.model.Pedido;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

/**
 * Gestion del historial de entregas.
 *
 * Las entregas se generan de dos formas:
 *  - Automaticamente desde PedidoService (al crear pedido y al cambiar
 *    su estado).
 *  - Manualmente desde la pestana de Entregas, donde el usuario puede
 *    programar una entrega con fecha personalizada (util para
 *    entregas futuras o registrar entregas pasadas).
 */
public class EntregaService {

    /**
     * Programa o registra una entrega manualmente.
     * Permite indicar fecha personalizada (futura o pasada).
     * Si el estado coincide con un estado de pedido valido, tambien
     * actualiza el estado del pedido para mantenerlos sincronizados.
     */
    public HistorialEntrega registrarEntrega(EntregaRequest req) {
        if (req == null || req.getIdPedido() == null) {
            throw new IllegalArgumentException("Debe enviar idPedido");
        }
        if (req.getEstadoEntrega() == null || req.getEstadoEntrega().isBlank()) {
            throw new IllegalArgumentException("Debe enviar estadoEntrega");
        }

        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Pedido pedido = em.find(Pedido.class, req.getIdPedido());
            if (pedido == null) {
                throw new IllegalArgumentException("Pedido " + req.getIdPedido() + " no existe");
            }

            String estado = req.getEstadoEntrega().toLowerCase().trim();

            HistorialEntrega entrega = new HistorialEntrega();
            entrega.setPedido(pedido);
            entrega.setFechaEntrega(req.getFechaEntrega() != null ? req.getFechaEntrega() : LocalDate.now());
            entrega.setEstadoEntrega(estado);
            em.persist(entrega);

            // Si el estado coincide con uno valido del pedido, sincronizar
            if (estado.equals("pendiente") || estado.equals("en proceso") || estado.equals("entregado")) {
                pedido.setEstado(estado);
            }

            tx.commit();
            return entrega;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean eliminarEntrega(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            HistorialEntrega existente = em.find(HistorialEntrega.class, id);
            if (existente == null) {
                tx.rollback();
                return false;
            }
            em.remove(existente);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<HistorialEntrega> listarTodas() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT h FROM HistorialEntrega h ORDER BY h.idEntrega DESC",
                    HistorialEntrega.class).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Endpoint requerido por el parcial: historial de entregas por cliente.
     */
    public List<HistorialEntrega> listarPorCliente(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT h FROM HistorialEntrega h " +
                    "WHERE h.pedido.cliente.idCliente = :idc " +
                    "ORDER BY h.idEntrega DESC",
                    HistorialEntrega.class)
                    .setParameter("idc", idCliente)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<HistorialEntrega> listarPorPedido(Long idPedido) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT h FROM HistorialEntrega h " +
                    "WHERE h.pedido.idPedido = :idp " +
                    "ORDER BY h.idEntrega DESC",
                    HistorialEntrega.class)
                    .setParameter("idp", idPedido)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
