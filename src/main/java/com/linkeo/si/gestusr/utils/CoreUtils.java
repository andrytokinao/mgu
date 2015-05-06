package com.linkeo.si.gestusr.utils;

import javax.servlet.ServletContext;

import org.apache.tapestry5.TapestryFilter;
import org.apache.tapestry5.ioc.Registry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.context.WebApplicationContext;

import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.commons.executionenvironment.ExecEnv;

/**
 * The Class CoreUtils.
 */
public final class CoreUtils {

	/** The log. */
	private static Logger log = LoggerFactory.getLogger(CoreUtils.class);

	/** Flag indicating if we are in a PROD env or not. */
	protected static final String execEnv = Config.getEnv(ExecEnv.getEnvironmentVariableName());

	/** The Constant execEnvProd. */
	protected static final Boolean execEnvProd = ExecEnv.PROD.getType().equals(execEnv);

	/**
	 * Checks if is env prod.
	 *
	 * @return true, if is env prod
	 */
	public static boolean isEnvProd() {
		return execEnvProd;
	}

	/**
	 * Gets the exec env.
	 *
	 * @return the exec env
	 */
	public static String getExecEnv() {
		return execEnv;
	}

	/**
	 * Gets given value as a boolean.
	 *
	 * @param val the integer
	 * @return the boolean equivalent
	 */
	public static boolean getAsBoolean(Integer val) {
		return (val != null && val.compareTo(1) == 0);
	}

	/**
	 * Gets the tapestry registry.
	 *
	 * @param webCtx
	 *            the web ctx
	 * @return the tapestry registry
	 * @throws RuntimeException
	 *             the runtime exception
	 */
	public static Registry getTapestryRegistry(WebApplicationContext webCtx) throws RuntimeException {
		Registry reg = null;
		try {
    		ServletContext srvCtx = null;
            srvCtx = webCtx.getServletContext();
            reg = (Registry) srvCtx.getAttribute(TapestryFilter.REGISTRY_CONTEXT_NAME);
            if (reg == null) {
            	log.warn("Tapestry registry was not found.");
            }
		} catch (Exception exc) {
			throw new RuntimeException(exc);
		}
		return reg;
	}

	/**
	 * Gets the tapestry service.
	 *
	 * @param <T>
	 *            the generic type
	 * @param context
	 *            the context
	 * @param serviceInterface
	 *            the service interface
	 * @return the tapestry service
	 */
	public static <T> T getTapestryService(WebApplicationContext context, Class<T> serviceInterface) {
		T res = null;
		try {
			res = getTapestryRegistry(context).getService(serviceInterface);
		} catch (Exception ignored) {
		}
		return res;
	}

	/**
	 * Gets the tapestry service.
	 *
	 * @param <T>
	 *            the generic type
	 * @param context
	 *            the context
	 * @param serviceInterface
	 *            the service interface
	 * @param serviceId
	 *            the service id
	 * @return the tapestry service
	 */
	public static <T> T getTapestryService(WebApplicationContext context, Class<T> serviceInterface, String serviceId) {
		T res = null;
		try {
			res = getTapestryRegistry(context).getService(serviceId, serviceInterface);
		} catch (Exception ignored) {
		}
		return res;
	}

	/**
	 * Private constructor: this class is a helper class and cannot be instanciated.
	 */
	private CoreUtils() {
	}
}
