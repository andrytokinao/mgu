/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

import com.jayway.jsonpath.JsonPath;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.entities.Rule;
import com.linkeo.si.gestusr.entities.ValueType;
import com.linkeo.si.gestusr.ws.RuleEvaluationResponse;
import com.linkeo.si.gestusr.ws.WsUtils;
import com.linkeo.si.gestusr.entities.Criteria;
import com.linkeo.si.gestusr.ws.WsConstants;
import com.linkeo.si.gestusr.ws.WsParameters;
import com.linkeo.si.gestusr.ws.evaluate.evaluator.Evaluator;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.FastDateFormat;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.joda.time.Duration;
import org.slf4j.Logger;

import java.net.URL;
import java.net.URLConnection;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The Class RuleEvaluationService.
 * 
 * Exemple d'appel : http://qg-rd-0027:8080/buttonrules/service.do?action=evaluate&codeCanal=firstOne&idSite=1&idVisitor=0e5b44ddf5d5b2fb
 *                   http://localhost:8080/buttonrules/service.do?action=evaluate&codeCanal=BLBLA1&idVisitor=da0a356c577a4374&idSite=7
 * 
 * @author francois
 */
public class RuleEvaluationServiceImpl implements RuleEvaluationService {
	private static final String PIWIK_URL_BASE = Config.getEnv("piwik.urlbase", "http://si.linkeo.it/piwik");
	private static final String PIWIK_TOKEN = Config.getEnvAsPassword("piwik.token", "cb7d9d4a3d48378e2a089849e52b0efa");

	private static final String PREFIX_CURRENTDATE = "currentDate.";
	private static final String PREFIX_PIWIK = "piwik.";

    private static final String PREFIX_SUBSTRACT = "substract:";
	private static final String PREFIX_DELEGATE_TO_SCRIPT = "delegateToScript:";

	private static final int PIWIK_CONNECT_TIMEOUT = Config.getEnvAsInteger("piwik.read_timeout", 2000);
	private static final int PIWIK_READ_TIMEOUT = Config.getEnvAsInteger("piwik.read_timeout", 5000);

	private static final int MAX_RETRIES = Config.getEnvAsInteger("piwik.max_retries_if_empty", 2);

	@Inject
	private Logger log;

	public void evaluate(RuleEvaluationResponse result, WsParameters request) throws EvaluationException {
		assert result != null;
		assert request != null;

		RuleEvaluationContext serviceContext = new RuleEvaluationContext();
		try {
			preProcess(result, request, serviceContext);
			if (result.getErrorCode() == null && preProcessCheck(result, request, serviceContext)) {
				process(result, request, serviceContext);
				postProcess(result, request, serviceContext);
			}
		} catch (EvaluationException exc) {
			log.error("Exception occurred => rollback", exc);
			customCancellation(result, request, serviceContext);
			throw exc;
		} catch (Exception exc) {
			log.error("Exception occurred => rollback", exc);
			customCancellation(result, request, serviceContext);
			throw new EvaluationException(exc);
		}
	}

	@Inject
	private Session session;

	/**
	 * Prepare request processing (initialization, etc.).
	 * 
	 * @param result
	 *            the result bean
	 * @param request
	 *            the HTTP request object
	 * @param serviceContext
	 *            the service context
	 * @throws EvaluationException
	 *             the evaluation exception
	 */
	protected void preProcess(RuleEvaluationResponse result, WsParameters request, RuleEvaluationContext serviceContext) throws EvaluationException {
		assert result != null;
		assert request != null;
		assert serviceContext != null;

		String codeCanal = StringUtils.trim(request.getParameter("codeCanal"));
		if (StringUtils.isBlank(codeCanal)) {
			result.setErrorCode(WsUtils.RESULT_ERROR_CODE_DATA_NOT_FOUND);
			result.setErrorMessage("codeCanal parameter is required");
			return;
		}
		serviceContext.setCodeCanal(codeCanal);

		String idVisitor = StringUtils.trim(request.getParameter("idVisitor"));
		if (StringUtils.isBlank(idVisitor)) {
			result.setErrorCode(WsUtils.RESULT_ERROR_CODE_DATA_NOT_FOUND);
			result.setErrorMessage("idVisitor parameter is required");
			return;
		}
		serviceContext.setVisitorId(idVisitor);

		Integer idSite = WsUtils.getAsInteger(request.getParameter("idSite"));
		if (idSite == null) {
			result.setErrorCode(WsUtils.RESULT_ERROR_CODE_DATA_NOT_FOUND);
			result.setErrorMessage("idSite parameter is required");
			return;
		}
		serviceContext.setSiteId(idSite);
	}

