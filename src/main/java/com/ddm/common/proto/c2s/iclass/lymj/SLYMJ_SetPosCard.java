package com.ddm.common.proto.c2s.iclass.lymj;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;

import java.util.ArrayList;
import java.util.List;

/**
 * 重新设置玩家手牌
 * @author Huaxing
 *
 */
public class SLYMJ_SetPosCard extends BaseSendMsg  {
    public long roomID;
	// 每个玩家的牌面
	public List<LYMJSet_Pos> setPosList = new ArrayList<>();


    public static SLYMJ_SetPosCard make(long roomID,List<LYMJSet_Pos> setPosList) {
    	SLYMJ_SetPosCard ret = new SLYMJ_SetPosCard();
        ret.roomID = roomID;
        ret.setPosList = setPosList;

        return ret;
    

    }
}
