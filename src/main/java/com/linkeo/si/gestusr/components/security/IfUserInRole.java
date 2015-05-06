package com.linkeo.si.gestusr.components.security;

import com.linkeo.si.gestusr.services.security.SecurityService;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.corelib.base.AbstractConditional;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Permet de restreindre le rendu de son contenu en fonction des rôles de l'utilisateur courant.
 */
public final class IfUserInRole extends AbstractConditional {
	@Inject
	private SecurityService securityService;

	@Inject
	private ComponentResources componentResources;

	/** Specify a list of some roles the user must be in (test fails if no matching role). */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private String any;

	/** Specify a list of all roles the user must be in (test fails if one unmatching role). */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private String all;

	/** Specify a list of all roles the user must NOT be in (test fails if one matching role). */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private String none;

	/** Specify one role the user must be in (test fails if user is not in this role). */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private String role;

	private Logger log = LoggerFactory.getLogger(this.getClass());


	/**
	 * @return whether user is in role or not
	 */
	@Override
	protected boolean test() {
		boolean res = false;
		boolean criteriaUsed = false;

		String pageName = "[fragment of " + componentResources.getPageName() + "] ";

		String[] listAny = StringUtils.split(any, ", ");
		String[] listAll = StringUtils.split(all, ", ");
		String[] listNone = StringUtils.split(none, ", ");

		if (role != null) {
			criteriaUsed = true;
			res = securityService.isUserInRole(role);
			if (!res) {
				log.trace(pageName + "Access denied: user is not in role '" + role + "'");
			}
		}
		if (listAny != null) {
			criteriaUsed = true;
			res = false;
			for (String currentRole : listAny) {
				if (securityService.isUserInRole(currentRole)) {
					res = true;
					break;
				}
			}
			if (!res) {
				log.trace(pageName + "Access denied: user must be in any of " + ArrayUtils.toString(listAny));
			}
		}
		if (listAll != null) {
			criteriaUsed = true;
			res = true;
			for (String currentRole : listAll) {
				if (!securityService.isUserInRole(currentRole)) {
					res = false;
					if (!res) {
						log.trace(pageName + "Access denied: user is not in role '" + currentRole + "' (must be all in " + ArrayUtils.toString(listAll) + ")");
					}
					break;
				}
			}
		}
		if (listNone != null) {
			criteriaUsed = true;
			res = true;
			for (String currentRole : listNone) {
				if (securityService.isUserInRole(currentRole)) {
					res = false;
					if (!res) {
						log.trace(pageName + "Access denied: user is in role '" + currentRole + "' (must be none in " + ArrayUtils.toString(listNone) + ")");
					}
					break;
				}
			}
		}

		if (!criteriaUsed) {
			res = false;
			log.warn(pageName + "Access denied: no criteria");
		}

		return res;
	}
}