	/**
	 * Execute some pre-process checks.
	 * Do some basic checks by default.
	 * 
	 * @param result
	 *            the result bean
	 * @param request
	 *            the HTTP request object
	 * @param serviceContext
	 *            the service context
	 * @return true if everything is ok, or false otherwise
	 */
	protected boolean preProcessCheck(RuleEvaluationResponse result, WsParameters request, RuleEvaluationContext serviceContext) {
		assert result != null;
		assert request != null;
		assert serviceContext != null;

		boolean res = false;
		if (result.getErrorCode() == null && result.getErrorMessage() == null) {
			result.setCodeCanal(serviceContext.getCodeCanal());
			res = true;
			serviceContext.setRule((Rule) session.createCriteria(Rule.class)
					.add(Restrictions.gt("enabled", 0))
					.add(Restrictions.eq("codeCanal", serviceContext.getCodeCanal()))
					.uniqueResult());
			if (serviceContext.getRule() == null) {
				result.setErrorCode(WsUtils.RESULT_ERROR_CODE_DATA_NOT_FOUND);
				result.setErrorMessage("No active rule found for this code canal");
				res = false;
			} else {
				result.setIdVisitor(serviceContext.getVisitorId());
				serviceContext.setLogPrefix(String.format("[Rule#%s / Visitor#%s] ", serviceContext.getCodeCanal(), result.getIdVisitor()));
			}
		}
		return res;
	}

	/**
	 * Process the request.
	 * 
	 * @param result
	 *            the result
	 * @param request
	 *            the request
	 * @param serviceContext
	 *            the service context
	 * @throws EvaluationException
	 *             the evaluation exception
	 */
	protected void process(RuleEvaluationResponse result, WsParameters request, RuleEvaluationContext serviceContext) throws EvaluationException {
		assert result != null;
		assert request != null;
		assert serviceContext != null;

		final String specificLogPrefix = serviceContext.getLogPrefix() + "[process] ";

		try {
			log.info(specificLogPrefix + "Evaluating " + serviceContext.getRule() + "...");

			Set<Criteria> criterias = serviceContext.getRule().getCriterias();
			boolean evalResult = true;
			if (criterias == null || criterias.isEmpty()) {
				log.debug(specificLogPrefix + "Rule contains no criteria => evaluation result is " + evalResult + ".");
			} else {
				JSONObject json = null;
				for (Criteria cr : criterias) {
					if (json == null && cr.getField() != null && StringUtils.startsWithIgnoreCase(cr.getField().getMappingKey(), PREFIX_PIWIK)) {
						json = retrievePiwikData(specificLogPrefix, serviceContext.getVisitorId(), serviceContext.getSiteId());
					}
					try {
						evalResult = evaluateCriteria(result, specificLogPrefix, serviceContext, cr, json);
						/* stop rule evaluation as soon as possible */
						if (!evalResult) {
							break;
						}
					} catch (EvaluationException e) {
						throw e;
					} catch (Exception e) {
						throw new EvaluationException("Exception while evaluation criteria", e);
					}
				}
			}
			result.setEvaluationResult(evalResult);
			if (evalResult) {
				String behaviorType = serviceContext.getRule().getBehaviorType() != null ? serviceContext.getRule().getBehaviorType().toString() : "";
				result.setBehaviorInit(behaviorType);
			}
		} catch (EvaluationException exc) {
			throw exc;
		} catch (Exception exc) {
			throw new EvaluationException(exc);
		}
	}

