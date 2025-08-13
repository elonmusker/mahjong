package com.ddm.common.proto.c2s.iclass.yglfl;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;


public class SYGLFL_SetEnd extends BaseSendMsg {

    public long roomID;
    public int setStatus;
    public long startTime;
	public List<Integer> pointList; //得分
	public List<Integer> baseScoreList;//基础分
	public List<Integer> rootNumberList;//根数
	public List<Integer> rewardScoreList;//奖励分数
	public ArrayList< ArrayList<Byte>> cardList;	//牌


    public static SYGLFL_SetEnd make(long roomID,int setStatus,  long startTime,List<Integer> pointList,List<Integer> baseScoreList,List<Integer> rootNumberList, List<Integer> rewardScoreList, ArrayList< ArrayList<Byte>> cardList) {
    	SYGLFL_SetEnd ret = new SYGLFL_SetEnd();
        ret.roomID = roomID;
        ret.setStatus = setStatus;
        ret.startTime = startTime;
        ret.pointList = pointList;
        ret.baseScoreList = baseScoreList;
        ret.rootNumberList = rootNumberList;
        ret.rewardScoreList = rewardScoreList;
        ret.cardList = cardList;
        return ret;
    }
}