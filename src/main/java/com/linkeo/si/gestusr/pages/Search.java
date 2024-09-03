package com.linkeo.si.gestusr.pages;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.SearchService;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.Response;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static com.linkeo.si.gestusr.services.RestCasClientService.logger;

public class Search extends AbstractPage {

    @Component(id = "searchUserForm")
    private Form searchForm;

    @Component(id = "searchSubmitType")
    private Submit searchSubmitType;

    @Inject
    private JobService jobService;

    protected List<People> foundUsers;

    protected People currentUser;

    String onPassivate() {
        return searchText;
    }

    void onActivate(String searchText) {
        this.searchText = searchText;
        foundUsers = searchUsers(this.searchText);
        if (foundUsers.size() == 1) {
            currentUser = foundUsers.get(0);
            if (jobService.findByLdapId(getUserJob(currentUser)) == null) {
                //Le job n'est pas géré, on ne permet pas la modification
                currentUser = null;
            }
            foundUsers.clear();
        } else if (foundUsers.size() > 1) {
            Collections.sort(foundUsers, new Comparator<People>() {
                @Override
                public int compare(People o1, People o2) {
                    return o1.getLastName().compareTo(o2.getLastName());
                }
            });
        }
    }

    List<String> onProvideCompletionsFromSearchUser(String partial) {
        List<String> names = new ArrayList<>();
        if (partial.length() > 1) {
            List<People> people = searchService.searchPeople(partial);
            for (People p : people) {
                Job job = jobService.findByLdapId(getUserJob(p));
                if (job != null) {
                    //On ne propose que les uid dont le job est géré
                    names.add(p.getUid());
                }
            }
            Collections.sort(names);
        }
        return names;
    }

    @CommitAfter
    public String onSuccess() {
        return "Search";
    }





}
