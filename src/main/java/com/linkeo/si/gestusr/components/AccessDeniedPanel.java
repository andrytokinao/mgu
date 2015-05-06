package com.linkeo.si.gestusr.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.RenderSupport;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.SupportsInformalParameters;

/**
 * Display a message to inform user that the access to the current page is denied.
 */
@SupportsInformalParameters
public class AccessDeniedPanel {

	/** The id used to generate a page-unique client-side identifier for the component.
	 * If a component renders multiple times, a suffix will be appended to the to id to ensure uniqueness.
	 */
	@Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	/** The text to display. */
	@Parameter(value = "message:accessDeniedMessage", defaultPrefix = BindingConstants.LITERAL)
	private String message;

	/** The image to display. */
	@Parameter(value = "context:images/interface/forbidden_64.png", required = false, defaultPrefix = BindingConstants.ASSET)
	private String srcImg;

	/**
	 * Instantiates a new portlet.
	 */
	public AccessDeniedPanel() {
	}

	/** The render support. */
	@Environmental
	private RenderSupport renderSupport;

	/** The assigned client id. */
	private String assignedClientId;

	/**
	 * Tapestry setup render phase.
	 */
	void setupRender() {
		assignedClientId = renderSupport.allocateClientId(clientId);
	}

	/**
	 * Returns a unique id for the element. This value will be unique for any given
	 * rendering of a page. This value is intended for use as the id attribute of the
	 * client-side element, and will be used with any DHTML/Ajax related JavaScript.
	 *
	 * @return the client id
	 */
	public String getClientId() {
		return assignedClientId;
	}

	public String getMessage() {
		return message;
	}

	public String getSrcImg() {
		return srcImg;
	}
}
