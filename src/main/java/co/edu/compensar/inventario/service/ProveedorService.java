package co.edu.compensar.inventario.service;

import co.edu.compensar.inventario.config.JpaUtil;
import co.edu.compensar.inventario.model.Proveedor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ProveedorService {

    public List<Proveedor> listar() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Proveedor p ORDER BY p.idProveedor", Proveedor.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Proveedor buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Proveedor.class, id);
        } finally {
            em.close();
        }
    }

    public Proveedor crear(Proveedor proveedor) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(proveedor);
            tx.commit();
            return proveedor;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Proveedor actualizar(Long id, Proveedor datos) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Proveedor existente = em.find(Proveedor.class, id);
            if (existente == null) {
                tx.rollback();
                return null;
            }
            existente.setNombre(datos.getNombre());
            existente.setContacto(datos.getContacto());
            existente.setTelefono(datos.getTelefono());
            existente.setEmail(datos.getEmail());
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
            Proveedor existente = em.find(Proveedor.class, id);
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