	/**
	 * Evaluate criteria.
	 * 
	 * @param logPrefix
	 *            the specific log prefix
	 * @param serviceContext
	 *            the service context
	 * @param cr
	 *            the criteria
	 * @param json
	 *            the piwik data
	 * @return the evaluation result
	 * @throws EvaluationException
	 *             if something goes wrong
	 */
	boolean evaluateCriteria(RuleEvaluationResponse result, String logPrefix, RuleEvaluationContext serviceContext, Criteria cr, JSONObject json) throws EvaluationException {
		assert logPrefix != null;
		assert cr != null;
		assert serviceContext != null;

		boolean evalResult;
		try {
			final String specificLogPrefix = String.format("%s [evaluateCriteria #%d] ", logPrefix, cr.getId());

			log.debug(specificLogPrefix + "Evaluating " + cr + "...");

			/* some sanity checks */
			if (cr.getField() == null) {
				throw new EvaluationException("Field is required");
			}
			if (cr.getField().getMappingKey() == null) {
				throw new EvaluationException("Mapping key is required for field '" + cr.getField().getName() + "'");
			}
			if (cr.getOp() == null) {
				throw new EvaluationException("Operator is required");
			}
			if (cr.getOp().getHandlerClass() == null) {
				throw new EvaluationException("Handler is required for operator '" + cr.getOp().getName() + "'");
			}

			if (cr.getValue() == null) {
				throw new EvaluationException("value expected is null");
			}
			
			if (!StringUtils.contains(cr.getOp().getPossibleValueType(), cr.getField().getValueType().toString())) {
				throw new EvaluationException("Invalid comparaison between operator and value type");
			}

			StringBuilder logLine = new StringBuilder(specificLogPrefix).append("Field '").append(cr.getField().getName()).append("'=> ");

			/* compute value for criteria field */
			String value = null;
			if (StringUtils.startsWithIgnoreCase(cr.getField().getMappingKey(), PREFIX_DELEGATE_TO_SCRIPT)) {
				String script = StringUtils.removeStartIgnoreCase(cr.getField().getMappingKey(), PREFIX_DELEGATE_TO_SCRIPT);
				result.accumulateDelegateToScript(script);
				JSONObject jsonParams = new JSONObject();
				jsonParams.accumulate("op", cr.getOp().getName());
				if (cr.getField().getValueType().equals(ValueType.timeMinutes)) {
					jsonParams.accumulate("value", getDurationFromTimeMinutesPattern(cr.getValue()).getStandardSeconds());
				} else {
					jsonParams.accumulate("value", cr.getValue());
				}
				result.accumulateDelegateToScriptParameters(jsonParams);
				logLine.append(" => delegate to script '").append(script).append("'");
				log.debug(logLine.toString());
				return true;
			} else if (StringUtils.startsWithIgnoreCase(cr.getField().getMappingKey(), PREFIX_SUBSTRACT)) {
				if (!cr.getField().getValueType().equals(ValueType.numeric) && !cr.getField().getValueType().equals(ValueType.time)) {
					throw new EvaluationException("Mapping key prefix is not compatible with value type");
				}
				String mappingKey = StringUtils.removeStartIgnoreCase(cr.getField().getMappingKey(), PREFIX_SUBSTRACT);
				String[] operandes = StringUtils.split(mappingKey, ',');
				if (operandes == null || operandes.length != 2 || StringUtils.isBlank(operandes[0]) || StringUtils.isBlank(operandes[1])) {
					throw new EvaluationException("malformed mapping key");
				}
				String op1 = retrieveValue(serviceContext, operandes[0], cr.getField().getValueType(), json);
				String op2 = retrieveValue(serviceContext, operandes[1], cr.getField().getValueType(), json);

				if (op1 != null && StringUtils.isNumeric(op1)) {
					if (op2 != null && StringUtils.isNumeric(op2)) {
						value = String.valueOf(Long.parseLong(op1) - Long.parseLong(op2));
					} else if (cr.getField().getValueType().equals(ValueType.time)) {
						value = String.valueOf(Math.abs(Long.parseLong(op1) - new Date().getTime()/1000L));
					} else {
						value = op1;
					}
				}
			} else {
				value = retrieveValue(serviceContext, cr.getField().getMappingKey(), cr.getField().getValueType(), json);
			}

			if (value == null) {
				throw new EvaluationException("value computed is null");
			}

			/* compare computed value to expected one */

			Class<?> opHandlerClass = Class.forName(cr.getOp().getHandlerClass());

			if (!ArrayUtils.contains(opHandlerClass.getInterfaces(), Evaluator.class)) {
				log.error(specificLogPrefix + "Operator handler must implements " + Evaluator.class.getSimpleName() + " interface");
				throw new EvaluationException("Invalid handler for operator");
			}
			switch (cr.getField().getValueType()) {
				case numeric: {
						if (!WsUtils.isInteger(cr.getValue())) {
							throw new EvaluationException("Invalid value to be compared");
						}
						Integer expected = WsUtils.getAsInteger(cr.getValue());
						Integer actual = WsUtils.getAsInteger(value);
						Evaluator<Integer> ev = (Evaluator<Integer>) opHandlerClass.newInstance();
						evalResult = ev.evaluate(actual, expected);
						logLine.append("expected value:").append(cr.getValue()).append(" / got:").append(value);
					}
					break;
				case time: {
						Duration expected = getDurationFromTimePattern(cr.getValue());
						Duration actual = getDurationFromTimePattern(value);
						Evaluator<Duration> ev = (Evaluator<Duration>) opHandlerClass.newInstance();
						evalResult = ev.evaluate(actual, expected);
						logLine.append("expected value:").append(expected.toPeriod().toString());
						logLine.append(" / got:").append(actual.toPeriod().toString());
					}
					break;
				case timeMinutes: {
					Duration expected = getDurationFromTimeMinutesPattern(cr.getValue());
					Duration actual = getDurationFromTimeMinutesPattern(value);
					Evaluator<Duration> ev = (Evaluator<Duration>) opHandlerClass.newInstance();
					evalResult = ev.evaluate(actual, expected);
					logLine.append("expected value:").append(expected.toPeriod().toString());
					logLine.append(" / got:").append(actual.toPeriod().toString());
				}
				break;
				case text:
				default: {
						Evaluator<String> ev = (Evaluator<String>) opHandlerClass.newInstance();
						evalResult = ev.evaluate(value, cr.getValue());
						logLine.append("expected value:").append(cr.getValue()).append(" / got:").append(value);
					}
					break;
			}

			logLine.append(" => evaluation result:").append(evalResult);
			log.debug(logLine.toString());
		} catch (ClassNotFoundException e) {
			throw new EvaluationException("Unable to instance Evaluator for operator" + (cr.getOp() != null ? " '" + cr.getOp().getName() + "'" : ""), e);
		} catch (InstantiationException e) {
			throw new EvaluationException("Unable to instance Evaluator for operator" + (cr.getOp() != null ? " '" + cr.getOp().getName() + "'" : ""), e);
		} catch (IllegalAccessException e) {
			throw new EvaluationException("Unable to instance Evaluator for operator" + (cr.getOp() != null ? " '" + cr.getOp().getName() + "'" : ""), e);
		}
		return evalResult;
	}

