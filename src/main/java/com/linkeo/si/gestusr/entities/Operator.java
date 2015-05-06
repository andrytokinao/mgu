package com.linkeo.si.gestusr.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.beaneditor.NonVisual;

/**
 * The Class Operator.
 */
@Entity
@Table(name = "operator")
public class Operator extends GenericEntity {

	/** The id. */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id_operator")
	@NonVisual
	public Long id;

	/** The name. */
	@Column(name = "name", nullable = false, length = 128)
	public String name;

	/** The require value. */
	@Column(name = "require_value", nullable = false)
	public Integer requireValue;

	/** The handler class. */
	@Column(name = "handler_class", nullable = false, length = 512)
	public String handlerClass;

	@Column(name = "possible_value_type", nullable = true, length = 512)
	public String possibleValueType;

	/* (non-Javadoc)
	 * @see GenericEntity#getEntityId()
	 */
	@Override
	@NonVisual
	public Object getEntityId() {
		return id;
	}

	// The need for an equals() method is discussed at http://www.hibernate.org/109.html
    /* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
    public boolean equals(Object obj) {
        return (obj == this) || (obj instanceof Operator) && id != null && id.equals(((Operator) obj).getId());
    }

    // The need for a hashCode() method is discussed at http://www.hibernate.org/109.html
    /* (non-Javadoc)
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return id == null ? super.hashCode() : id.hashCode();
    }


	/**
	 * Gets the id.
	 *
	 * @return the id
	 */
	public Long getId() {
		return id;
	}

	/**
	 * Sets the id.
	 *
	 * @param id the id to set
	 */
	public void setId(Long id) {
		this.id = id;
	}

	/**
	 * Gets the name.
	 *
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the name.
	 *
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Gets the require value.
	 *
	 * @return the requireValue
	 */
	public Integer getRequireValue() {
		return requireValue;
	}

	/**
	 * Sets the require value.
	 *
	 * @param requireValue the requireValue to set
	 */
	public void setRequireValue(Integer requireValue) {
		this.requireValue = requireValue;
	}

	/**
	 * Gets the handler class.
	 *
	 * @return the handlerClass
	 */
	public String getHandlerClass() {
		return handlerClass;
	}

	/**
	 * Sets the handler class.
	 *
	 * @param handlerClass
	 *            the handlerClass to set
	 */
	public void setHandlerClass(String handlerClass) {
		this.handlerClass = handlerClass;
	}

	/**
	 * @return the possibleValueType
	 */
	public String getPossibleValueType() {
		return possibleValueType;
	}

	@Transient
	private List<ValueType> listOfPossibleValueTypes = null;
	public List<ValueType> getListOfPossibleValueTypes() {
		List<ValueType> res = listOfPossibleValueTypes;
		if (res == null) {
    		res = new ArrayList<ValueType>();
    		String[] arr = StringUtils.split(possibleValueType, ',');
    		for (String v : arr) {
    			try {
    				res.add(ValueType.valueOf(v));
    			} catch (IllegalArgumentException ignored) {
    			} catch (NullPointerException ignored) {
    			}
    		}
		}
		return res;
	}

	/**
	 * @param possibleValueType the possibleValueType to set
	 */
	public void setPossibleValueType(String possibleValueType) {
		this.possibleValueType = possibleValueType;
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Operator");
		if (id != null) {
			builder.append("#").append(id);
		}
		builder.append(" [");
		if (name != null) {
			builder.append("name=").append(name);
		}
		builder.append("]");
		return builder.toString();
	}
}
