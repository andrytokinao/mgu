package com.linkeo.si.gestusr.entities;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.apache.tapestry5.beaneditor.NonVisual;

/**
 * The Class Field.
 */
@Entity
@Table(name = "field")
public class Field extends GenericEntity {
	/** The id. */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id_field")
	@NonVisual
	public Long id;

	/** The name. */
	@Column(name = "name", nullable = false)
	public String name;

	@Column(name = "mapping_key", nullable = false)
	public String mappingKey;

	@Enumerated(EnumType.STRING)
	@Column(name = "value_type")
	public ValueType valueType;

	@Basic
	@Column(name = "allowed_values")
	public String allowedValues;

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
        return (obj == this) || (obj instanceof Field) && id != null && id.equals(((Field) obj).getId());
    }

    // The need for a hashCode() method is discussed at http://www.hibernate.org/109.html
    /* (non-Javadoc)
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return id == null ? super.hashCode() : id.hashCode();
    }

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Field");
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
	 * @return the mappingKey
	 */
	public String getMappingKey() {
		return mappingKey;
	}

	/**
	 * @param mappingKey the mappingKey to set
	 */
	public void setMappingKey(String key) {
		this.mappingKey = key;
	}

	/**
	 * @return the valueType
	 */
	public ValueType getValueType() {
		return valueType;
	}

	/**
	 * @param valueType the valueType to set
	 */
	public void setValueType(ValueType valueType) {
		this.valueType = valueType;
	}

	/**
	 * @param allowedValues the allowed values to set (as a string, values are separated by ',' char)
	 */
	public void setAllowedValues(String allowedValues) {
		this.allowedValues = allowedValues;
	}
	public String getAllowedValues() {
		return this.allowedValues;
	}
}
