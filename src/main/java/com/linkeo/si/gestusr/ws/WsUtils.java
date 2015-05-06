package com.linkeo.si.gestusr.ws;

import com.linkeo.si.commons.configuration.Config;
import net.sf.json.JSONSerializer;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.util.HashMap;
import java.util.Map;

/**
 * The Class WsUtils.
 */
public final class WsUtils {

	private static Logger log = LoggerFactory.getLogger(WsUtils.class);

	/* --- Error codes --- */

	public final static int RESULT_ERROR_CODE_UNKNOWN = 1;
	public final static int RESULT_ERROR_CODE_UNKNOWN_ACTION = 2;
	public final static int RESULT_ERROR_CODE_DATA_NOT_FOUND = 100;
	public final static int RESULT_ERROR_CODE_ACCESS_DENIED = 200;

	private final static Map<Integer,Integer> customErrorToHttpError = new HashMap<Integer,Integer>() {{
		put(RESULT_ERROR_CODE_UNKNOWN, HttpURLConnection.HTTP_INTERNAL_ERROR);
		put(RESULT_ERROR_CODE_UNKNOWN_ACTION, HttpURLConnection.HTTP_BAD_REQUEST);
		put(RESULT_ERROR_CODE_DATA_NOT_FOUND, HttpURLConnection.HTTP_NOT_FOUND);
		put(RESULT_ERROR_CODE_ACCESS_DENIED, HttpURLConnection.HTTP_FORBIDDEN);
	}};

	/**
	 * Gets the HTTP error from the custom error.
	 *
	 * @param errorCode
	 *            the error code
	 * @return the custom error to http error
	 */
	public static int getCustomErrorToHttpError(Integer errorCode) {
		Integer res = null;
		if (errorCode != null) {
			res = customErrorToHttpError.get(errorCode);
		}
		return (res == null ? HttpURLConnection.HTTP_INTERNAL_ERROR : res);
	}

	/**
	 * Gets the as integer.
	 *
	 * @param param the string to convert to integer
	 * @return the integer value of 'param' or null
	 */
	public static Integer getAsInteger(String param) {
		if (StringUtils.isBlank(param)) {
			return null;
		}
		Integer res = null;
		try {
			res = Integer.valueOf(StringUtils.trim(param));
		} catch (NumberFormatException exc) {
			// we don't care
		}
		return res;
	}

	/**
	 * Gets the as long.
	 *
	 * @param param the string to convert to long
	 * @return the long value of 'param' or null
	 */
	public static Long getAsLong(String param) {
		if (StringUtils.isBlank(param)) {
			return null;
		}
		Long res = null;
		try {
			res = Long.valueOf(StringUtils.trim(param));
		} catch (NumberFormatException exc) {
			// we don't care
		}
		return res;
	}
	
	/**
	 * Check String is an integer
	 * 
	 * @param s the string to check is an integer
	 * @return true if integer else false
	 */
	public static boolean isInteger(String s) {
	    try { 
	        Integer.parseInt(s); 
	    } catch(NumberFormatException e) { 
	        return false; 
	    }
	    // only got here if we didn't return false
	    return true;
	}

	/* cf (RFC 4627) */
	public static final String JSON_MIME_TYPE = "application/json";
	public static final String UTF8_ENCODING = "UTF-8";

	public static final String ACCESS_CTRL_ALLOW_ORIGIN = Config.getEnv("buttonrules.ws.access-control-allow-origin", null);

	/**
	 * Write response.
	 *
	 * @param response
	 *            the response
	 * @param resultValue
	 *            the result value
	 */
	public static void writeResponse(HttpServletResponse response, String resultValue) {
		writeResponse(response, resultValue, JSON_MIME_TYPE, null);
	}

	/**
	 * Write response.
	 *
	 * @param response
	 *            the response
	 * @param resultValue
	 *            the result value
	 * @param contentType
	 *            the content type
	 * @param filename
	 *            the filename
	 */
	public static void writeResponse(HttpServletResponse response, String resultValue, String contentType, String filename) {
		try {
			response.reset();
			if (resultValue != null) {
				response.setContentType(contentType);
				response.setCharacterEncoding(UTF8_ENCODING);
				if (StringUtils.isNotBlank(ACCESS_CTRL_ALLOW_ORIGIN)) {
					response.addHeader("Access-Control-Allow-Origin", ACCESS_CTRL_ALLOW_ORIGIN);
				}
				if (filename != null) {
					response.setHeader("Content-Disposition", "attachment; filename=" + filename);
				}

				byte[] responseText = resultValue.getBytes(UTF8_ENCODING);
				ServletOutputStream out = null;
				try {
					out = response.getOutputStream();
					if (out != null) {
						out.write(responseText);
						out.flush();
					}
				} finally {
					if (out != null) {
						out.close();
					}
				}
			}
		} catch (Exception ignored) {
		}
	}

