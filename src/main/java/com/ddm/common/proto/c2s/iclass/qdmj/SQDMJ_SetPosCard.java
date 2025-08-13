package com.ddm.common.proto.c2s.iclass.qdmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

/**
 * 重新设置玩家手牌
 * 
 * @author Huaxing
 * @param <T>
 *
 */
public class SQDMJ_SetPosCard<T> extends BaseSendMsg {
	public long roomID;
	// 每个玩家的牌面
	public List<T> setPosList = new ArrayList<>();

	public static <T> SQDMJ_SetPosCard make(long roomID, List<T> setPosList) {
		SQDMJ_SetPosCard ret = new SQDMJ_SetPosCard();
		ret.roomID = roomID;
		ret.setPosList = setPosList;

		return ret;

	}
}
