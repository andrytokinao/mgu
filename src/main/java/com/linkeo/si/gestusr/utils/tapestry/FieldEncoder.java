package com.linkeo.si.gestusr.utils.tapestry;

import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ValueEncoderFactory;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import com.linkeo.si.gestusr.entities.Field;

/**
 * The Class FieldEncoder.
 */
public class FieldEncoder implements ValueEncoder<Field>, ValueEncoderFactory<Field>{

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
    public String toClient(Field value) {
		// return the given object's ID
        return (value != null ? String.valueOf(value.getId()) : "");
    }

    /* (non-Javadoc)
     * @see org.apache.tapestry5.ValueEncoder#toValue(java.lang.String)
     */
    @Override
    public Field toValue(String id) {
    	Field res = null;
    	if (id != null) {
        	try {
            	// find the object of the given ID in the database
            	res = (Field) session.createCriteria(Field.class).add(Restrictions.idEq(Long.parseLong(id))).uniqueResult();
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
    public ValueEncoder<Field> create(Class<Field> type) {
        return this;
    }
}
