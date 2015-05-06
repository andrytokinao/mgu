package com.linkeo.si.gestusr.ws;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

import java.io.Serializable;
import java.util.List;

/**
 * Bean RulesResponse is the response object returned by our webservices.
 */
public class RuleEvaluationResponse implements Serializable {
	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = -314203453358341920L;

	/** The action. */
	protected String action;

	/** The input codeCanal. */
	protected String codeCanal;

	/** The input Visitor ID. */
	protected String idVisitor;

	/** The output result after rule evaluation. */
	protected Boolean evaluationResult;
	
	/** The output given type of behavior initialization */
	protected String behaviorInit;

	/** The error code. */
	protected Integer errorCode;

	/** The error message. */
	protected String errorMessage;

	private JSONArray delegateToScript;
	private JSONArray delegateToScriptParameters;


	/**
	 * Instantiates a new rule evaluation response.
	 */
	public RuleEvaluationResponse() {
	}

	/**
	 * Instantiates a new rule evaluation response.
	 *
	 * @param idRule
	 *            the id rule
	 * @param idVisitor
	 *            the id visitor
	 * @param result
	 *            the result
	 */
	public RuleEvaluationResponse(String codeCanal, String idVisitor, Boolean result) {
		this();
		this.codeCanal = codeCanal;
		this.idVisitor = idVisitor;
		this.evaluationResult = result;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "RuleEvaluationResponse [" +
    		(action != null ? "action='" + action + "', " : "") +
    		(codeCanal != null ? "idRule=" + codeCanal + ", " : "") +
    		(idVisitor != null ? "idVisitor='" + idVisitor + "', " : "") +
    		(evaluationResult != null ? "evaluationResult=" + evaluationResult : "") +
    		(behaviorInit != null ? "behaviorInit=" + behaviorInit : "") +
    		(errorCode != null || errorMessage != null ? "error=[" + errorCode + ", " + errorMessage + "]" : "") +
    		"]";
	}

	/**
	 * Gets the action.
	 *
	 * @return the action
	 */
	public String getAction() {
		return action;
	}

	/**
	 * Sets the action.
	 *
	 * @param action the new action
	 */
	public void setAction(String action) {
		this.action = action;
	}

	/**
	 * @return the codeCanal
	 */
	public String getCodeCanal() {
		return codeCanal;
	}

	/**
	 * @param codeCanal the codeCanal to set
	 */
	public void setCodeCanal(String codeCanal) {
		this.codeCanal = codeCanal;
	}

	/**
	 * Gets the id visitor.
	 *
	 * @return the idVisitor
	 */
	public String getIdVisitor() {
		return idVisitor;
	}

	/**
	 * Sets the id visitor.
	 *
	 * @param idVisitor
	 *            the idVisitor to set
	 */
	public void setIdVisitor(String idVisitor) {
		this.idVisitor = idVisitor;
	}

	/**
	 * Gets the evaluation result.
	 *
	 * @return the evaluationResult
	 */
	public Boolean getEvaluationResult() {
		return evaluationResult;
	}

	/**
	 * Sets the evaluation result.
	 *
	 * @param evaluationResult
	 *            the evaluationResult to set
	 */
	public void setEvaluationResult(Boolean evaluationResult) {
		this.evaluationResult = evaluationResult;
	}
	
	/**
	 * Gets the behavior initialization.
	 *
	 * @return the behaviorInit
	 */
	public String getBehaviorInit() {
		return behaviorInit;
	}

	/**
	 * Sets the behavior initialization.
	 *
	 * @param behaviorInit
	 *            the behaviorInit to set
	 */
	public void setBehaviorInit(String behaviorInit) {
		this.behaviorInit = behaviorInit;
	}

	/**
	 * Gets the error code.
	 *
	 * @return the errorCode
	 */
	public Integer getErrorCode() {
		return errorCode;
	}

	/**
	 * Sets the error code.
	 *
	 * @param errorCode
	 *            the errorCode to set
	 */
	public void setErrorCode(Integer errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * Gets the error message.
	 *
	 * @return the errorMessage
	 */
	public String getErrorMessage() {
		return errorMessage;
	}

	/**
	 * Sets the error message.
	 *
	 * @param errorMessage
	 *            the errorMessage to set
	 */
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public void setDelegateToScript(JSONArray delegateToScript) {
		this.delegateToScript = delegateToScript;
	}
	public void accumulateDelegateToScript(String delegateToScript) {
		if (this.delegateToScript == null) {
			this.delegateToScript = new JSONArray();
		}
		this.delegateToScript.add(delegateToScript);
	}
	public JSONArray getDelegateToScript() {
		return delegateToScript;
	}
	public String getDelegateToScript(int index) {
		if (delegateToScript != null && index >= 0 && index < delegateToScript.size()) {
			return delegateToScript.getString(index);
		}
		return null;
	}

	public void setDelegateToScriptParameters(JSONArray delegateToScriptParameters) {
		this.delegateToScriptParameters = delegateToScriptParameters;
	}
	public void accumulateDelegateToScriptParameters(JSONObject delegateToScriptParameters) {
		if (this.delegateToScriptParameters == null) {
			this.delegateToScriptParameters = new JSONArray();
		}
		this.delegateToScriptParameters.add(delegateToScriptParameters);
	}

	public JSONArray getDelegateToScriptParameters() {
		return delegateToScriptParameters;
	}
	public JSONObject getDelegateToScriptParameters(int index) {
		if (delegateToScriptParameters != null && index >= 0 && index < delegateToScriptParameters.size()) {
			return delegateToScriptParameters.getJSONObject(index);
		}
		return null;
	}
}