	private String retrieveValue(RuleEvaluationContext serviceContext, String mappingKey, ValueType valueType, JSONObject json) throws EvaluationException {
		String value = null;
		if (StringUtils.startsWithIgnoreCase(mappingKey, PREFIX_PIWIK)) {
			if (json == null || json.isEmpty()) {
				throw new EvaluationException("json is required");
			}
            String overridenMappingKey = null;
			try {
				if (StringUtils.startsWithIgnoreCase(mappingKey, PREFIX_PIWIK + "lastVisits[")) {
					Integer nbVisits = WsUtils.getAsInteger(obtainPiwikValueForMappingKey(serviceContext.getLogPrefix(), json, "visitsAggregated", ValueType.numeric));
					Integer nbAskedVisits = null;
					final Matcher matcher = Pattern.compile("lastVisits\\[(\\d+)\\].+").matcher(StringUtils.removeStartIgnoreCase(mappingKey, PREFIX_PIWIK));
					if (matcher.find()) {
						if (matcher.groupCount() == 1) {
							nbAskedVisits = WsUtils.getAsInteger(matcher.group(1));
						}
						if (nbAskedVisits != null && nbVisits != null) {
							if (nbAskedVisits > (nbVisits - 1)) {
								log.debug(serviceContext.getLogPrefix() + "Unable to obtain lastVisits[" + nbAskedVisits + "]: value of visitsAggregated is " + nbVisits + " => max accessible index is " + (nbVisits - 1));
								return null;
							}
						}
					}
				}
                if (StringUtils.endsWithIgnoreCase(mappingKey, "referrerUrl")) {
                    String commonMappingPrefix = StringUtils.removeEndIgnoreCase(StringUtils.removeStartIgnoreCase(mappingKey, PREFIX_PIWIK), "referrerUrl");
                    String referrerType = obtainPiwikValueForMappingKey(serviceContext.getLogPrefix(), json, commonMappingPrefix + "referrerType", ValueType.text);
                    log.info(serviceContext.getLogPrefix() + "referrerType:'" + referrerType + "'");
                    if (StringUtils.equals(referrerType, "search")) {
                        overridenMappingKey = commonMappingPrefix + "referrerSearchEngineUrl";
                    } else if (StringUtils.equals(referrerType, "direct")) {
                        return "";
                    } else if (!StringUtils.equals(referrerType, "website")) {
                        log.debug(serviceContext.getLogPrefix() + "Unexpected value for key '" + mappingKey + "': '" + referrerType + "'.");
                    }
                    log.info(serviceContext.getLogPrefix() + "overriden mappingKey:'" + overridenMappingKey + "'");
                }
			} catch (Exception e) {
				throw new EvaluationException(e);
			}
            value = obtainPiwikValueForMappingKey(serviceContext.getLogPrefix(), json, StringUtils.removeStartIgnoreCase(StringUtils.defaultString(overridenMappingKey, mappingKey), PREFIX_PIWIK), valueType);
		} else if (StringUtils.startsWithIgnoreCase(mappingKey, PREFIX_CURRENTDATE)) {
			value = obtainDateValueForMappingKey(serviceContext.getLogPrefix(), new Date(), StringUtils.removeStartIgnoreCase(mappingKey, PREFIX_CURRENTDATE));
		}
		return value;
	}


