package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C2118_AddFamilyContent extends BaseSendMsg {
    
    public int likeID;
    public String content;


    public static C2118_AddFamilyContent make(int likeID, String content) {
        C2118_AddFamilyContent ret = new C2118_AddFamilyContent();
        ret.likeID = likeID;
        ret.content = content;

        return ret;
    

    }
}