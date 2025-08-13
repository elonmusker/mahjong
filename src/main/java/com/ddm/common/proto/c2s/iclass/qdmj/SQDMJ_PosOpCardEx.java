package com.ddm.common.proto.c2s.iclass.qdmj;



import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
public class SQDMJ_PosOpCardEx<T> extends BaseSendMsg {

	public long roomID;
	public int pos;
	public T set_Pos;
	public OpType opType;
	public ArrayList<Integer> opCardList;
	public boolean isFlash;

	public static <T> SQDMJ_PosOpCardEx make(long roomID, int pos, T set_Pos,
			OpType opType, ArrayList<Integer> opCardList, boolean isFlash) {
		SQDMJ_PosOpCardEx ret = new SQDMJ_PosOpCardEx();
		ret.roomID = roomID;
		ret.pos = pos;
		ret.set_Pos = set_Pos;
		ret.opType = opType;
		ret.opCardList = opCardList;
		ret.isFlash = isFlash;

		return ret;

	}
}