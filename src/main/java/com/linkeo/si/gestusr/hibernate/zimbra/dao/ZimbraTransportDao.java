package com.linkeo.si.gestusr.hibernate.zimbra.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.UserGroup;
import com.linkeo.si.gestusr.hibernate.zimbra.entities.ZimbraTransport;
import lombok.Setter;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Repository
public class ZimbraTransportDao extends GenericDAO<ZimbraTransport> {

    @Autowired
    public ZimbraTransportDao(@Qualifier("sessionFactoryZimbra") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryZimbra") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(ZimbraTransport.class);
    }

    @Transactional
    public void saveEmailTransport(String email, String transport) {
        if (StringUtils.isNotEmpty(transport)) {
            try {
                log.info("Saving transport info for email: " + email + " with transport: " + transport);
                String query = "INSERT INTO zm_transport (email, transport) VALUES (:email, :transport)";

                SQLQuery sqlQuery = getHibernateTemplate()
                        .getSessionFactory()
                        .getCurrentSession()
                        .createSQLQuery(query);

                sqlQuery.setParameter("email", email);
                sqlQuery.setParameter("transport", transport);

                sqlQuery.executeUpdate();

            } catch (Exception exc) {
                log.error("Error while adding email " + email + " to ZimbraTransport", exc);
                throw exc;
            }
        } else {
            log.warn("Transport value empty, no insertion performed.");
        }
    }

    public ZimbraTransportDao(){
    }
}
