package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.axis.utils.ArrayUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Service;

import javax.naming.Name;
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

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public List<People> searchPeople(String search) {
        if (search != null && !search.equals(this.search)) {
            //On refait une recherche si elle est différente de la précédente
            setSearch(search);
            searchResults = new ArrayList<>();
            try {
                People user = peopleDao.findByUid(search);
                searchResults.add(user);
            } catch (Exception e) {
                //La recherche par UID n'a rien donné, on étend la recherche
                searchResults.addAll(peopleDao.findByName(search + "*"));
                searchResults.removeAll(Collections.singleton(null));
                List<People> toRemove = new ArrayList<>();
                for (People foundUser : searchResults) {
                    if (!foundUser.isActive()) {
                        //On retire de la liste les utilisateurs inactifs et ceux dont on ne gère pas encore le Job
                        toRemove.add(foundUser);
                    } else if (JobsList.getJobByName(getUserJob(foundUser)) == null) {
                        toRemove.add(foundUser);
                    }
                }
                searchResults.removeAll(toRemove);
            }
        }

        return new ArrayList<>(searchResults);
    }

    public String getUserJob(People people) {
        Name name = peopleDao.buildFullDn(people.getUid());
        List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
        if (!jobsForUser.isEmpty()) {
            for (Jobs job : jobsForUser) {
                return job.getCn();
            }
        }
        return null;
    }
}
