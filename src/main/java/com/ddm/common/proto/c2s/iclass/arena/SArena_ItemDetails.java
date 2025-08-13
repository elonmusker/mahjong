package com.ddm.common.proto.c2s.iclass.arena;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.arena.ArenaItemDetails;

/**
 * 比赛场详情
 * @author Huaxing
 *
 */
public class SArena_ItemDetails extends BaseSendMsg {
	public ArenaItemDetails aItemDetails;
	public static SArena_ItemDetails make(ArenaItemDetails aItemDetails) {
		SArena_ItemDetails ret = new SArena_ItemDetails();
    	ret.aItemDetails = aItemDetails;
        return ret;   
	}
}
