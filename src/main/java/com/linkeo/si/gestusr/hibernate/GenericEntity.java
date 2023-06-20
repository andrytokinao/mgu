package com.linkeo.si.gestusr.hibernate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.Transient;

/**
 * The Class GenericEntity.
 */
public abstract class GenericEntity {
    /**
     * Gets the entity name.
     * By default, returns the class name.
     *
     * @return the entity name
     */


    @JsonIgnore
    @Transient
    public String getEntityName() {
        return this.getClass().getSimpleName();
    }

    /**
     * Gets the entity id.
     *
     * @return the entity id
     */

    @JsonIgnore
    @Transient
    public abstract Object getEntityId();

    public String toString() {
        return this.getEntityName() + "#" + this.getEntityId();
    }
}
