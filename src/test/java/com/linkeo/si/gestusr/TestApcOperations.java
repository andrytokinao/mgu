package com.linkeo.si.gestusr;

import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.AbstractJUnit4SpringContextTests;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.transaction.TransactionConfiguration;


@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration
@TransactionConfiguration(defaultRollback = false)
public class TestApcOperations extends AbstractJUnit4SpringContextTests {



    @Test
    public void processTest(){
        try{

            Assert.assertTrue(true);
        } catch (Exception e){
            Assert.assertTrue(false);
        }
    }

}
