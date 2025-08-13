package com.ddm.server.core.network.client2game.handler;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.RequestHandler;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.core.network.client2game.ClientSession;

import java.io.IOException;

/**
 *
 */
public abstract class BaseHandler extends RequestHandler {
	public String getOpName() {
		return this.getClass().getSimpleName();
	}

	public BaseHandler() {
		super();
	}

	public BaseHandler(short opCode, String opName) {
		super(opCode, opName);
	}

	public void handleMessage(final WebSocketRequest request, final String data) throws WSException, IOException {
		if (!(request.getSession() instanceof ClientSession)) {
			CommLogD.warn("{} not handled.", request.getHeader().event);
			return;
		}

		// 加解密处理
		try {
//			if (!GameServer.NOTLOG)
				CommLogD.info("request client Data：{},Interface：{}", data, getOpName());
				handle(request, data);
		} catch (Throwable e) {
			CommLogD.error(this.getClass().getName() + " Exception: ", e);
			request.error(ErrorCode.NotAllow, e.toString());
		}
	}

	public abstract void handle(final WebSocketRequest request, final String message) throws IOException;
}
