/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

/**
 * The Class EvaluationException.
 *
 * @author francois
 */
public class EvaluationException extends Exception {

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 2312664717746453633L;

	/**
	 * Instantiates a new evaluation exception.
	 */
	public EvaluationException() {
	}

	/**
	 * Instantiates a new evaluation exception.
	 *
	 * @param message
	 *            the message
	 */
	public EvaluationException(String message) {
		super(message);
	}

	/**
	 * Instantiates a new evaluation exception.
	 *
	 * @param cause
	 *            the cause
	 */
	public EvaluationException(Throwable cause) {
		super(cause);
	}

	/**
	 * Instantiates a new evaluation exception.
	 *
	 * @param message
	 *            the message
	 * @param cause
	 *            the cause
	 */
	public EvaluationException(String message, Throwable cause) {
		super(message, cause);
	}
}