	/**
	 * @param value can be either 'hh:mm', or a nb of seconds
	 * @return the Duration
	 */
	private Duration getDurationFromTimePattern(String value) throws EvaluationException {
		final Long timeInSeconds;
		if (StringUtils.isNumeric(value)) {
			timeInSeconds = WsUtils.getAsLong(value);
			if (timeInSeconds == null) {
				throw new EvaluationException("Invalid value to be compared");
			}
		} else {
			Matcher m = WsConstants.timePattern.matcher(value);
			if (!m.find() || m.groupCount() != 2) {
				throw new EvaluationException("Invalid value to be compared");
			}
			Integer heures = WsUtils.getAsInteger(m.group(1));
			Integer minutes = WsUtils.getAsInteger(m.group(2));

			if (heures == null || heures < 0 || minutes == null || minutes < 0 || minutes > 59) {
				throw new EvaluationException("Invalid value to be compared");
			}

			timeInSeconds = (minutes + heures * 60) * 60L;
		}
		return new Duration(timeInSeconds * 1000L).toStandardMinutes().toStandardDuration();
	}

	/**
	 * @param value can be either 'mm:ss', or a nb of seconds
	 * @return the Duration
	 */
	private Duration getDurationFromTimeMinutesPattern(String value) throws EvaluationException {
		final Long timeInSeconds;
		if (StringUtils.isNumeric(value)) {
			timeInSeconds = WsUtils.getAsLong(value);
			if (timeInSeconds == null) {
				throw new EvaluationException("Invalid value to be compared");
			}
		} else {
			Matcher m = WsConstants.timeMinutesPattern.matcher(value);
			if (!m.find() || m.groupCount() != 2) {
				throw new EvaluationException("Invalid value to be compared");
			}
			Integer minutes = WsUtils.getAsInteger(m.group(1));
			Integer secondes = WsUtils.getAsInteger(m.group(2));

			if (minutes == null || minutes < 0 || secondes == null || secondes < 0 || secondes > 59) {
				throw new EvaluationException("Invalid value to be compared");
			}

			timeInSeconds = (secondes + minutes * 60L);
		}
		return new Duration(timeInSeconds * 1000L).toStandardSeconds().toStandardDuration();
	}

