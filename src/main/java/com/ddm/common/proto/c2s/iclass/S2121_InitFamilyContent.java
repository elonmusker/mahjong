package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.Family_MessageInfo;

import java.util.List;

public class S2121_InitFamilyContent extends BaseSendMsg {
    
    public long familyID;
    public List<Family_MessageInfo> messageInfoList;


    public static S2121_InitFamilyContent make(long familyID, List<Family_MessageInfo> messageInfoList) {
        S2121_InitFamilyContent ret = new S2121_InitFamilyContent();
        ret.familyID = familyID;
        ret.messageInfoList = messageInfoList;

        return ret;
    

    }
}