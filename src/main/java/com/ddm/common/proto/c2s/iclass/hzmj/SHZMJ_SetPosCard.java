package com.ddm.common.proto.c2s.iclass.hzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

/**
 * 重新设置玩家手牌
 * @author Huaxing
 * @param <T>
 *
 */
public class SHZMJ_SetPosCard<T> extends BaseSendMsg  {
    public long roomID;
	// 每个玩家的牌面
	public List<T> setPosList = new ArrayList<>();


    public static <T>SHZMJ_SetPosCard make(long roomID,List<T> setPosList) {
    	SHZMJ_SetPosCard ret = new SHZMJ_SetPosCard();
        ret.roomID = roomID;
        ret.setPosList = setPosList;

        return ret;
    

    }
}