	/**
	 * @param specificLogPrefix specific log
	 * @param idVisitor the piwik visitor ID
	 * @param idSite the piwik site ID
	 * @return the JSON object returned by piwik
	 * @throws EvaluationException if smthg went wrong
	 */
	private JSONObject retrievePiwikData(final String specificLogPrefix, String idVisitor, int idSite) throws EvaluationException {
		JSONObject json = null;

		int nbRetry = 0;

		try {
			URL url = new URL(PIWIK_URL_BASE + "/index.php?module=API&method=Live.getVisitorProfile&idSite=" + idSite + "&visitorId=" + idVisitor + "&format=JSON&token_auth=" + PIWIK_TOKEN);
			while (nbRetry < MAX_RETRIES && (json == null || json.isEmpty())) {
				log.debug(specificLogPrefix + "Retrieving Piwik data using URL: " + url);
				URLConnection urlConn = url.openConnection();
				if (urlConn != null) {
					urlConn.setReadTimeout(PIWIK_READ_TIMEOUT);
					urlConn.setConnectTimeout(PIWIK_CONNECT_TIMEOUT);
				}
				try {
					if (urlConn != null && urlConn.getInputStream() != null) {
						String piwikJson = IOUtils.toString(urlConn.getInputStream(), "UTF-8");
						if (StringUtils.equals(piwikJson, "[]")) {
							log.debug(specificLogPrefix + "Piwik response is empty");
						} else {
							json = JSONObject.fromObject(piwikJson);
							if (json.containsKey("result") && StringUtils.equals(json.getString("result"), "error")) {
								throw new Exception(json.getString("message"));
							}
						}
					}
				} finally {
					if (urlConn != null && urlConn.getInputStream() != null) {
						urlConn.getInputStream().close();
					}
				}
				nbRetry++;
				if (nbRetry < MAX_RETRIES && (json == null || json.isEmpty())) {
					log.debug(specificLogPrefix + "Piwik json is empty. Let's sleep 1s then retry...");
					try {
						Thread.sleep(1000L);
					} catch (InterruptedException ignored) {
						// we don't care
					}
				}
			}
		} catch (JSONException e) {
			throw new EvaluationException("Exception while parsing piwik response", e);
		} catch (Exception e) {
			throw new EvaluationException("Exception while calling piwik", e);
		}

		if (log.isTraceEnabled()) {
			log.trace(specificLogPrefix + "Analyzing received piwik data: " + json.toString());
		}
		return json;
	}

	/**
	 * @see org.apache.commons.lang.time.FastDateFormat
	 */
	private String obtainDateValueForMappingKey(String logPrefix, Date currentDate, String keyPath) throws EvaluationException {
		// if nothing to look for or nothing to search in, return quickly.
		if (currentDate == null || StringUtils.isBlank(keyPath)) {
			return null;
		}

		final String specificLogPrefix = logPrefix + "[obtainDateValueForMappingKey] ";

		String res = null;

		if (StringUtils.equalsIgnoreCase(keyPath, "hour")) {
			res = FastDateFormat.getInstance("HH'h'mm", Locale.FRANCE).format(currentDate);
		} else if (StringUtils.equalsIgnoreCase(keyPath, "dayNameOfWeek")) {
			res = FastDateFormat.getInstance("EEEE", Locale.FRANCE).format(currentDate);
		} else {
			log.warn(specificLogPrefix + "Unknown keyPath '" + PREFIX_CURRENTDATE + keyPath + "'");
		}

		return res;
	}

	/** @see https://code.google.com/p/json-path/ */
	private String obtainPiwikValueForMappingKey(String logPrefix, JSONObject json, String keyPath, ValueType type) throws EvaluationException {
		// if nothing to look for or nothing to search in, return quickly.
		if (json == null || StringUtils.isBlank(keyPath) || type == null) {
			return null;
		}

		// final String specificLogPrefix = logPrefix + "[obtainPiwikValueForMappingKey] ";

		String res = null;
		try {
			String path = "$." + keyPath;
			if (JsonPath.isPathDefinite(path)) {
				Object o = JsonPath.read(json, path);
				if (o != null) {
					res = o.toString();
				}
			} else {
				throw new EvaluationException("KeyPath '" + PREFIX_PIWIK + keyPath + "' will not return a single value");
			}
		} catch (Exception e) {
			throw new EvaluationException("Unknown keyPath '" + PREFIX_PIWIK + keyPath + "'", e);
		}

		return res;
	}

	/**
	 * Execute some post-processing after reconduction (cleaning, for example).
	 * Do nothing by default.
	 * 
	 * @param result
	 *            the result bean
	 * @param request
	 *            the HTTP request object
	 * @param serviceContext
	 *            the service context
	 * @throws EvaluationException
	 *             the evaluation exception
	 */
	protected void postProcess(RuleEvaluationResponse result, WsParameters request, RuleEvaluationContext serviceContext) throws EvaluationException {
		assert result != null;
		assert request != null;
		assert serviceContext != null;
	}

	/**
	 * Execute some cleaning or cancellation.
	 * This method is called automatically if and exception occurs.
	 * 
	 * Do nothing by default.
	 * 
	 * @param result
	 *            the result bean
	 * @param request
	 *            the HTTP request object
	 * @param serviceContext
	 *            the service context
	 */
	protected void customCancellation(RuleEvaluationResponse result, WsParameters request, RuleEvaluationContext serviceContext) {
		assert result != null;
		assert request != null;
		assert serviceContext != null;
	}

	// test purpose
	void setLog(Logger log) {
		if (this.log == null) {
			this.log = log;
		}
	}
}
