package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.proto.c2s.cclass.GoldGameList;
import com.ddm.common.proto.c2s.iclass.CGold_GameList;
import com.ddm.common.proto.c2s.iclass.SGold_GameList;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.room.GoldKeyMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefPractice;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 练习场游戏列表
 * @author Huaxing
 *
 */
public class CGoldGameList extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		
    	final CGold_GameList req = new Gson().fromJson(message, CGold_GameList.class);
    	String gameType =req.gameType;
    	//练习场，游戏列表
    	ArrayList<GoldGameList> gameLists = new ArrayList<GoldGameList>();
    	//获取游戏列表
    	for (RefPractice refPractices: RefDataMgr.getAll(RefPractice.class).values()) {
        	//获取游戏类型
        	if (gameType.equals(refPractices.gameType)) {
        		//获取房间数量。
        		List<String> getKey = GoldKeyMgr.getInstance().getKey(GoldKeyMgr.getInstance().getGameTypeGold(GameType.getGameType(gameType), refPractices.baseMark));
        		int getKeyNum = 0;
        		if (null == getKey) {
        			getKeyNum = 0;
        		} else {
        			getKeyNum = getKey.size();
        		}
        		int random = (int) (Math.random()*100+1);
        		
        		int playerNum = getKeyNum + 100 + random ;
        		int id = refPractices.id;
        		gameLists.add(new GoldGameList(id, playerNum));
        	}
    	}
    	request.response(SGold_GameList.make(gameLists));
	}
	
	
	
}
