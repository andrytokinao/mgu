package com.linkeo.si.gestusr.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * Affiche un message dans une bannière colorée, avec une image.<br/>
 * Si le paramètre 'text' n'est pas spécifié, le corps de composant sera rendu à la place.
 */
@SupportsInformalParameters
public class MessageBanner implements ClientElement {
	/** The id used to generate a page-unique client-side identifier for the component.
	 * If a component renders multiple times, a suffix will be appended to the to id to ensure uniqueness.
	 */
	@Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	/** the border color (CSS-like value). */
	@Parameter(required = false, value = "#aaaaaa", defaultPrefix = BindingConstants.LITERAL)
	private String borderColor;

	/** the margin color (CSS-like value). */
	@Parameter(required = false, value = "orange", defaultPrefix = BindingConstants.LITERAL)
	private String marginColor;

	/** the background color (CSS-like value). */
	@Parameter(required = false, value = "#fbfbfb", defaultPrefix = BindingConstants.LITERAL)
	private String backgroundColor;

	/** message to display; the body will be rendered if missing. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String text;

	/** title to display. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String title;

	/** image to display. */
	@Parameter(required = false, defaultPrefix = BindingConstants.ASSET)
	private String image;

	/** additionnel classes to add to the main element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalClasses;

	/** additionnal style, or css overriden values, for the main element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalStyle;

	/** additionnal style, or css overriden values, for the text message element. */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL)
	private String additionnalTextStyle;

	/** The icon width in pixels. */
	@Parameter(required = false, value = "48", defaultPrefix = BindingConstants.LITERAL)
	private Integer iconWidthInPixels;

	/** The icon part size. */
	private Integer iconPartSize;

	/**
	 * Instantiates a new portlet.
	 */
	public MessageBanner() {
	}

	/** The assigned client id. */
	private String assignedClientId;

	/** The java script support. */
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	/**
	 * Tapestry setup render phase.
	 */
	void setupRender() {
		assignedClientId = javaScriptSupport.allocateClientId(clientId);

		iconPartSize = Math.min(iconWidthInPixels + 4, 20);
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

	/**
	 * Gets the image.
	 *
	 * @return the image
	 */
	public String getImage() {
		return image;
	}

	/**
	 * Gets the text.
	 *
	 * @return the text
	 */
	public String getText() {
		return text;
	}

	/**
	 * Gets the title.
	 *
	 * @return the title
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Gets the additionnal style.
	 *
	 * @return the additionnal style
	 */
	public String getAdditionnalStyle() {
		return additionnalStyle;
	}

	/**
	 * Gets the additionnal text style.
	 *
	 * @return the additionnal text style
	 */
	public String getAdditionnalTextStyle() {
		return additionnalTextStyle;
	}

	/**
	 * Gets the border color.
	 *
	 * @return the border color
	 */
	public String getBorderColor() {
		return borderColor;
	}

	/**
	 * Gets the additionnal classes.
	 *
	 * @return the additionnal classes
	 */
	public String getAdditionnalClasses() {
		return additionnalClasses;
	}

	/**
	 * Gets the margin color.
	 *
	 * @return the margin color
	 */
	public String getMarginColor() {
		return marginColor;
	}

	/**
	 * Gets the background color.
	 *
	 * @return the background color
	 */
	public String getBackgroundColor() {
		return backgroundColor;
	}

	/**
	 * Sets the icon width in pixels.
	 *
	 * @param iconWidthInPixels the new icon width in pixels
	 */
	public void setIconWidthInPixels(Integer iconWidthInPixels) {
		this.iconWidthInPixels = iconWidthInPixels;
	}

	/**
	 * Gets the icon width in pixels.
	 *
	 * @return the icon width in pixels
	 */
	public Integer getIconWidthInPixels() {
		return iconWidthInPixels;
	}

	/**
	 * Sets the icon part size.
	 *
	 * @param iconPartSize the new icon part size
	 */
	public void setIconPartSize(Integer iconPartSize) {
		this.iconPartSize = iconPartSize;
	}

	/**
	 * Gets the icon part size.
	 *
	 * @return the icon part size
	 */
	public Integer getIconPartSize() {
		return iconPartSize;
	}
}
