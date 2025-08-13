package com.ddm.common.proto.c2s.iclass;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.GoldGameList;

import java.util.List;

/**
 * 练习场游戏列表
 * @author Huaxing
 *
 */
public class SGold_GameList extends BaseSendMsg{
	public List<GoldGameList> gameLists;
	
	public static SGold_GameList make(List<GoldGameList> gameLists) {
		SGold_GameList ret = new SGold_GameList();
		ret.gameLists = gameLists;
        return ret;
    }

}
