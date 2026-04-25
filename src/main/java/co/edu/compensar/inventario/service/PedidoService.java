package co.edu.compensar.inventario.service;

import co.edu.compensar.inventario.config.JpaUtil;
import co.edu.compensar.inventario.dto.DetalleRequest;
import co.edu.compensar.inventario.dto.PedidoRequest;
import co.edu.compensar.inventario.model.Cliente;
import co.edu.compensar.inventario.model.DetallePedido;
import co.edu.compensar.inventario.model.HistorialEntrega;
import co.edu.compensar.inventario.model.Pedido;
import co.edu.compensar.inventario.model.Producto;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio principal del negocio:
 * - Crea pedidos con multiples productos
 * - Actualiza stock automaticamente
 * - Lanza excepcion si no hay stock suficiente
 * - Permite cambiar estado del pedido (pendiente / en proceso / entregado)
 * - Cada cambio de estado se registra automaticamente en historial_entregas
 */
public class PedidoService {

    /**
     * Crea un pedido con varios productos en una unica transaccion.
     * Si algun producto no tiene stock suficiente, se hace rollback de TODO.
     * Tambien crea automaticamente una entrada en historial_entregas con
     * estado "pendiente" para que el flujo de entrega quede registrado
     * desde el inicio.
     */
    public Pedido crearPedido(PedidoRequest req) {
        if (req == null || req.getIdCliente() == null) {
            throw new IllegalArgumentException("Debe enviar idCliente");
        }
        if (req.getDetalles() == null || req.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un detalle");
        }

        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // 1) Buscar cliente
            Cliente cliente = em.find(Cliente.class, req.getIdCliente());
            if (cliente == null) {
                throw new IllegalArgumentException("Cliente con id " + req.getIdCliente() + " no existe");
            }

            // 2) Crear pedido en estado pendiente
            Pedido pedido = new Pedido();
            pedido.setCliente(cliente);
            pedido.setFechaPedido(LocalDateTime.now());
            pedido.setEstado("pendiente");
            em.persist(pedido);

            // 3) Por cada detalle: validar stock y descontarlo
            for (DetalleRequest dr : req.getDetalles()) {
                if (dr.getIdProducto() == null || dr.getCantidad() == null || dr.getCantidad() <= 0) {
                    throw new IllegalArgumentException("Detalle invalido: idProducto y cantidad > 0 son obligatorios");
                }
                Producto producto = em.find(Producto.class, dr.getIdProducto());
                if (producto == null) {
                    throw new IllegalArgumentException("Producto " + dr.getIdProducto() + " no existe");
                }
                if (producto.getStock() < dr.getCantidad()) {
                    throw new IllegalStateException(
                            "Stock insuficiente para producto '" + producto.getNombre() +
                            "'. Disponible: " + producto.getStock() + ", solicitado: " + dr.getCantidad());
                }
                // Descontar stock
                producto.setStock(producto.getStock() - dr.getCantidad());

                // Crear detalle
                DetallePedido det = new DetallePedido();
                det.setPedido(pedido);
                det.setProducto(producto);
                det.setCantidad(dr.getCantidad());
                det.setPrecioUnitario(producto.getPrecio());
                em.persist(det);
                pedido.getDetalles().add(det);
            }

            // 4) Crear automaticamente la primera entrada en historial de entregas
            HistorialEntrega entregaInicial = new HistorialEntrega();
            entregaInicial.setPedido(pedido);
            entregaInicial.setFechaEntrega(LocalDate.now());
            entregaInicial.setEstadoEntrega("pendiente");
            em.persist(entregaInicial);

            tx.commit();
            return pedido;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Pedido> listar() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles ORDER BY p.idPedido DESC",
                    Pedido.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Pedido buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Pedido.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza el estado de un pedido y registra automaticamente la
     * transicion en el historial de entregas. Asi cada cambio queda
     * trazado con su fecha y estado.
     */
    public Pedido cambiarEstado(Long id, String nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("Debe enviar el nuevo estado");
        }
        String estado = nuevoEstado.toLowerCase().trim();
        if (!estado.equals("pendiente") && !estado.equals("en proceso") && !estado.equals("entregado")) {
            throw new IllegalArgumentException(
                    "Estado invalido. Use: pendiente, en proceso, entregado");
        }

        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Pedido pedido = em.find(Pedido.class, id);
            if (pedido == null) {
                tx.rollback();
                return null;
            }

            // Solo registrar entrada en historial si realmente cambia el estado
            boolean cambia = !estado.equalsIgnoreCase(pedido.getEstado());
            pedido.setEstado(estado);

            if (cambia) {
                HistorialEntrega entrada = new HistorialEntrega();
                entrada.setPedido(pedido);
                entrada.setFechaEntrega(LocalDate.now());
                entrada.setEstadoEntrega(estado);
                em.persist(entrada);
            }

            tx.commit();
            return pedido;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Pedido> listarPorCliente(Long idCliente) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles " +
                    "WHERE p.cliente.idCliente = :idc ORDER BY p.fechaPedido DESC",
                    Pedido.class)
                    .setParameter("idc", idCliente)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
