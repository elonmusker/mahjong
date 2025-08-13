package com.ddm.common.proto.c2s.iclass.pdk;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.common.Victory;

import java.util.ArrayList;
import java.util.List;


public class SPDK_SetEnd extends BaseSendMsg {

    public long roomID;
    public int setStatus;
    public long startTime;
    public List<Integer> 	roomDoubleList;//房间倍数
    public int 	firstOpPos = -1;//首出牌的位置
    public Victory  robCloseVic ;		//关门位置
    public Victory  reverseRobCloseVic ;	//反关门位置
	public List<Integer> pointList; //得分
	public ArrayList<ArrayList<Integer>> surplusCardList;//剩余牌数
	public List<Victory> doubleList;//倍数  Victory:pos 玩家位置  num:玩家pos对应的加了几倍    在list里面没有找到就标识玩家没有加倍
	public ArrayList<Boolean> beShutDowList; 	//是否被关门


    public static SPDK_SetEnd make(long roomID,int setStatus,  long startTime,List<Integer> 	roomDoubleList,int firstOpPos, Victory  robCloseVic,Victory  reverseRobCloseVic, List<Integer> pointList, ArrayList<ArrayList<Integer>> surplusCardList, List<Victory> doubleList, ArrayList<Boolean> beShutDowList) {
    	SPDK_SetEnd ret = new SPDK_SetEnd();
        ret.roomID = roomID;
        ret.setStatus = setStatus;
        ret.startTime = startTime;
        ret.pointList = pointList;
        ret.surplusCardList = surplusCardList;
        ret.doubleList = doubleList;
        ret.roomDoubleList = roomDoubleList;
        ret.robCloseVic = robCloseVic;
        ret.reverseRobCloseVic = reverseRobCloseVic;
        ret.beShutDowList = beShutDowList;
        ret.firstOpPos = firstOpPos;
        return ret;
    }
}