package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.ws.RuleEvaluationResponse;
import com.linkeo.si.gestusr.ws.WsParameters;

public interface RuleEvaluationService {
	/**
	 * Evaluate rule using given parameters.
	 *
	 * @param result the result bean
	 * @param request the request parameters
	 *
	 * @throws EvaluationException if something wrong occurs
	 */
	void evaluate(RuleEvaluationResponse result, WsParameters request) throws EvaluationException;
}
