package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class S1106_RoomInfo extends BaseSendMsg {
    
    public List<Integer> koubeiList;
    public int evaGood;
    public int evaBad;
    public int fastOut;
    public int midLeave;


    public static S1106_RoomInfo make(List<Integer> koubeiList, int evaGood, int evaBad, int fastOut, int midLeave) {
        S1106_RoomInfo ret = new S1106_RoomInfo();
        ret.koubeiList = koubeiList;
        ret.evaGood = evaGood;
        ret.evaBad = evaBad;
        ret.fastOut = fastOut;
        ret.midLeave = midLeave;

        return ret;
    

    }
}