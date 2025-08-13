package com.ddm.common.proto.c2s.iclass;


import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

public class S1105_GMPack extends BaseSendMsg {
    
    public String result;


    public static S1105_GMPack make(String result) {
        S1105_GMPack ret = new S1105_GMPack();
        ret.result = result;

        return ret;
    

    }
}