/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.entities.Field;
import com.linkeo.si.gestusr.entities.Operator;
import com.linkeo.si.gestusr.entities.ValueType;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.time.FastDateFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * @author francois
 * 
 */
public final class TestConstants {
	/* Fields definition */
	public static final Field fieldNbVisite = new Field() {
		{
			setId(1L);
			setName("Nombre de visites");
			setMappingKey("piwik.totalVisits");
			setValueType(ValueType.numeric);
		}
	};
	public static final Field fieldNbPagesVues = new Field() {
		{
			setId(2L);
			setName("Nombre de pages vues");
			setMappingKey("piwik.totalPageViews");
			setValueType(ValueType.numeric);
		}
	};
	public static final Field fieldDureeVisiteSite = new Field() {
		{
			setId(3L);
			setName("Durée de la visite sur le site");
			setMappingKey("piwik.lastVisits[0].visitDuration");
			setValueType(ValueType.time);
		}
	};
	public static final Field fieldDureeVisitePage = new Field() {
		{
			setId(4L);
			setName("Durée de la visite sur la page");
			setMappingKey(null);
			setValueType(ValueType.time);
		}
	};
	public static final Field fieldNbCallBacks = new Field() {
		{
			setId(5L);
			setName("Nombre de call back effectués");
			setMappingKey(null);
			setValueType(ValueType.numeric);
		}
	};
	public static final Field fieldPays = new Field() {
		{
			setId(6L);
			setName("Pays");
			setMappingKey("piwik.lastVisits[0].country");
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldDept = new Field() {
		{
			setId(7L);
			setName("Département");
			setMappingKey("piwik.lastVisits[0].region");
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldLangue = new Field() {
		{
			setId(8L);
			setName("Langue");
			setMappingKey(null);
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldVille = new Field() {
		{
			setId(9L);
			setName("Ville");
			setMappingKey("piwik.lastVisits[0].city");
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldReferer = new Field() {
		{
			setId(10L);
			setName("Est arrivé depuis le site");
			setMappingKey("piwik.lastVisits[0].referrerUrl");
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldLastVisitSince = new Field() {
		{
			setId(11L);
			setName("Durée depuis la dernière visite");
			setMappingKey("piwik.lastVisits[0].daysSinceLastVisit");
			setValueType(ValueType.time);
		}
	};
	public static final Field fieldDayNameOfWeek = new Field() {
		{
			setId(12L);
			setName("Jour de la semaine");
			setMappingKey("currentDate.dayNameOfWeek");
			setValueType(ValueType.text);
		}
	};
	public static final Field fieldHour = new Field() {
		{
			setId(14L);
			setName("Heure");
			setMappingKey("currentDate.hour");
			setValueType(ValueType.time);
		}
	};

	public static final List<Field> allFields = new ArrayList<Field>() {
		{
			add(fieldNbVisite);
			add(fieldNbPagesVues);
			add(fieldDureeVisiteSite);
			add(fieldDureeVisitePage);
			add(fieldNbCallBacks);
			add(fieldPays);
			add(fieldLangue);
			add(fieldVille);
			add(fieldReferer);
			add(fieldLastVisitSince);
			add(fieldDayNameOfWeek);
			add(fieldHour);
		}
	};

	/* Operators definition */
	public static final Operator opEgal = new Operator() {
		{
			setId(1L);
			setName("est égal à");
			setRequireValue(1);
			setHandlerClass("EqualsEvaluator");
			setPossibleValueType("numeric,text,time");
		}
	};
	public static final Operator opPasEgal = new Operator() {
		{
			setId(2L);
			setName("n'est pas égal à");
			setRequireValue(1);
			setHandlerClass("NotEqualsEvaluator");
			setPossibleValueType("numeric,text,time");
		}
	};
	public static final Operator opSup = new Operator() {
		{
			setId(3L);
			setName("est supérieur à");
			setRequireValue(1);
			setHandlerClass("GreaterEvaluator");
			setPossibleValueType("numeric,time");
		}
	};
	public static final Operator opInf = new Operator() {
		{
			setId(4L);
			setName("est inférieur à");
			setRequireValue(1);
			setHandlerClass("LowerEvaluator");
			setPossibleValueType("numeric,time");
		}
	};
	public static final Operator opContient = new Operator() {
		{
			setId(5L);
			setName("contient");
			setRequireValue(1);
			setHandlerClass("ContainsEvaluator");
			setPossibleValueType("text");
		}
	};
	public static final Operator opPasContient = new Operator() {
		{
			setId(6L);
			setName("ne contient pas");
			setRequireValue(1);
			setHandlerClass("NotContainsEvaluator");
			setPossibleValueType("text");
		}
	};
	public static final Operator opCommencePar = new Operator() {
		{
			setId(7L);
			setName("commence par");
			setRequireValue(1);
			setHandlerClass("BeginsWithEvaluator");
			setPossibleValueType("text");
		}
	};
	public static final Operator opTerminePar = new Operator() {
		{
			setId(8L);
			setName("se termine par");
			setRequireValue(1);
			setHandlerClass("EndsWithEvaluator");
			setPossibleValueType("text");
		}
	};

	public static final List<Operator> allOperators = new ArrayList<Operator>() {
		{
			add(opEgal);
			add(opPasEgal);
			add(opSup);
			add(opInf);
			add(opContient);
			add(opPasContient);
			add(opCommencePar);
			add(opTerminePar);
		}
	};

	public static final Map<String, String> valuesTest = new HashMap<String, String>() {
		{
			put(fieldNbVisite.getName() + " - " + opEgal.getName(), "8");
			put(fieldNbVisite.getName() + " - " + opPasEgal.getName(), "1234");
			put(fieldNbVisite.getName() + " - " + opSup.getName(), "5");
			put(fieldNbVisite.getName() + " - " + opInf.getName(), "10");
			put(fieldNbPagesVues.getName() + " - " + opEgal.getName(), "193");
			put(fieldNbPagesVues.getName() + " - " + opPasEgal.getName(), "1234");
			put(fieldNbPagesVues.getName() + " - " + opSup.getName(), "56");
			put(fieldNbPagesVues.getName() + " - " + opInf.getName(), "625");
			put(fieldDureeVisiteSite.getName() + " - " + opEgal.getName(), "00h06");
			put(fieldDureeVisiteSite.getName() + " - " + opPasEgal.getName(), "1h25");
			put(fieldDureeVisiteSite.getName() + " - " + opInf.getName(), "04H00");
			put(fieldDureeVisiteSite.getName() + " - " + opSup.getName(), "0h1");
			put(fieldPays.getName() + " - " + opEgal.getName(), "France");
			put(fieldPays.getName() + " - " + opPasEgal.getName(), "blabla");
			put(fieldPays.getName() + " - " + opContient.getName(), "fr");
			put(fieldPays.getName() + " - " + opPasContient.getName(), "t");
			put(fieldPays.getName() + " - " + opCommencePar.getName(), "f");
			put(fieldPays.getName() + " - " + opTerminePar.getName(), "e");
			put(fieldVille.getName() + " - " + opEgal.getName(), "null");
			put(fieldVille.getName() + " - " + opPasEgal.getName(), "paris");
			put(fieldVille.getName() + " - " + opContient.getName(), "null");
			put(fieldVille.getName() + " - " + opPasContient.getName(), "paris");
			put(fieldVille.getName() + " - " + opCommencePar.getName(), "nu");
			put(fieldVille.getName() + " - " + opTerminePar.getName(), "ll");
			put(fieldReferer.getName() + " - " + opEgal.getName(), "");
			put(fieldReferer.getName() + " - " + opPasEgal.getName(), "toto");
			put(fieldReferer.getName() + " - " + opContient.getName(), "");
			put(fieldReferer.getName() + " - " + opPasContient.getName(), "blabla");
			put(fieldReferer.getName() + " - " + opCommencePar.getName(), "");
			put(fieldReferer.getName() + " - " + opTerminePar.getName(), "");
			put(fieldLastVisitSince.getName() + " - " + opEgal.getName(), "0h0");
			put(fieldLastVisitSince.getName() + " - " + opPasEgal.getName(), "8h27");
			put(fieldLastVisitSince.getName() + " - " + opSup.getName(), "0");
			put(fieldLastVisitSince.getName() + " - " + opInf.getName(), "0h30");
			put(fieldDayNameOfWeek.getName() + " - " + opEgal.getName(), FastDateFormat.getInstance("EEEE", Locale.FRANCE).format(new Date()));
			put(fieldDayNameOfWeek.getName() + " - " + opPasEgal.getName(), "blabla");
			put(fieldDayNameOfWeek.getName() + " - " + opContient.getName(), FastDateFormat.getInstance("EEEE", Locale.FRANCE).format(new Date()));
			put(fieldDayNameOfWeek.getName() + " - " + opPasContient.getName(), "blabla");
			put(fieldDayNameOfWeek.getName() + " - " + opCommencePar.getName(), FastDateFormat.getInstance("EEEE", Locale.FRANCE).format(new Date()));
			put(fieldDayNameOfWeek.getName() + " - " + opTerminePar.getName(), FastDateFormat.getInstance("EEEE", Locale.FRANCE).format(new Date()));
			put(fieldHour.getName() + " - " + opEgal.getName(), FastDateFormat.getInstance("HH'h'mm", Locale.FRANCE).format(new Date()));
			put(fieldHour.getName() + " - " + opPasEgal.getName(), Integer.toString(DateUtils.extractHour(new Date()) - 1)+"h25");
			put(fieldHour.getName() + " - " + opSup.getName(), Integer.toString(DateUtils.extractHour(new Date()) - 1)+"H00");
			put(fieldHour.getName() + " - " + opInf.getName(), Integer.toString(DateUtils.extractHour(new Date()) + 1)+"h00");
		}
	};

	public TestConstants() {
	}
}
