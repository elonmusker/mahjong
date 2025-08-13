package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;

/**
 * 获取金币场的游戏列表
 * @author Huaxing
 *
 */
public class CGold_GameList extends BaseSendMsg {
	public String gameType;
	
    public static CGold_GameList make(String gameType) {
    	CGold_GameList ret = new CGold_GameList();
    	ret.gameType = gameType;
        return ret;
    }
}
