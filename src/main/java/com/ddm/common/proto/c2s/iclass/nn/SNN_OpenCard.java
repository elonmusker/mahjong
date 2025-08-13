package com.ddm.common.proto.c2s.iclass.nn;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.List;

/**
 * 亮牌
 * @author zaf
 *
 */
public class SNN_OpenCard extends BaseSendMsg {
    
    public long roomID;
    public int pos; 
    public boolean isSelectCard;//是否客户端自己选择牌
    public List<Byte> cardList; //后两张为牛几

    public static SNN_OpenCard make(long roomID, int pos, boolean isSelectCard, List<Byte> cardList) {
        SNN_OpenCard ret = new SNN_OpenCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.isSelectCard = isSelectCard;
        ret.cardList = cardList;
        return ret;
    }
}