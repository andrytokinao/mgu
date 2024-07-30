package com.linkeo.si.gestusr.utils;

import com.linkeo.si.commons.directory.AbstractPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Created by François on 11/09/2015.
 */
@ContextConfiguration(locations = {"classpath:applicationContext-dao.xml", "classpath:applicationContext.xml"})

public class UtilsTest {

    @Autowired
    CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    static PeopleDao peopleDao;

    @Test
    public void testBe() {
        //peopleDao.findByUid("trelol");
        CrmUtilisateur crmUtilisateur = crmUtilisateurDao.findByUidUtilisateur("test22");
        System.out.println("------------- test be ");
    }

    @Test
    public void testGenerateUid() throws Exception {
        SpecificPeopleDao peopleDao = new SpecificPeopleDao();
        assertEquals("Unexpected uid", "dvador", Utils.generateUid("Dark", "Vador"));

        peopleDao.addToExistingUids("dvador");
        assertEquals("Unexpected uid", "davador", Utils.generateUid("Dark", "Vador"));

        peopleDao.addToExistingUids("davador", "darvador");
        assertEquals("Unexpected uid", "darkvador", Utils.generateUid("Dark", "Vador"));

        peopleDao.addToExistingUids("darkvador");
        assertEquals("Unexpected uid", "dvador2", Utils.generateUid("Dark", "Vador"));

        peopleDao.clearExistingUids();
        assertEquals("Unexpected uid", "dsvador", Utils.generateUid("Dark", "S. Vador"));
        assertEquals("Unexpected uid", "dvador", Utils.generateUid("Dark", "V'ador"));
        assertEquals("Unexpected uid", "dvaadore", Utils.generateUid("Dark", "Vâàdôré"));
        assertEquals("Unexpected uid", "dv294", Utils.generateUid("Dark", "V2*9+4=$"));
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

    public static void main(String[] args) {
        People p = new People();

        p.setDescription("test creation of  User");
        p.setUid("dupon24");
        p.setEmployeetype("Si");
        p.setOu("si");
        p.setFirstName("dupon2024");
        p.setLastName("dupon2024");
        p.setEmail("dupon24@linkeo.com");
        p.setEmployerNumber("1234");
        p.setDisplayName("dupon dupon");
        p.setSambaSID("S-1-5-21-3827710982-351117071-1632620213");
        p.setSambaAcctFlags("U");
        p.setSambaDomainName("FICHIERSLINKEO");
        p.setSambaNTPassword("324C707471D3967E11A3A04749244356");
        p.setSambaPrimaryGroupSID("S-1-5-21-3827710982-351117071-1632620213-3203");
        p.setSambaPwdLastSet("1542190373");

        PeopleDao pDao = new PeopleDao();
        pDao.addUser(p);

        People foundPeople = new People();
        foundPeople = pDao.findByUid("dupon24");

        System.out.println(foundPeople.toString());

    }
}
