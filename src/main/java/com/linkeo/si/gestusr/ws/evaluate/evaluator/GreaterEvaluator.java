/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate.evaluator;

import com.linkeo.si.gestusr.ws.evaluate.EvaluationException;

/**
 * @author francois
 *
 */
public class GreaterEvaluator<T> implements Evaluator<T> {
	@Override
	public boolean evaluate(T actualValue, T expectedValue) throws EvaluationException {
		if (actualValue == null && expectedValue == null) {
			return true;
		}

		boolean res = false;
		if (actualValue != null) {
			if (actualValue instanceof Comparable) {
				res = (((Comparable) actualValue).compareTo(expectedValue) > 0);
			} else {
				throw new EvaluationException(this.getClass().getSimpleName() + ": Unable to compare objects with type " + actualValue.getClass().getSimpleName());
			}
		}
		return res;
	}
}
