/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate.evaluator;

import com.linkeo.si.gestusr.ws.evaluate.EvaluationException;

/**
 * @author francois
 *
 */
public interface Evaluator<T> {
	boolean evaluate(T actualValue, T expectedValue) throws EvaluationException;
}
