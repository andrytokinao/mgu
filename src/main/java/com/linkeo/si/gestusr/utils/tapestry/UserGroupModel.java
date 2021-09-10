package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.util.AbstractSelectModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserGroupModel extends AbstractSelectModel {
    private List<UserGroup> userGroups;

    public UserGroupModel(List<UserGroup> UserGroup) {
        this.userGroups = UserGroup;
        Collections.sort(userGroups, new BeanComparator("nom"));
    }

    @Override
    public List<OptionGroupModel> getOptionGroups() {
        return null;
    }

    @Override
    public List<OptionModel> getOptions() {
        List<OptionModel> options = new ArrayList<>();
        for (UserGroup userGroup : userGroups) {
            options.add(new OptionModelImpl(userGroup.getNom(), userGroup));
        }
        return options;
    }

}
