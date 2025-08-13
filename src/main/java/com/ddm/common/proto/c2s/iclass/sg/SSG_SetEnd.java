package com.ddm.common.proto.c2s.iclass.sg;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;


public class SSG_SetEnd extends BaseSendMsg {

    public long roomID;
    public int setStatus;
    public long startTime;
    public List<Integer> crawTypeList ;//牛牛类型
	public List<Integer> pointList; //得分
	public ArrayList<ArrayList<Byte>> cards = new ArrayList<ArrayList<Byte>>();	//牌

    public static SSG_SetEnd make(long roomID,int setStatus, long startTime, List<Integer> crawTypeList, List<Integer> pointList, ArrayList<ArrayList<Byte>> cards) {
    	SSG_SetEnd ret = new SSG_SetEnd();
        ret.roomID = roomID;
        ret.setStatus = setStatus;
        ret.startTime = startTime;
        ret.crawTypeList = crawTypeList;
        ret.pointList = pointList;
        ret.cards = cards;
        return ret;


    }
}