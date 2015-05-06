package com.linkeo.si.gestusr.ws;


import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.ws.evaluate.RuleEvaluationService;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.AbstractController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;


/**
 * The servlet managing web services.
 */
public class ServicesServlet extends AbstractController {
	/** The logger */
	private Logger log = LoggerFactory.getLogger(this.getClass());

	/* (non-Javadoc)
	 * @see org.springframework.web.servlet.mvc.AbstractController#handleRequestInternal(javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse)
	 */
	@Override
	protected ModelAndView handleRequestInternal(HttpServletRequest request, HttpServletResponse response) throws Exception {
		/* A timer, to log execution time. */
		final StopWatch watch = new StopWatch();
		watch.reset();
		watch.start();

		final HttpSession currentSession = request.getSession(true); // create one if required, as we need the WebApplicationContext to continue.
		final WebApplicationContext contexte = WebApplicationContextUtils.getRequiredWebApplicationContext(currentSession.getServletContext());

		// A session is considered to be "new" if it has been created by the server, but the client has not yet acknowledged joining the session
		final boolean shouldDestroySession = currentSession.isNew();

		try {
    		// === Handle request ===

			final RuleEvaluationResponse result = new RuleEvaluationResponse();

			final String action = request.getParameter("action");
    		log.info("Processing request... Action: " + (StringUtils.isNotBlank(action) ? "'" + action + "'" : "unspecified"));

    		if (StringUtils.equalsIgnoreCase(action, WsConstants.SERVICES_ACTION_EVALUATE)) {
    			result.setAction(action);
    			handleRuleEvaluationRequest(result, contexte, request);
    		}

    		// === Handle result ===

    		// action was not recognized
    		if (StringUtils.isEmpty(result.getAction())) {
    			result.setErrorCode(WsUtils.RESULT_ERROR_CODE_UNKNOWN_ACTION);
    			result.setErrorMessage("Action '" + action + "' inconnue");
    		}

    		watch.stop();

    		// an error occured
    		if (result.getErrorMessage() != null) {
    			log.info("Request unsuccessfully proceeded in " + watch.getTime() + " ms: " + result.getErrorMessage());
    			//int errCode = WsUtils.getCustomErrorToHttpError(result.getErrorCode());
    			//WsUtils.sendErrorCode(response, result.getErrorMessage(), errCode);
			    result.setEvaluationResult(null);
			    result.setDelegateToScript(null);
			    result.setDelegateToScriptParameters(null);
			    WsUtils.sendJsonResponse(response, result);
    		}
    		// request successfully proceeded
    		else {
    			log.info("Request successfully proceeded in " + watch.getTime() + " ms" + (StringUtils.equalsIgnoreCase(action, WsConstants.SERVICES_ACTION_EVALUATE) ? ". Evaluation result: " + result.getEvaluationResult() : ""));
    			WsUtils.sendJsonResponse(response, result);
    		}
		} finally {
    		if (shouldDestroySession) {
    			if (log.isTraceEnabled()) {
    				log.trace("Invalidating session " + currentSession.getId());
    			}
    			// Causes this representation of the session to be invalidated and removed from its context.
    			currentSession.invalidate();
    		}
		}

		return null;
	}

	/**
	 * Handle rule evaluation request.
	 *
	 * @param result
	 *            the result
	 * @param contexte
	 *            the contexte
	 * @param request
	 *            the request
	 */
	private void handleRuleEvaluationRequest(RuleEvaluationResponse result, WebApplicationContext contexte, HttpServletRequest request) {
		try {
			RuleEvaluationService service = CoreUtils.getTapestryService(contexte, RuleEvaluationService.class, "ruleEvaluationService");
			service.evaluate(result, new WsParameters(request));
		} catch (Exception exc) {
			if (result.getErrorCode() == null) {
    			result.setErrorCode(WsUtils.RESULT_ERROR_CODE_UNKNOWN);
    			String rootCause = StringUtils.defaultString(WsUtils.determineExceptionRootMessage(exc));
				result.setErrorMessage(StringUtils.isNotBlank(exc.getMessage()) ? exc.getMessage() + (StringUtils.isNotBlank(rootCause) ? ": " + rootCause : "") : "Erreur interne");
			}
		} finally {
			if (Boolean.FALSE.equals(result.getEvaluationResult()) && result.getDelegateToScript() != null) {
				result.setDelegateToScript(null);
				result.setDelegateToScriptParameters(null);
			}
		}
	}
}
