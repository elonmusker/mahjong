package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CPlayer_LuckDraw;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerLuckDraw;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class CPlayerLuckDraw extends PlayerHandler {
	private static final int LuckDrawList = 1; //奖品列表
	private static final int AllLuckDrawRecord = 2;//最新中奖记录
	private static final int LuckDrawRecord = 3;//个人中奖记录
	private static final int ExeLuckDraw = 4;//执行抽奖
//	private static final int LoginIn = 5;//获取连续登陆奖品
	private static final int FreeLuckDraw = 6;//是否可以免费抽奖
	private static final int Reward = 7;//领取奖品
	private static final int Single_Reward = 8;//领取指定奖品
	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
		final CPlayer_LuckDraw req = new Gson().fromJson(message, CPlayer_LuckDraw.class);
		if (null == req) {
			request.error(ErrorCode.NotAllow, "CPlayerLuckDraw not null");
			return;
		}		
		
		
		if (req.type == LuckDrawList) {
			player.getFeature(PlayerLuckDraw.class).queryLuckDraw(request);
		} else if (req.type == AllLuckDrawRecord) {
			player.getFeature(PlayerLuckDraw.class).queryAllLuckDrawRecord(request);
		} else if (req.type == LuckDrawRecord) {
			player.getFeature(PlayerLuckDraw.class).queryLuckDrawRecord(request);
		} else if (req.type == ExeLuckDraw) {
			player.getFeature(PlayerLuckDraw.class).exeLuckDraw(request, req.luckDrawNum);
		} else if (req.type == FreeLuckDraw) {
			player.getFeature(PlayerLuckDraw.class).freeLuckDraw(request);
		} else if (req.type == Reward) {
			player.getFeature(PlayerLuckDraw.class).reward(request);
		} else if (req.type == Single_Reward) {
			player.getFeature(PlayerLuckDraw.class).singleReward(request,req.recordId);
		} else {
			request.error(ErrorCode.NotAllow, "CPlayerLuckDraw not tyep ");
		}
	}

}
