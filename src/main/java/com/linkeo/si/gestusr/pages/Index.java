package com.linkeo.si.gestusr.pages;

import com.linkeo.si.gestusr.entities.Rule;
import com.linkeo.si.gestusr.services.security.SecurityService;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SetupRender;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

import java.util.ArrayList;
import java.util.List;

/**
 * The Class Index.
 */
public class Index {

	/** The session. */
	@Inject
	private Session session;

	/** The rule. */
	@Property
	private Rule rule;

	@Inject
	private SecurityService securityService;

	@Property
	private BeanModel<Rule> _rulesModel;

	@Inject
	private BeanModelSource _beanModelSource;

	@Inject
	private ComponentResources _componentResources;

	@Inject
	private Messages messages;

	@SetupRender
	void setupRender() {
		List<String> listCols = new ArrayList<String>(3);
		if (securityService.isUserInRole("ROLE_ADMIN")) {
			listCols.add("id");
		}
		listCols.add("codeCanal");
		listCols.add("nom");
		listCols.add("action");
		if (_rulesModel == null) {
			_rulesModel = _beanModelSource.createDisplayModel(Rule.class, _componentResources.getMessages());
			if (securityService.isUserInRole("ROLE_ADMIN")) {
				_rulesModel.get("id").label(messages.get("rule.id")).sortable(true);
				_rulesModel.get("codeCanal").label(messages.get("rule.codeCanal")).sortable(true);
			}
			_rulesModel.get("nom").label(messages.get("rule.nom")).sortable(true);
			_rulesModel.add("action", null).label(messages.get("action")).sortable(false);
		}
		_rulesModel.include(listCols.toArray(new String[listCols.size()]));
		_rulesModel.reorder(listCols.toArray(new String[listCols.size()]));
	}

	/**
	 * Gets the rules.
	 * 
	 * @return the rules
	 */
	public List<Rule> getRules() {
		Criteria crit = session.createCriteria(Rule.class);
		if (StringUtils.isNotBlank(securityService.getUserClient())) {
			crit.add(Restrictions.in("codeCanal", securityService.getUserCodesBoutons()));
		}
		return crit.list();
	}

	@CommitAfter
	void onEnable(Long id) {
		rule = (Rule) session.createCriteria(Rule.class).add(Restrictions.idEq(id)).uniqueResult();
		rule.setEnabled(true);
		session.saveOrUpdate(rule);
	}

	@CommitAfter
	void onDesable(Long id) {
		rule = (Rule) session.createCriteria(Rule.class).add(Restrictions.idEq(id)).uniqueResult();
		rule.setEnabled(false);
		session.saveOrUpdate(rule);
	}
	
	@CommitAfter
	void onDelete(Long id) {
		rule = (Rule) session.createCriteria(Rule.class).add(Restrictions.idEq(id)).uniqueResult();
		session.delete(rule);
	}
}
