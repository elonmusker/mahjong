package com.ddm.common.proto.c2s.iclass.yglfl;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;

/**
 * 接收客户端数据
 * 操作牌
 * @author zaf
 *
 */

public class SYGLFL_OpCard extends BaseSendMsg {

	public long roomID;
    public int pos;  //位置
    public int opType;  //PDK_CARD_TYPE 操作类型及牌的类型
    public ArrayList<Byte> cardList;
    public int nextPos ;//下一个操作位
    public boolean turnEnd ;//是否一轮结束
    public boolean isSetEnd = false;
    public int   turnScore;//当前轮分数
    public int   addScorePos;//分数加到谁身上

    public static SYGLFL_OpCard make(long roomID,int pos,int opCardType, int nextPos,  ArrayList<Byte> cardList, boolean turnEnd,  boolean isSetEnd, int turnScore,int addScorePos) {
    	SYGLFL_OpCard ret = new SYGLFL_OpCard();
        ret.roomID = roomID;
        ret.pos = pos;
        ret.opType = opCardType;
        ret.cardList = cardList;
        ret.nextPos = nextPos;
        ret.turnEnd = turnEnd;
        ret.isSetEnd =isSetEnd;
        ret.turnScore = turnScore;
        ret.addScorePos = addScorePos;
        return ret;
    }
}
