/**
 * Copyright (c) 2014, Linkeo. All rights reserved.
 */

package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.entities.Criteria;
import com.linkeo.si.gestusr.entities.Field;
import com.linkeo.si.gestusr.entities.ValueType;
import org.junit.Test;

public class EvaluateReferrerCriteriaTest extends EvaluateCriteriaBase {
	@Test
	public void testEvaluateCriteriaWithReferrerGoogle() {
		RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
        Field field = new Field() {
            {
                setId(10L);
                setName("Est arrivé depuis le site");
                setMappingKey("piwik.lastVisits[2].referrerUrl");
                setValueType(ValueType.text);
            }
        };
		Criteria cr = buildCriteria(ctx, field, TestConstants.opContient, "google.com");
		evaluateCriteria(cr, ctx, jsonTest, false, true);
	}

    @Test
    public void testEvaluateCriteriaWithNoReferrer() {
        RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
        Field field = new Field() {
            {
                setId(10L);
                setName("Est arrivé depuis le site");
                setMappingKey("piwik.lastVisits[0].referrerUrl");
                setValueType(ValueType.text);
            }
        };
        Criteria cr = buildCriteria(ctx, field, TestConstants.opEgal, "");
        evaluateCriteria(cr, ctx, jsonTest, false, true);
    }

    @Test
    public void testEvaluateCriteriaWithReferrerUrl() {
        RuleEvaluationContext ctx = allocateRuleEvaluationContext(null);
        Field field = new Field() {
            {
                setId(10L);
                setName("Est arrivé depuis le site");
                setMappingKey("piwik.lastVisits[1].referrerUrl");
                setValueType(ValueType.text);
            }
        };
        Criteria cr = buildCriteria(ctx, field, TestConstants.opContient, "linkeo.com");
        evaluateCriteria(cr, ctx, jsonTest, false, true);
    }
	
}
