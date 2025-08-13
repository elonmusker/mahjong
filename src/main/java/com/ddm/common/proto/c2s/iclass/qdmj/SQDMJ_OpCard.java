package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

public class SQDMJ_OpCard extends BaseSendMsg {

    public long roomID;
    public int setID;
    public int roundID;
    public ArrayList<Integer> cardList;
    public int opType;

    public static List<Integer> card = null;//听游金的牌ID List

    public static SQDMJ_OpCard make(long roomID, int setID, int roundID, ArrayList<Integer> cardList, int opType) {
        SQDMJ_OpCard ret = new SQDMJ_OpCard();
        ret.roomID = roomID;
        ret.setID = setID;
        ret.roundID = roundID;
        ret.cardList = cardList;
        ret.opType = opType;

        return ret;


    }
}