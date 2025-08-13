package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

public class C2111_OpCard extends BaseSendMsg {
    
    public long roomID;
    public int setID;
    public int roundID;
    public int cardID;
    public int opType;
    
    public static List<Integer> card = null;//听游金的牌ID List

    public static C2111_OpCard make(long roomID, int setID, int roundID, int cardID, int opType) {
        C2111_OpCard ret = new C2111_OpCard();
        ret.roomID = roomID;
        ret.setID = setID;
        ret.roundID = roundID;
        ret.cardID = cardID;
        ret.opType = opType;

        return ret;
    

    }
}