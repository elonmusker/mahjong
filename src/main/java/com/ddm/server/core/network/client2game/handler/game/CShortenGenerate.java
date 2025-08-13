package com.ddm.server.core.network.client2game.handler.game;

import com.ddm.common.proto.c2s.iclass.CShorten_Generate;
import com.ddm.common.proto.c2s.iclass.SShorten_Generate;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.client.HttpAsyncTimeoutClient;
import com.ddm.common.server.http.client.IResponseHandler;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.network.client2game.handler.PlayerHandler;
import com.google.gson.Gson;

import java.io.IOException;

/**
 * 短链接生成
 * @author Huaxing
 *
 */
public class CShortenGenerate extends PlayerHandler {

	@Override
	public void handle(Player player, WebSocketRequest request, String message)
			throws WSException, IOException {
    	final CShorten_Generate shortenGenerate = new Gson().fromJson(message, CShorten_Generate.class);
    	String url = shortenGenerate.url;
    	if (!StringUtils.isNotStrNull(url)) {
    		request.error(ErrorCode.InvalidParam,"url not null");
    		return;
    	}
    	HttpAsyncTimeoutClient.startHttpGet(url,500,500, new IResponseHandler() {
			@Override
			public void failed(Exception exception) {				
				request.error(ErrorCode.NotAllow,"startHttpGet Exception "+exception);
				return;
			}
			@Override
			public void compeleted(String response) {
				request.response(SShorten_Generate.make(response));
				return;
			}
		});
	}



}
