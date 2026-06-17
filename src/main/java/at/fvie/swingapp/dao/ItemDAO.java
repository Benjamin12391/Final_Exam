package at.fvie.swingapp.dao;

import at.fvie.swingapp.entity.Item;
import at.fvie.swingapp.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ItemDAO {
    public List<Item> getAllItems() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Item", Item.class).list();
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    public void saveItems(List<Item> items) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            for (Item item : items) {
                session.persist(item);
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
            throw e;
        }
    }

    public long getCount() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return (long) session.createQuery("select count(i) from Item i").uniqueResult();
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
