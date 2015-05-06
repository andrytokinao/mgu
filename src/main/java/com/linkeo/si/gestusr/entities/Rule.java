package com.linkeo.si.gestusr.entities;

import java.util.Collection;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

import org.apache.tapestry5.beaneditor.NonVisual;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;
import org.hibernate.annotations.Index;

/**
 * The Class Rule.
 */
@Entity
@Table(name = "rule")
public class Rule extends GenericEntity {

	/** The id. */
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "id_rule")
	public Long id;

	/** The code canal. */
	@Index(name = "idx_code_canal")
	@Column(name = "code_canal", nullable = false, length = 255)
	public String codeCanal;

	/** The code canal. */
	@Column(name = "nom", nullable = false, length = 255)
	public String nom;

	/** The code canal. */
	@Column(name = "description", nullable = true, length = 2048)
	public String description;
	
	@Enumerated(EnumType.STRING)
	@Column(name = "behavior_type")
	public BehaviorType behaviorType;
	
	@Column(name = "enabled", nullable= false)
	public Boolean enabled;
	
	/** The criterias. */
	@OneToMany(mappedBy = "rule", orphanRemoval = true, fetch = FetchType.LAZY)
	@Cascade({ CascadeType.DELETE, CascadeType.LOCK, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH, CascadeType.SAVE_UPDATE })
	@OrderBy(value = "id")
	public Set<Criteria> criterias;

	// The need for an equals() method is discussed at http://www.hibernate.org/109.html
    /* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
    public boolean equals(Object obj) {
        return (obj == this) || (obj instanceof Rule) && id != null && id.equals(((Rule) obj).getId());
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
		builder.append("Rule");
		if (id != null) {
			builder.append("#").append(id);
		}
		builder.append(" [");
		if (codeCanal != null)
			builder.append("codeCanal=\"").append(codeCanal).append("\"");
		builder.append("]");
		return builder.toString();
	}

	/* (non-Javadoc)
	 * @see GenericEntity#getEntityId()
	 */
	@Override
	@NonVisual
	public Object getEntityId() {
		return id;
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
	 * Gets the code canal.
	 *
	 * @return the codeCanal
	 */
	public String getCodeCanal() {
		return codeCanal;
	}

	/**
	 * Sets the code canal.
	 *
	 * @param codeCanal the codeCanal to set
	 */
	public void setCodeCanal(String codeCanal) {
		this.codeCanal = codeCanal;
	}
	
	/**
	 * Gets the behavior type.
	 * 
	 * @return the behaviorType
	 */
	public BehaviorType getBehaviorType() {
		return behaviorType;
	}

	/**
	 * Sets the behavior type.
	 * 
	 * @param behaviorType the behaviorType to set
	 */
	public void setBehaviorType(BehaviorType behaviorType) {
		this.behaviorType = behaviorType;
	}


	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	/**
	 * Gets the enabled.
	 * 
	 * @return the enabled
	 */
	public Boolean getEnabled() {
		return enabled;
	}

	/**
	 * Sets the enabled.
	 * 
	 * @param enabled the enabled to set
	 */
	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}

	/**
	 * Gets the criterias.
	 *
	 * @return the criterias set
	 */
	public Set<Criteria> getCriterias() {
		return criterias;
	}

	/**
	 * Adds the criteria.
	 *
	 * @param c the c
	 * @return true, if successful
	 */
	public boolean addCriteria(Criteria c) {
		return this.getCriterias().add(c);
	}

	/**
	 * Adds the all criteria.
	 *
	 * @param collection the collection
	 */
	public void addAllCriteria(Collection<Criteria> collection) {
		for (Criteria c : collection) {
			this.getCriterias().add(c);
		}
	}

	/**
	 * Removes the criteria.
	 *
	 * @param c the c
	 * @return true, if successful
	 */
	public boolean removeCriteria(Criteria c) {
		return this.getCriterias().remove(c);
	}
}
