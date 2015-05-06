package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.entities.Rule;

import java.io.Serializable;

/**
 * The Class RuleEvaluationContext.
 */
public class RuleEvaluationContext implements Serializable {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 1L;

	/** The log prefix. */
	private String logPrefix;

	/** The rule. */
	private Rule rule;

	/** The piwik visitor id. */
	private String visitorId;

	/** The piwik site id. */
	private Integer siteId;

	/** The code canal. */
	private String codeCanal;

	/**
	 * Instantiates a new rule evaluation context.
	 */
	public RuleEvaluationContext() {
	}

	/**
	 * Gets the log prefix.
	 *
	 * @return the log prefix
	 */
	public String getLogPrefix() {
		return logPrefix;
	}

	/**
	 * Sets the log prefix.
	 *
	 * @param logPrefix
	 *            the new log prefix
	 */
	public void setLogPrefix(String logPrefix) {
		this.logPrefix = logPrefix;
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
	 * @param rule
	 *            the new rule
	 */
	public void setRule(Rule rule) {
		this.rule = rule;
	}

	/**
	 * Gets the visitor id.
	 *
	 * @return the visitor id
	 */
	public String getVisitorId() {
		return visitorId;
	}

	/**
	 * Sets the visitor id.
	 *
	 * @param visitorId
	 *            the new visitor id
	 */
	public void setVisitorId(String visitorId) {
		this.visitorId = visitorId;
	}

	public Integer getSiteId() {
		return siteId;
	}

	public void setSiteId(Integer siteId) {
		this.siteId = siteId;
	}

	/**
	 * Gets the code canal.
	 *
	 * @return the code canal
	 */
	public String getCodeCanal() {
		return codeCanal;
	}

	/**
	 * Sets the code canal.
	 *
	 * @param codeCanal
	 *            the new code canal
	 */
	public void setCodeCanal(String codeCanal) {
		this.codeCanal = codeCanal;
	}
}
