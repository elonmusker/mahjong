package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2116_JoinFamily extends BaseSendMsg {
    
    public long familyID;


    public static C2116_JoinFamily make(long familyID) {
        C2116_JoinFamily ret = new C2116_JoinFamily();
        ret.familyID = familyID;

        return ret;
    

    }
}