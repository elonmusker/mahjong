package com.ddm.common.proto.c2s.iclass.pdk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 加倍
 * @author zaf
 *
 */

public class CPDK_OpCard extends BaseSendMsg {

	public long roomID;
    public int pos;  //位置
    public int opCardType;  //PDK_CARD_TYPE 操作类型及牌的类型
    public ArrayList<Byte> cardList;
    public int daiNum;//带几张牌


    public static CPDK_OpCard make(long roomID,int pos,int opCardType,  ArrayList<Byte> cardList, int daiNum) {
    	CPDK_OpCard ret = new CPDK_OpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opCardType = opCardType;
        ret.cardList = cardList;
        ret.daiNum = daiNum;
        return ret;
    }
}
