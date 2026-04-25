package co.edu.compensar.inventario.service;

import co.edu.compensar.inventario.config.JpaUtil;
import co.edu.compensar.inventario.model.Producto;
import co.edu.compensar.inventario.model.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ProductoService {

    public List<Producto> listar() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Producto p ORDER BY p.idProducto", Producto.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Producto buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Producto.class, id);
        } finally {
            em.close();
        }
    }

    public Producto crear(Producto producto) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Asegurar que el proveedor existe
            if (producto.getProveedor() == null || producto.getProveedor().getIdProveedor() == null) {
                throw new IllegalArgumentException("Debe especificar id_proveedor");
            }
            Proveedor proveedor = em.find(Proveedor.class, producto.getProveedor().getIdProveedor());
            if (proveedor == null) {
                throw new IllegalArgumentException("Proveedor no existe");
            }
            producto.setProveedor(proveedor);
            em.persist(producto);
            tx.commit();
            return producto;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Producto actualizar(Long id, Producto datos) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Producto existente = em.find(Producto.class, id);
            if (existente == null) {
                tx.rollback();
                return null;
            }
            existente.setNombre(datos.getNombre());
            existente.setDescripcion(datos.getDescripcion());
            existente.setPrecio(datos.getPrecio());
            existente.setStock(datos.getStock());
            if (datos.getProveedor() != null && datos.getProveedor().getIdProveedor() != null) {
                Proveedor prov = em.find(Proveedor.class, datos.getProveedor().getIdProveedor());
                if (prov != null) existente.setProveedor(prov);
            }
            tx.commit();
            return existente;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public boolean eliminar(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Producto existente = em.find(Producto.class, id);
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
}
