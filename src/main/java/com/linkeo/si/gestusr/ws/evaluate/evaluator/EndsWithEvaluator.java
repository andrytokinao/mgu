/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate.evaluator;

import org.apache.commons.lang.StringUtils;

import com.linkeo.si.gestusr.ws.evaluate.EvaluationException;


/**
 * @author sbennisfeddoul
 *
 */
public class EndsWithEvaluator<T> implements Evaluator<T> {
	@Override
	public boolean evaluate(T actualValue, T expectedValue) throws EvaluationException {
		if (actualValue == null && expectedValue == null) {
			return true;
		}

		boolean res = false;
		if (actualValue != null) {
			if (actualValue instanceof String) {
				res = StringUtils.endsWithIgnoreCase((String) actualValue, (String) expectedValue);
			} else {
				throw new EvaluationException(this.getClass().getSimpleName() + ": Unable to compare objects with type " + actualValue.getClass().getSimpleName());
			}
		}
		return res;
	}
}
