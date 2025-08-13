package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.cenum.SSSEnum.SSSType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;


public class C2314_SubmitCard extends BaseSendMsg {
    
    public long roomID;
    public List<Integer> cards;
    public boolean UseSpecial;
    public SSSType spType;


    public static C2314_SubmitCard make(long roomID, List<Integer> cards, boolean UseSpecial, SSSType spType) {
        C2314_SubmitCard ret = new C2314_SubmitCard();
        ret.roomID = roomID;
        ret.cards = cards;
        ret.UseSpecial = UseSpecial;
        ret.spType = spType;

        return ret;
    

    }
}