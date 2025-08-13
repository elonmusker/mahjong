package com.ddm.common.proto.c2s.iclass.yglfl;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 打牌操作
 * @author zaf
 *
 */

public class CYGLFL_OpCard extends BaseSendMsg {

	public long roomID;
    public int pos;  //位置
    public int opCardType;  //PDK_CARD_TYPE 操作类型及牌的类型
    public ArrayList<Byte> cardList;


    public static CYGLFL_OpCard make(long roomID,int pos,int opCardType,  ArrayList<Byte> cardList) {
    	CYGLFL_OpCard ret = new CYGLFL_OpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opCardType = opCardType;
        ret.cardList = cardList;
        return ret;
    }
}
