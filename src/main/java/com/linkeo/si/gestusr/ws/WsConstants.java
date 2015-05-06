package com.linkeo.si.gestusr.ws;


import java.util.regex.Pattern;

/** WebServices constants. */
public interface WsConstants {
	// === Services actions values ===

	final String SERVICES_ACTION_EVALUATE = "evaluate";


	// === Other constants ===

	/** Time pattern for rule evaluation and rule definition. */
	final Pattern timePattern = Pattern.compile("([0-9]+)[hH:]([0-5]?[0-9])");

	final Pattern timeMinutesPattern = Pattern.compile("([0-9]+)[mM:]([0-5]?[0-9])");
}
