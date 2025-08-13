package com.ddm.common.proto.c2s.iclass.hbyxmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

public class CHBYXMJ_Liang extends BaseSendMsg {
	public long roomID;
	public int posIndex;
	public List<List<Integer>> chiList = new ArrayList<List<Integer>>();
	
	public static CHBYXMJ_Liang make(long roomID, int posIndex,List<List<Integer>> chiList) {
		CHBYXMJ_Liang ret = new CHBYXMJ_Liang();
		ret.roomID = roomID;
		ret.posIndex = posIndex;
		ret.chiList = chiList;
		return ret;
	}
}