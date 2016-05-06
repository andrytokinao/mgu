package com.linkeo.si.gestusr.utils;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Created by François on 11/09/2015.
 */
public class UtilsTest {

	@Test
	public void testGenerateUid() throws Exception {
		SpecificPeopleDao peopleDao = new SpecificPeopleDao();
		assertEquals("Unexpected uid", "dvador", Utils.generateUid(peopleDao, "Dark", "Vador"));

		peopleDao.addToExistingUids("dvador");
		assertEquals("Unexpected uid", "davador", Utils.generateUid(peopleDao, "Dark", "Vador"));

		peopleDao.addToExistingUids("davador", "darvador");
		assertEquals("Unexpected uid", "darkvador", Utils.generateUid(peopleDao, "Dark", "Vador"));

		peopleDao.addToExistingUids("darkvador");
		assertEquals("Unexpected uid", "dvador2", Utils.generateUid(peopleDao, "Dark", "Vador"));

		peopleDao.clearExistingUids();
		assertEquals("Unexpected uid", "dsvador", Utils.generateUid(peopleDao, "Dark", "S. Vador"));
		assertEquals("Unexpected uid", "dvador", Utils.generateUid(peopleDao, "Dark", "V'ador"));
		assertEquals("Unexpected uid", "dvaadore", Utils.generateUid(peopleDao, "Dark", "Vâàdôré"));
		assertEquals("Unexpected uid", "dv294", Utils.generateUid(peopleDao, "Dark", "V2*9+4=$"));
	}

	@Test
	public void dateTest() {
		assertTrue("Bad date", DateUtils.getDate("20160509").equals(DateUtils.parseDate("2016-05-09T00:00:00CEST", "yyyy-MM-dd'T'HH:mm:ssz")));
	}

	@Test
	public void cleanUpTest() {
		assertEquals("", "svaadore", Utils.cleanUp("S. V'âàdôré"));
	}

	private final class SpecificPeopleDao extends PeopleDao {
		private List<String> existingUids = new ArrayList<>();
		void clearExistingUids() {
			existingUids.clear();
		}
		void addToExistingUids(String... uids) {
			for (String uid : uids) {
				existingUids.add(uid);
			}
		}

		@Override
		public People findByUid(String uid) {
			if (uid != null && uid instanceof String && existingUids.contains(uid)) {
				People people = new People();
				people.setUid(uid);
				return people;
			}
			return null;
		}

		public boolean existsByProperty(String propertyName, Object value) {
			if (StringUtils.equals(propertyName, "uidCommercial") && value != null && value instanceof String) {
				return existingUids.contains(value);
			}
			return false;
		}
	}
}
