package com.linkeo.si.gestusr.utils.tapestry;

import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ValueEncoderFactory;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import com.linkeo.si.gestusr.entities.Operator;

/**
 * The Class OperatorEncoder.
 */
public class OperatorEncoder implements ValueEncoder<Operator>, ValueEncoderFactory<Operator>{

	/** The session. */
	@Inject
    private Session session;

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.ValueEncoder#toClient(java.lang.Object)
	 */
	@Override
    public String toClient(Operator value) {
        // return the given object's ID
        return String.valueOf(value.getId());
    }

    /* (non-Javadoc)
     * @see org.apache.tapestry5.ValueEncoder#toValue(java.lang.String)
     */
    @Override
    public Operator toValue(String id) {
    	Operator res = null;
    	try {
        	// find the object of the given ID in the database
        	res = (Operator) session.createCriteria(Operator.class).add(Restrictions.idEq(Long.parseLong(id))).uniqueResult();
        } catch (Exception e) {
        	// we don't care
        }
        return res;
    }

    // let this ValueEncoder also serve as a ValueEncoderFactory
    /* (non-Javadoc)
     * @see org.apache.tapestry5.services.ValueEncoderFactory#create(java.lang.Class)
     */
    @Override
    public ValueEncoder<Operator> create(Class<Operator> type) {
        return this;
    }
}