	/**
	 * Send json response by calling {@link #writeResponse(HttpServletResponse, String)}.
	 *
	 * @param response
	 *            the HTTP response object
	 * @param theBean
	 *            the the bean
	 */
	public static void sendJsonResponse(HttpServletResponse response, RuleEvaluationResponse theBean) {
		if (theBean == null) {
			throw new IllegalArgumentException("Response bean cannot be null");
		}
		writeResponse(response, JSONSerializer.toJSON(theBean).toString());
	}

	/**
	 * Send json response.
	 *
	 * @param response
	 *            the response
	 * @param jsonString
	 *            the json string
	 */
	public static void sendJsonResponse(HttpServletResponse response, String jsonString) {
		writeResponse(response, jsonString);
	}

	/**
	 * Send an HTTP error code as response by calling {@link HttpServletResponse#sendError(int, String)} with specified errorCode param.
	 *
	 * @param response
	 *            the HTTP response object
	 * @param errorMessage
	 *            the error message
	 * @param errorCode
	 *            the error code (cf. HttpURLConnection)
	 * @see HttpURLConnection
	 */
	public static void sendErrorCode(HttpServletResponse response, String errorMessage, int errorCode) {
		try {
			response.reset();
			if (StringUtils.isNotBlank(ACCESS_CTRL_ALLOW_ORIGIN)) {
				response.addHeader("Access-Control-Allow-Origin", ACCESS_CTRL_ALLOW_ORIGIN);
			}
			if (errorMessage != null) {
				log.debug("Sending response with HTTP error code: " + errorCode + " and message: " + errorMessage);
				response.sendError(errorCode, errorMessage);
			} else {
				log.debug("Sending response with HTTP error code: " + errorCode);
				response.sendError(errorCode);
			}
		} catch (Exception ignored) {
		}
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @return the double
	 */
	public static Double defaultIfNull(Double val) {
		return defaultIfNull(val, 0.0d);
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @param defaultValue
	 *            the default value
	 * @return the double
	 */
	public static Double defaultIfNull(Double val, Double defaultValue) {
		return (val != null ? val : defaultValue);
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @return the big decimal
	 */
	public static BigDecimal defaultIfNull(BigDecimal val) {
		return defaultIfNull(val, BigDecimal.ZERO);
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @param defaultValue
	 *            the default value
	 * @return the big decimal
	 */
	public static BigDecimal defaultIfNull(BigDecimal val, BigDecimal defaultValue) {
		return (val != null ? val : defaultValue);
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @return the integer
	 */
	public static Integer defaultIfNull(Integer val) {
		return defaultIfNull(val, 0);
	}

	/**
	 * Default if null.
	 *
	 * @param val
	 *            the val
	 * @param defaultValue
	 *            the default value
	 * @return the integer
	 */
	public static Integer defaultIfNull(Integer val, Integer defaultValue) {
		return (val != null ? val : defaultValue);
	}

	public static String determineExceptionRootMessage(Exception exc) {
		String additionnalMessage = "";
		Throwable l = (exc != null ? exc.getCause() : null);
		if (l != null) {
			StackTraceElement ste = null;
			while (l.getCause() != null) {
				ste = getLastInterestingStackTraceElement(l.getCause(), l.getStackTrace());
				l = l.getCause();
			}
			additionnalMessage = (l.getMessage() != null ? l.getMessage() : l.getClass().getSimpleName());
			if (ste != null)
				additionnalMessage += " at " + ste.toString();
		}

		return additionnalMessage;
	}

	private static StackTraceElement getLastInterestingStackTraceElement(Throwable exc, StackTraceElement[] causedTrace) {
		// Compute number of frames in common between this and caused
		StackTraceElement[] trace = exc.getStackTrace();
		int m = trace.length - 1, n = causedTrace.length - 1;
		while (m >= 0 && n >= 0 && trace[m].equals(causedTrace[n])) {
			m--;
			n--;
		}

		StackTraceElement res = trace[m];

		// Recurse if we have a cause
		Throwable ourCause = exc.getCause();
		if (ourCause != null)
			res = getLastInterestingStackTraceElement(ourCause, trace);

		return res;
	}

	/**
	 * Private constructor: this class is a helper class and cannot be instanciated.
	 */
	private WsUtils() {
	}

}
