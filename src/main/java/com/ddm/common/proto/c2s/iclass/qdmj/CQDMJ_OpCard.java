package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

public class CQDMJ_OpCard extends BaseSendMsg {

    public long roomID;
    public int setID;
    public int roundID;
    public ArrayList<Integer> cardList;  //牌

//    public static List<Integer> card = null;//听游金的牌ID List

    public static CQDMJ_OpCard make(long roomID, int setID, int roundID, ArrayList<Integer> cardList) {
        CQDMJ_OpCard ret = new CQDMJ_OpCard();
        ret.roomID = roomID;
        ret.setID = setID;
        ret.roundID = roundID;
        ret.cardList = cardList;

        return ret;


    }
}