package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.AttributesMapper;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.filter.*;
import org.springframework.stereotype.Service;

import javax.naming.Name;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created by tvillard on 27/10/2015.
 */
@Service
public class SearchService {

    private String search;

    private List<People> searchResults;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private LdapTemplate ldapTemplate;

    private Logger logger = Logger.getLogger(getClass());

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public List<People> searchPeople(String search) {
        if (StringUtils.isNotEmpty(search) && !StringUtils.equals(search, this.search)) {
            //On refait une recherche si elle est différente de la précédente
            setSearch(search);
            searchResults = new ArrayList<>();
            People user = Utils.ldapGetPeopleByUid(peopleDao, search);
            if (user != null)
                searchResults.add(user);
            else {
                //La recherche par UID n'a rien donné, on étend la recherche
                List<People> peopleList = findByOtherCriteria(search);
                if (CollectionUtils.isNotEmpty(peopleList)) {
                    searchResults.addAll(peopleList);
                }
                searchResults.removeAll(Collections.singleton(null));
            }
        }
        return searchResults;
    }

    private List<People> findByOtherCriteria(String name) {
        List<People> peopleList = new ArrayList<>();
        if (StringUtils.isBlank(name)) {

            return ListUtils.EMPTY_LIST;
        }
        name = name + "*";

        if (StringUtils.length(name) > 4) {
            name = "*" + name;
        }

        OrFilter filter = new OrFilter();
        AndFilter andFilter = new AndFilter();

        AndFilter filter1 = new AndFilter();
        filter1.and(new EqualsFilter("objectclass", "person"));
        filter1.and(new LikeFilter(People.LASTNAME_SCHEMA_ATTRIBUTE, name));
        filter.or(filter1);

        AndFilter filter2 = new AndFilter();
        filter2.and(new EqualsFilter("objectclass", "person"));
        filter2.and(new LikeFilter(People.FIRSTSURNAME_SCHEMA_ATTRIBUTE, name));
        filter.or(filter2);

        AndFilter filter3 = new AndFilter();
        filter3.and(new EqualsFilter("objectclass", "person"));
        filter3.and(new LikeFilter("name", name));
        filter.or(filter3);

        AndFilter filter4 = new AndFilter();
        filter4.and(new EqualsFilter("objectclass", "person"));
        filter4.and(new LikeFilter(People.DISPLAYNAME_SCHEMA_ATTRIBUTE, name));
        filter.or(filter4);

        AndFilter filter5 = new AndFilter();
        filter5.and(new EqualsFilter("objectclass", "uidObject"));
        filter5.and(new LikeFilter("uid", name));
        filter.or(filter5);

        AndFilter filter6 = new AndFilter();
        if (StringUtils.contains(name, ".")) {
            filter6.and(new EqualsFilter("objectclass", "lnkExtInfo"));
            filter6.and(new LikeFilter(People.MAIL, name));
            filter.or(filter6);
        }
        andFilter.and(filter);

        // Ne pas prendre les user inactives
        andFilter.and(new EqualsFilter("objectclass", "person"));
        andFilter.and(new NotPresentFilter(People.IS_INACTIVE));

        try {
            peopleList = ldapTemplate.search("", andFilter.encode(),
                    new PersonAttributMapper());
        } catch (Exception ignored) {
            logger.error("Unable to get people from search #" + name, ignored);
        }
        return peopleList;
    }

    private String getUserJob(People people) {
        Name name = peopleDao.buildFullDn(people.getUid());
        List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
        return (!jobsForUser.isEmpty() ? jobsForUser.get(0).getCn() : null);
    }

    private static class PersonAttributMapper implements AttributesMapper {
        public People mapFromAttributes(Attributes attrs)
                throws NamingException {
            People p = new People();

            if (attrs.get("uid") != null)
                p.setUid(attrs.get("uid").get().toString());

            if (p.getUid().equals("nobody")) // nobody is not actually an user.
                return null;

            if (attrs.get(People.FIRSTSURNAME_SCHEMA_ATTRIBUTE) != null)
                p.setFirstName(attrs.get(People.FIRSTSURNAME_SCHEMA_ATTRIBUTE).get().toString());

            if (attrs.get(People.LASTNAME_SCHEMA_ATTRIBUTE) != null)
                p.setLastName(attrs.get(People.LASTNAME_SCHEMA_ATTRIBUTE).get().toString());

            if (attrs.get(People.EMPLOYEE_NUMBER) != null)
                p.setEmployerNumber(attrs.get(People.EMPLOYEE_NUMBER).get().toString());

            if (attrs.get(People.MAIL) != null)
                p.setEmail(attrs.get(People.MAIL).get().toString());

            if (attrs.get("ou") != null)
                p.setOu(attrs.get("ou").get().toString());

            if (attrs.get(People.DESCRIPTION_SCHEMA_ATTRIBUTE) != null)
                p.setDescription(attrs.get(People.DESCRIPTION_SCHEMA_ATTRIBUTE).get().toString());

            if (attrs.get(People.TITLE) != null)
                p.setTitle(attrs.get(People.TITLE).get().toString());

            if (attrs.get(People.DISPLAYNAME_SCHEMA_ATTRIBUTE) != null)
                p.setDisplayName(attrs.get(People.DISPLAYNAME_SCHEMA_ATTRIBUTE).get().toString());

            if (attrs.get(People.ZONE_SCHEMA_ATTRIBUTE) != null)
                p.setEmployeetype(attrs.get(People.ZONE_SCHEMA_ATTRIBUTE).get().toString());

            if (attrs.get(People.USERPASSWORD) != null) {
                try {
                    String pass = new String((byte[]) attrs.get(People.USERPASSWORD).get());
                    p.setUserpassword(pass);
                } catch (Exception e) {
                    p.setUserpassword("?userpassword?");
                }
            }

            //telephoneNumber
            if (attrs.get(People.TELEPHONE_NUMBER) != null) {
                p.setTelephoneNumber(attrs.get(People.TELEPHONE_NUMBER).get().toString().replace("+33", "0"));
            } else if (attrs.get(People.MOBILE) != null) {
                p.setTelephoneNumber(attrs.get(People.MOBILE).get().toString().replace("+33", "0"));
            }

            //Adresse
            if (attrs.get(People.CITY) != null)
                p.setCity(attrs.get(People.CITY).get().toString());

            if (attrs.get(People.STREET) != null)
                p.setStreet(attrs.get(People.STREET).get().toString());

            if (attrs.get(People.POSTAL_CODE) != null)
                p.setPostalCode(attrs.get(People.POSTAL_CODE).get().toString());

            if (attrs.get(People.IS_INACTIVE) != null)
                p.setIsInactive(Boolean.valueOf(attrs.get(People.IS_INACTIVE).get().toString()));

            return p;
        }
    }
}
