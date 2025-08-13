package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.proto.c2s.iclass.SServer_Time;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.core.network.client2game.handler.BaseHandler;

import java.io.IOException;

/**
 * 获取系统时间
 * @author Huaxing
 *
 */
public class CServerTime extends BaseHandler {

	@Override
	public void handle(WebSocketRequest request, String message)
			throws IOException {
		request.response(SServer_Time.make(CommTime.nowSecond(), CommTime.nowMS()));
	}

}
