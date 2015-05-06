package com.linkeo.si.gestusr.components;

import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.RenderSupport;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;

@SupportsInformalParameters
@Import(stylesheet = {"context:css/MessagePanel.css"})
public class MessagePanel implements ClientElement {

	/** The id used to generate a page-unique client-side identifier for the component.
	 * If a component renders multiple times, a suffix will be appended to the to id to ensure uniqueness.
	 */
	@Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	/** the panel width (CSS-like value). */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String width;

	/** whether to center the panel (boolean value). Note: a width must be specified for this parameter to work. */
	@Parameter(value="true", required = false, defaultPrefix = BindingConstants.LITERAL)
	private String centered;

	/** image to display. */
	@Parameter(required = false, defaultPrefix = BindingConstants.ASSET)
	private String srcImg;

	/** message to display. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String messageText;

	/** additionnel classes to add to the main element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalClasses;

	/** additionnal style, or css overriden values, for the main element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalStyle;

	/** additionnal style, or css overriden values, for the text message element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalTextStyle;

	private Boolean bCentered;

	/**
	 * Instantiates a new portlet.
	 */
	public MessagePanel() {
	}

	/** The resources. */
	@Inject
	private ComponentResources resources;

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
		bCentered = Boolean.valueOf(centered);
	}

	/**
	 * Tapestry render phase method. Start a tag here, end it in afterRender
	 *
	 * @param writer the writer
	 */
	void beginRender(MarkupWriter writer) {
		writer.element("div", "id", getClientId(),
				"class", "t-messagePanel" + (additionnalClasses != null ? " " + additionnalClasses : ""));

		String style = "";
		if (width != null) {
			style += " width:" + width + ";";
		}
		if (bCentered) {
			style += " margin-left:auto; margin-right:auto;";
		}
		if (StringUtils.isNotEmpty(getAdditionnalStyle())) {
			style += getAdditionnalStyle();
		}

		if (StringUtils.isNotEmpty(style)) {
			writer.attributes("style", style);
		}

		resources.renderInformalParameters(writer);

		if (StringUtils.isNotEmpty(getSrcImg())) {
			writer.element("div",
				"class", "t-messagePanel-image");
			writer.element("img",
				"src", getSrcImg());
			writer.end(); // Tag 'img'
			writer.end(); // Tag 'div.image'
		}

		writer.element("div",
				"class", "t-messagePanel-message");
		if (StringUtils.isNotEmpty(getAdditionnalStyle())) {
			writer.attributes("style", getAdditionnalTextStyle());
		}

		writer.element("span");

		if (StringUtils.isNotEmpty(getMessageText()))
			writer.write(getMessageText());
	}

	/**
	 * Tapestry render phase method. End a tag here.
	 *
	 * @param writer the writer
	 */
	void afterRender(MarkupWriter writer) {
		writer.end(); // Tag 'span'
		writer.end(); // Tag 'div.message'
		writer.end(); // main div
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

	public String getSrcImg() {
		return srcImg;
	}

	public String getMessageText() {
		return messageText;
	}

	public String getAdditionnalStyle() {
		return additionnalStyle;
	}

	public String getAdditionnalTextStyle() {
		return additionnalTextStyle;
	}
}
