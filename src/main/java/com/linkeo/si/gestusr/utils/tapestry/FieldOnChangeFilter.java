package com.linkeo.si.gestusr.utils.tapestry;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.PartialMarkupRenderer;
import org.apache.tapestry5.services.PartialMarkupRendererFilter;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * Created by francois on 2015-04-09.
 */
public class FieldOnChangeFilter implements PartialMarkupRendererFilter {
	private final JavaScriptSupport javaScriptSupport;
	private String jsFunctionToCall;
	private String jsFunctionParam;

	public FieldOnChangeFilter(final JavaScriptSupport javaScriptSupport, final String jsFunctionToCall, final String jsFunctionParam) {
		this.javaScriptSupport = javaScriptSupport;
		this.jsFunctionToCall = jsFunctionToCall;
		this.jsFunctionParam = jsFunctionParam;
	}

	@Override
	public void renderMarkup(final MarkupWriter writer, final JSONObject reply, final PartialMarkupRenderer renderer) {
		renderer.renderMarkup(writer, reply);
		this.javaScriptSupport.addInitializerCall(jsFunctionToCall, jsFunctionParam);
	}
}
