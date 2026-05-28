package edu.touro.mco152.bm.persist;


import edu.touro.mco152.bm.DiskMark;
import edu.touro.mco152.bm.Observer;
import jakarta.persistence.EntityManager;

/**
 * Observer that persists a Disk Mark to the database.
 */
public class PersistObserver implements Observer {

    @Override
    public void update(DiskMark dm) {
        EntityManager em = EM.getEntityManager();
        em.getTransaction().begin();
        em.persist(dm);
        em.getTransaction().commit();
    }
}