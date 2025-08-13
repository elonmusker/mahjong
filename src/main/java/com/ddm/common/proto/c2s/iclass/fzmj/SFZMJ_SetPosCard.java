package com.ddm.common.proto.c2s.iclass.fzmj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

import java.util.ArrayList;
import java.util.List;

/**
 * 重新设置玩家手牌
 * @author Huaxing
 * @param <T>
 *
 */
public class SFZMJ_SetPosCard<T> extends BaseSendMsg  {
    public long roomID;
	// 每个玩家的牌面
	public List<T> setPosList = new ArrayList<>();


    public static <T>SFZMJ_SetPosCard make(long roomID,List<T> setPosList) {
    	SFZMJ_SetPosCard ret = new SFZMJ_SetPosCard();
        ret.roomID = roomID;
        ret.setPosList = setPosList;

        return ret;
    

    }
}
