package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C1006_RoleLogin extends BaseSendMsg {
    
    public long accountID;


    public static C1006_RoleLogin make(long accountID) {
        C1006_RoleLogin ret = new C1006_RoleLogin();
        ret.accountID = accountID;

        return ret;
    

    }
}