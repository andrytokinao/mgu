/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate.evaluator;

import com.linkeo.si.gestusr.ws.evaluate.EvaluationException;
import org.apache.commons.lang.StringUtils;


/**
 * @author sbennisfeddoul
 *
 */
public class BeginsWithEvaluator<T> implements Evaluator<T> {
	@Override
	public boolean evaluate(T actualValue, T expectedValue) throws EvaluationException {
		if (actualValue == null && expectedValue == null) {
			return true;
		}

		boolean res = false;
		if (actualValue != null) {
			if (actualValue instanceof String) {
				res = StringUtils.startsWithIgnoreCase((String) actualValue, (String) expectedValue);
			} else {
				throw new EvaluationException(this.getClass().getSimpleName() + ": Unable to compare objects with type " + actualValue.getClass().getSimpleName());
			}
		}
		return res;
	}
}
