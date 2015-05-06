/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.entities.ValueType;
import junitparams.JUnitParamsRunner;

import org.junit.Test;
import org.junit.runner.RunWith;

import com.linkeo.si.gestusr.entities.Criteria;
import com.linkeo.si.gestusr.entities.Field;
import com.linkeo.si.gestusr.entities.Operator;

/**
 * Tests for {@link RuleEvaluationServiceImpl#evaluateCriteria(java.lang.String, RuleEvaluationContext, Criteria, net.sf.json.JSONObject)}.
 *
 * @author francois
 *
 */
@RunWith(JUnitParamsRunner.class)
public class EvaluateCriteriaInvalidCriteriaTest extends EvaluateCriteriaBase {
	@Test
	public void testEvaluateCriteriaWithJsonNull() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, null, true);
	}

	@Test
	public void testEvaluateCriteriaWithJsonEmpty() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, allocateEmptyJson(), true);
	}

	@Test
	public void testEvaluateCriteriaWithWrongJson() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, allocateWrongJson(), true);
	}

	@Test
	public void testEvaluateCriteriaWithNoMappingKey() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbCallBacks, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}

	@Test
	public void testEvaluateCriteriaWithWrongMappingKey() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Field wrongFieldNbVisite = new Field() {{setId(1L); setName("Nombre de visites"); setMappingKey("piwik.totalVistts"); setValueType(ValueType.numeric);}};
		Criteria cr = buildCriteria(ctx, wrongFieldNbVisite, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}

	@Test
	public void testEvaluateCriteriaWithWrongValue() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, TestConstants.opSup, "A");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithWrongOperator() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldPays, TestConstants.opSup, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}

	@Test
	public void testEvaluateCriteriaWithFieldNull() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, null, TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}

	@Test
	public void testEvaluateCriteriaWithOperatorNull() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, null, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithValueNull() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, TestConstants.opEgal, null);
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithOperatorEmpty() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, new Operator(), "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithWrongHandlerClass() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Operator op =new Operator();
		op.setHandlerClass("wrong");
		Criteria cr = buildCriteria(ctx, TestConstants.fieldNbVisite, op, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithFieldEmpty() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, new Field(), TestConstants.opEgal, "8");
		evaluateCriteria(cr, ctx, jsonTest, true);
	}
	
	@Test
	public void testEvaluateCriteriaWithCriteriaEmtpy() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		evaluateCriteria(new Criteria(), ctx, jsonTest, true);
	}
	
}
