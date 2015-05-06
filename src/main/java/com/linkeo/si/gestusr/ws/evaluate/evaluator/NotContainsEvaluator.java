/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate.evaluator;

import com.linkeo.si.gestusr.ws.evaluate.EvaluationException;

/**
 * @author francois
 *
 */
public class NotContainsEvaluator<T> implements Evaluator<T> {
	@Override
	public boolean evaluate(T actualValue, T expectedValue) throws EvaluationException {
		ContainsEvaluator<T> containsEvaluator = new ContainsEvaluator<T>();
		return !containsEvaluator.evaluate(actualValue, expectedValue);
	}
}
