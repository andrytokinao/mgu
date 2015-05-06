package com.linkeo.si.gestusr.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class WsParameters {
	private Map<String,List<String>> parametersMap = new HashMap<String,List<String>>();
	private final static Logger log = LoggerFactory.getLogger(WsParameters.class);

	public WsParameters() {
	}

	public WsParameters(HttpServletRequest request) {
		if (request != null && request.getParameterMap() != null) {
			Set<Entry<String,String[]>> entrySet = request.getParameterMap().entrySet();
			for (Entry<String,String[]> entry : entrySet) {
				String[] val = entry.getValue();
				if (val != null && val.length > 0) {
					List<String> list = new ArrayList<String>();
					Collections.addAll(list, val);
					setParameter(entry.getKey(), list);
				}
			}
		}
	}

	public WsParameters(String paramName, String paramValue) {
		this();
		setParameter(paramName, paramValue);
	}

	/**
	 * inspired from http://vanillajava.blogspot.com/2011/06/java-secret-more-uses-for-varargs.html.
	 * @param paramName the 1st Name
	 * @param paramValue the 1st Value
	 * @param alternatingParameterNamesValues First comes the Name of the parameter, immediately followed by its Value
	 */
	public WsParameters(String paramName, String paramValue, String... alternatingParameterNamesValues) {
		this(paramName, paramValue);
		for (int i = 0;i < alternatingParameterNamesValues.length ; i += 2) {
			setParameter(alternatingParameterNamesValues[i].toString(),alternatingParameterNamesValues[i + 1]);
		}
	}

	public void clear() {
		parametersMap.clear();
	}

	public String getParameter(String key) {
		String res = null;
		if (parametersMap.containsKey(key)) {
			List<String> list = parametersMap.get(key);
			if (!list.isEmpty()) {
				res = list.iterator().next();
				if (list.size() > 1) {
					log.debug("parametersMap contains " + list.size() + " values for key '" + key + "', but only the 1st one was returned.");
				}
			}
		}
		return res;
	}

	public List<String> getParameters(String key) {
		List<String> res = null;
		if (parametersMap.containsKey(key)) {
			res = parametersMap.get(key);
		}
		return res;
	}

	public List<String> setParameter(String key, String value) {
		List<String> list = new ArrayList<String>(1);
		list.add(value);
		return setParameter(key, list);
	}

	public List<String> setParameter(String key, List<String> values) {
		return parametersMap.put(key, values);
	}
}
