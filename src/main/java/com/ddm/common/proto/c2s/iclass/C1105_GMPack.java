package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class C1105_GMPack extends BaseSendMsg {
    
    public String cmdString;


    public static C1105_GMPack make(String cmdString) {
        C1105_GMPack ret = new C1105_GMPack();
        ret.cmdString = cmdString;

        return ret;
    

    }
}