package com.linkeo.si.gestusr.entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;

import com.linkeo.si.gestusr.utils.CoreUtils;
import org.apache.tapestry5.ValidationException;
import org.apache.tapestry5.beaneditor.NonVisual;

/**
 * The Class Criteria.
 */
@Entity
@Table(name = "criteria")
public class Criteria extends GenericEntity {

	/** The id. */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id_criteria")
	@NonVisual
	public Long id;

	/** The rule. */
	@ManyToOne( fetch = FetchType.EAGER )
	@JoinColumn(name="id_rule")
    public Rule rule;

	/** The field. */
	@ManyToOne( fetch = FetchType.EAGER )
	@JoinColumn(name="id_field")
    public Field field;

	/** The op. */
	@ManyToOne( fetch = FetchType.EAGER )
	@JoinColumn(name="id_operator")
    public Operator op;

	/** The value. */
	@Column(name = "value", nullable = true)
	public String value;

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
        return (obj == this) || (obj instanceof Criteria) && id != null && id.equals(((Criteria) obj).getId());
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
     * Validate.
     *
     * @throws ValidationException the validation exception
     */
    @PrePersist
    @PreUpdate
    public void validate() throws ValidationException {
        // Validate syntax...
        if (op != null && CoreUtils.getAsBoolean(op.getRequireValue()) && value == null) {
            throw new ValidationException("A value is required when using operator '" + op.getName() + "'");
        }
    }

    /*
	 * (non-Javadoc)
	 *
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append("Criteria");
		if (id != null) {
			builder.append("#").append(id);
		}
		builder.append(" [");
		if (rule != null) {
			builder.append("Rule#").append(rule.getId()).append(", ");
		}
		if (field != null) {
			builder.append("field=\"").append(field.getName()).append("\", ");
		}
		if (op != null) {
			builder.append("op=\"").append(op.getName()).append("\", ");
		}
		if (value != null) {
			builder.append("value=\"").append(value).append("\"");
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
	 * Gets the rule.
	 *
	 * @return the rule
	 */
	public Rule getRule() {
		return rule;
	}

	/**
	 * Sets the rule.
	 *
	 * @param rule the rule to set
	 */
	public void setRule(Rule rule) {
		this.rule = rule;
	}

	/**
	 * Gets the field.
	 *
	 * @return the field
	 */
	public Field getField() {
		return field;
	}

	/**
	 * Sets the field.
	 *
	 * @param field the field to set
	 */
	public void setField(Field field) {
		this.field = field;
	}

	/**
	 * Gets the op.
	 *
	 * @return the op
	 */
	public Operator getOp() {
		return op;
	}

	/**
	 * Sets the op.
	 *
	 * @param op the op to set
	 */
	public void setOp(Operator op) {
		this.op = op;
	}

	/**
	 * Gets the value.
	 *
	 * @return the value
	 */
	public String getValue() {
		return value;
	}

	/**
	 * Sets the value.
	 *
	 * @param value the value to set
	 */
	public void setValue(String value) {
		this.value = value;
	}
}
