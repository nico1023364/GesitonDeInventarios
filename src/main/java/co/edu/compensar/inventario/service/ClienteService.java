package co.edu.compensar.inventario.service;

import co.edu.compensar.inventario.config.JpaUtil;
import co.edu.compensar.inventario.model.Cliente;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class ClienteService {

    public List<Cliente> listar() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.idCliente", Cliente.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Cliente buscarPorId(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.find(Cliente.class, id);
        } finally {
            em.close();
        }
    }

    public Cliente crear(Cliente cliente) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(cliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Cliente actualizar(Long id, Cliente datos) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Cliente existente = em.find(Cliente.class, id);
            if (existente == null) {
                tx.rollback();
                return null;
            }
            existente.setNombre(datos.getNombre());
            existente.setDireccion(datos.getDireccion());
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
            Cliente existente = em.find(Cliente.class, id);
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
