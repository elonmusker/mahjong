package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.S2226_InitNotice;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.notice.NoticeMgr;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;

import java.io.IOException;

/**
 * 公告列表
 * 
 * @author liyan
 *
 */
public class CSystemNotice extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message) throws WSException, IOException {

		S2226_InitNotice info = null;
		if (player != null)
			if (player.isOnline()) {
				try {
					NoticeMgr noticeMgr = NoticeMgr.getInstance();
					noticeMgr.NoticeList.clear();
					noticeMgr.init();
					info = noticeMgr.getNoticeInfoList();
				} catch (Exception e) {
					CommLogD.error("get notice's message error" + e);
//					request.error(ErrorCode.ErrorSysMsg,"get notice's message error");
					request.response();

					return;
				}
			} else {
				CommLogD.error("player is outline:" + player.getId());
//				request.error(ErrorCode.ErrorSysMsg,"player is outline:" + player.getId());
				request.response();
				return;
			}
		if (null == info) {
			request.response();
			return;
		}
		if (info.noticeInfoList != null) {
			if (info.noticeInfoList.size() > 0) {
				request.response(info.noticeInfoList);
			} else {
				request.response();
			}
		} else {
			request.response();
		}
	}

}
