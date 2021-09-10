package com.linkeo.si.gestusr.utils.tapestry;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.services.UserGroupService;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.services.ValueEncoderFactory;

public class UserGroupEncoder implements ValueEncoder<UserGroup>, ValueEncoderFactory<UserGroup> {

    private UserGroupService userGroupService;

    public UserGroupEncoder(UserGroupService userGroupService) {
        this.userGroupService = userGroupService;
    }

    @Override
    public String toClient(UserGroup value) {
        return (value != null ? String.valueOf(value.getIduserGroupe()) : "");
    }

    @Override
    public UserGroup toValue(String id) {
        UserGroup res = null;
        if (id != null) {
            try {
                res = userGroupService.findById(Integer.parseInt(id));
            } catch (Exception ignored) {
            }
        }
        return res;
    }

    @Override
    public ValueEncoder<UserGroup> create(Class<UserGroup> type) {
        return this;
    }
}
