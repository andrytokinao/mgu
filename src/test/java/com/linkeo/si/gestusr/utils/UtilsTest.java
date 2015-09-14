package com.linkeo.si.gestusr.utils;

import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Created by François on 11/09/2015.
 */
public class UtilsTest {
	@Test
	public void testGeneratePassword() throws Exception {
		assertEquals("Unexpected password", "darvad@1807", Utils.generatePassword("Dark", "Vador", DateUtils.getDate("20150718")));
		assertEquals("Unexpected password", "darvaa@1807", Utils.generatePassword("Dark", "V'âàdôré", DateUtils.getDate("20150718")));
		assertEquals("Unexpected password", "johdoe@2802", Utils.generatePassword("", "", DateUtils.getDate("20150228")));
	}

	@Test
	public void testGenerateUid() throws Exception {
		SpecificCommercialDao commercialDao = new SpecificCommercialDao();
		assertEquals("Unexpected uid", "dvador", Utils.generateUid(commercialDao, "Dark", "Vador"));

		commercialDao.addToExistingUids("dvador");
		assertEquals("Unexpected uid", "davador", Utils.generateUid(commercialDao, "Dark", "Vador"));

		commercialDao.addToExistingUids("davador", "darvador");
		assertEquals("Unexpected uid", "darkvador", Utils.generateUid(commercialDao, "Dark", "Vador"));

		commercialDao.addToExistingUids("darkvador");
		assertEquals("Unexpected uid", "dvador2", Utils.generateUid(commercialDao, "Dark", "Vador"));

		commercialDao.clearExistingUids();
		assertEquals("Unexpected uid", "dsvador", Utils.generateUid(commercialDao, "Dark", "S. Vador"));
		assertEquals("Unexpected uid", "dvador", Utils.generateUid(commercialDao, "Dark", "V'ador"));
		assertEquals("Unexpected uid", "dvaadore", Utils.generateUid(commercialDao, "Dark", "Vâàdôré"));
		assertEquals("Unexpected uid", "dv294", Utils.generateUid(commercialDao, "Dark", "V2*9+4=$"));
	}

	@Test
	public void cleanUpTest() {
		assertEquals("", "svaadore", Utils.cleanUp("S. V'âàdôré"));
	}

	private final class SpecificCommercialDao extends CommercialDao {
		private List<String> existingUids = new ArrayList<>();
		void clearExistingUids() {
			existingUids.clear();
		}
		void addToExistingUids(String... uids) {
			for (String uid : uids) {
				existingUids.add(uid);
			}
		}

		public boolean existsByProperty(String propertyName, Object value) {
			if (StringUtils.equals(propertyName, "uidCommercial") && value != null && value instanceof String) {
				return existingUids.contains(value);
			}
			return false;
		}
	}
}
