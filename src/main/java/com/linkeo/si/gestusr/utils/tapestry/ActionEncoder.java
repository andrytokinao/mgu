package com.linkeo.si.gestusr.utils.tapestry;


import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ValueEncoderFactory;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

/**
 * Created by wfarhat on 11/05/2015.
 */
public class ActionEncoder implements ValueEncoder<Action>, ValueEncoderFactory<Action>{

    /** The session. */
    @Inject
    private Session session;

    /** The log. */
    @Inject
    private Logger log;

    /* (non-Javadoc)
     * @see org.apache.tapestry5.ValueEncoder#toClient(java.lang.Object)
     */
    @Override
    public String toClient(Action value) {
        // return the given object's ID
        return (value != null ? String.valueOf(value.getId()) : "");
    }

    /* (non-Javadoc)
     * @see org.apache.tapestry5.ValueEncoder#toValue(java.lang.String)
     */
    @Override
    public Action toValue(String id) {
        Action res = null;
        if (id != null) {
            try {
                // find the object of the given ID in the database
                res = (Action) session.createCriteria(Action.class).add(Restrictions.idEq(Long.parseLong(id))).uniqueResult();
            } catch (Exception ignored) {
            }
        }
        return res;
    }

    // let this ValueEncoder also serve as a ValueEncoderFactory
    /* (non-Javadoc)
     * @see org.apache.tapestry5.services.ValueEncoderFactory#create(java.lang.Class)
     */
    @Override
    public ValueEncoder<Action> create(Class<Action> type) {
        return this;
    }
}
