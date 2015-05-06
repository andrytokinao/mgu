<%@ page language="java" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ page import="org.springframework.web.util.HtmlUtils" %>
<%@ page import="java.util.Date" %>
<%@ page import="com.linkeo.si.utils.date.DateUtils" %>
<%@ taglib prefix="authz" uri="http://www.springframework.org/security/tags" %>
<%
// no-cache headers
response.setHeader("Cache-Control", "private, s-maxage=0, max-age=0, must-revalidate");
response.setHeader("Expires", "Thu, 01 Jan 1970 00:00:00 GMT");
response.setHeader("Pragma", "no-cache");

String errorMessage = (String) request.getAttribute("javax.servlet.error.message");
//Integer errorCode = (Integer) request.getAttribute("javax.servlet.error.status_code");
String errorRequestUri = (String) request.getAttribute("javax.servlet.error.request_uri");
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
<head>
	<title>Accès refusé - Liste des règles ButtonRules</title>
	
	<meta http-equiv="content-type" content="text/html; charset=utf-8"/>
	<meta name="robots" content="noindex, nofollow" />
	
    <link type="text/css" rel="stylesheet" href="<%=request.getContextPath() %>/css/main.css" />
</head>

<body>
	<div id="page">
		<div id="content" style="height:auto;">

			<div style="border:2px solid red; margin: 5em auto;padding:1em; text-align:center; width:70%; font-size:1.1em;">
				<img src="<%=request.getContextPath() %>/images/interface/forbidden_64.png" alt="[Access denied]" /><br />
		
				<p>L'acc&egrave;s &agrave; la ressource demand&eacute;e <%=errorRequestUri != null ? "<code>(" + errorRequestUri + ")</code>" : "" %> a &eacute;t&eacute; refus&eacute;
					<%=errorMessage != null ? " pour la raison suivante&nbsp;:" : "&nbsp;!" %></p>
				<%=errorMessage != null ? "<p style='font-weight:bold; color:red;'>" + HtmlUtils.htmlEscape(errorMessage) + "</p>" : "" %>

				<p style="margin-top:2em; text-align:center;">
					Vous pouvez essayer de vous <a href="<%=request.getContextPath() %>/logout">déconnecter</a> puis vous reconnecter à nouveau.<br/>
				</p>
			</div>
			
		</div>
		<br style="clear: both;"/>
	</div>
</body>
</html>
