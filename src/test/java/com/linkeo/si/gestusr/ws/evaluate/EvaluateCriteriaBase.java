package com.linkeo.si.gestusr.ws.evaluate;

import com.linkeo.si.gestusr.entities.Criteria;
import com.linkeo.si.gestusr.entities.Field;
import com.linkeo.si.gestusr.entities.Operator;
import com.linkeo.si.gestusr.entities.Rule;
import com.linkeo.si.gestusr.ws.RuleEvaluationResponse;
import net.sf.json.JSONException;
import net.sf.json.JSONObject;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class EvaluateCriteriaBase {

	protected Logger log = LoggerFactory.getLogger(getClass());

	protected JSONObject jsonTest = allocateJson();

    protected void evaluateCriteria(Criteria cr, RuleEvaluationContext ctx, JSONObject json, Boolean expectedException) {
        evaluateCriteria(cr, ctx, json, expectedException, null);
    }
    protected void evaluateCriteria(Criteria cr, RuleEvaluationContext ctx, JSONObject json, Boolean expectedException, Boolean expectedResult) {
		RuleEvaluationServiceImpl ruleEvaluationService = new RuleEvaluationServiceImpl();
		ruleEvaluationService.setLog(log);
		Boolean eval = null;
	    RuleEvaluationResponse result = new RuleEvaluationResponse();
		try {
			eval = ruleEvaluationService.evaluateCriteria(result, "[test]", ctx, cr, json);
		} catch (EvaluationException e) {
            log.error(String.format("%s [evaluateCriteria #%d] ", "[test]", cr.getId()) + "Evaluating " + cr + "...", e);
			assertTrue("Exception unexpected", expectedException);
		} catch (Exception e) {
			log.error(String.format("%s [evaluateCriteria #%d] ", "[test]", cr.getId()) + "Evaluating " + cr + "...", e);
            assertTrue("Exception unexpected", expectedException);
		}

        if (eval != null) {
            if (expectedException) {
                fail("An exception was expected");
            }
            if (expectedResult != null) {
                assertEquals("Unexpected evaluation result", expectedResult, eval);
            }
        }
	}

	protected Criteria buildCriteria(RuleEvaluationContext ctx, Field field, Operator op, String value) {
		Criteria cr = new Criteria();
		cr.setId(1L);
		cr.setRule(ctx.getRule());
		cr.setField(field);
		cr.setOp(op);
		cr.setValue(value);
		return cr;
	}

	protected RuleEvaluationContext allocateRuleEvaluationContext(String codeCanal) {
		RuleEvaluationContext ctx = new RuleEvaluationContext();
		ctx.setLogPrefix("");
		ctx.setRule(new Rule());
		ctx.setVisitorId("0e5b44ddf5d5b2fb");
		ctx.setSiteId(1);
		ctx.setCodeCanal(StringUtils.defaultIfEmpty(codeCanal, "LECODECANAL001"));
		ctx.getRule().setCodeCanal(ctx.getCodeCanal());
		ctx.getRule().setId(1L);
		return ctx;
	}

	protected JSONObject allocateJson() {
		JSONObject json = null;
		try {
			InputStream input = this.getClass().getClassLoader().getResourceAsStream("json-piwik-test.json");
			String jsonTxt = IOUtils.toString(input, "UTF-8");
			json = JSONObject.fromObject(jsonTxt);
		} catch (IOException e) {
			fail("Exception while allocate Json " + e.getMessage());
		}

		return json;
	}

	protected JSONObject allocateEmptyJson() {
		return JSONObject.fromObject("{}");

	}

	protected JSONObject allocateWrongJson() {
		JSONObject json = null;
		try {
			json = JSONObject.fromObject("{,kd}");
		} catch (JSONException e) {
			log.error("[test] Wrong JSON : " + e.getMessage());
		}
		return json;

	}
}
