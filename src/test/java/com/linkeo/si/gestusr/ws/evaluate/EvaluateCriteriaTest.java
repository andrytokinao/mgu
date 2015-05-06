/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

import java.util.ArrayList;
import java.util.List;

import junitparams.JUnitParamsRunner;
import junitparams.Parameters;

import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.linkeo.si.gestusr.entities.Criteria;
import com.linkeo.si.gestusr.entities.Field;
import com.linkeo.si.gestusr.entities.Operator;

/**
 * Tests for
 * {@link RuleEvaluationServiceImpl#evaluateCriteria(java.lang.String, RuleEvaluationContext, Criteria, net.sf.json.JSONObject)}
 * .
 *
 * @author francois
 *
 */
@RunWith(JUnitParamsRunner.class)
public class EvaluateCriteriaTest extends EvaluateCriteriaBase {

	@Test
	@Parameters(method = "parametersForTestEvaluateCriteria")
	public void testEvaluateCriteria(Field field, Operator op, String value) {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
		Criteria cr = buildCriteria(ctx, field, op, value);
		evaluateCriteria(cr, ctx, jsonTest, false);
	}

	@SuppressWarnings("unused")
	private Object[] parametersForTestEvaluateCriteria() {
		List<Object[]> list = new ArrayList<Object[]>();
		for (Field f : TestConstants.allFields) {
			for (Operator o : TestConstants.allOperators) {
				if (StringUtils.contains(o.getPossibleValueType(), f.getValueType().name()) && f.getMappingKey() != null && o.getHandlerClass() != null) {
					String v = TestConstants.valuesTest.get(f.getName() + " - " + o.getName());
					list.add(new Object[] { f, o, v});
				}
			}
		}
		return list.toArray();
	}

}
