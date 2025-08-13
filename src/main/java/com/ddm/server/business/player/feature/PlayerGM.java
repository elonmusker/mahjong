package com.ddm.server.business.player.feature;

import com.ddm.common.proto.c2s.iclass.CPlayerFeedback;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;

public class PlayerGM extends Feature {

	public PlayerGM(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {		
	}

	/**
	 * GM 踢人
	 * @param request
	 * @param req
	 */
	public void gmFeedBack (WebSocketRequest request,CPlayerFeedback req) {
		//数据不存在
		if (null == req) {
			return;
		}
		//检查用户是否有权限踢出玩家
		if (!this.player.isGmLevelEx()) {
			request.error(ErrorCode.NotAllow, "your gm level not engouh");
			return;
		}
		//获取反馈数据
		String msg = req.msg;
		Player player = PlayerMgr.getInstance().getPlayer(StringUtils.getPid(msg));
		if (null != player) {
			player.getFeature(PlayerRoom.class).onGMExitRoom();
		}
	}
	
	
	/**
	 * 后台踢人
	 */
	public void gmKickPlayer () {
		this.player.getFeature(PlayerRoom.class).onGMExitRoom();
	}
	

}
