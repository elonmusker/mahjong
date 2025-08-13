package com.ddm.server.core.network.client2game;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.MessageType;
import com.ddm.common.server.websocket.def.TerminalType;
import com.ddm.common.server.websocket.handler.MessageDispatcher;
import com.ddm.common.server.websocket.handler.MessageHeader;
import com.ddm.common.server.websocket.handler.requset.NotifyDispatcher;
import com.ddm.common.server.websocket.handler.requset.RequestDispatcher;
import com.ddm.common.server.websocket.handler.response.ResponseDispatcher;
import com.ddm.common.server.websocket.server.ServerMessageDispatcher;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.ddm.server.core.server.ServerConfig;

import java.nio.ByteBuffer;

public class ClientHandlerDispatcher extends ServerMessageDispatcher<ClientSession> {

	@Override
	public void init() {
		RequestDispatcher<ClientSession> dRequest = new RequestDispatcher<ClientSession>(TerminalType.GameServer,
				ServerConfig.ServerID()) {
			@Override
			public void forward(ClientSession session, MessageHeader header, String data) {
				CommLogD.error("[ClientHandlerDispatcher]暂时无跨服功能,消息无法转发");
			}
		};
		this.putDispatcher(MessageType.Request, dRequest);

		NotifyDispatcher<ClientSession> dNotify = new NotifyDispatcher<ClientSession>(TerminalType.GameServer,
				ServerConfig.ServerID(), dRequest) {
			@Override
			public void forward(ClientSession session, MessageHeader header, String data) {
				CommLogD.error("[ClientHandlerDispatcher]暂时无跨服功能,消息无法转发");
			}
		};
		this.putDispatcher(MessageType.Notify, dNotify);

		ResponseDispatcher<ClientSession> dResponse = new ResponseDispatcher<ClientSession>(TerminalType.GameServer,
				ServerConfig.ServerID()) {
			@Override
			public void forward(ClientSession session, MessageHeader header, String data) {
				CommLogD.error("[ClientHandlerDispatcher]暂时无跨服功能,消息无法转发");
			}
		};
		this.putDispatcher(MessageType.Response, dResponse);

		this.registerRequestHandlers(BaseHandler.class);
	}

	@Override
	public int handleRawMessage(final ClientSession session, ByteBuffer stream) {
		try {
			MessageHeader header = new MessageHeader();
			header.messageType = MessageType.values()[stream.get()];// 客户端提取
			// header.srcType = (byte) TerminalType.Client.ordinal();
			// header.srcId = session.getPlayer() == null ? 0 :
			// session.getPlayer().getPid();
			// header.descType = (byte) TerminalType.GameServer.ordinal();
			// header.descId = ServerConfig.ServerID();
			header.sequence = stream.getShort();// 客户端提取

			short length = stream.getShort();
			byte[] event = new byte[length];
			stream.get(event);
			header.event = new String(event, "UTF-8");// 客户端提取

			MessageDispatcher<ClientSession> dispatcher = _messageDispatcher.get(header.messageType);
			if (dispatcher == null) {
				CommLogD.error("[WSBaseSocketListener] 协议类型错误 类型:{}", header.messageType);
				return -1;
			}

			byte[] msg = new byte[stream.getShort()];
			stream.get(msg);
//			CommLogD.error("[C->S]---------------messageType:{},sequence:{}    strlen:{},event:{},    strlen:{},msg:{}",
//					header.messageType, header.sequence, length, header.event, msg.length, new String(msg, "UTF-8"));// jason
			return dispatcher.dispatch(session, header, new String(msg, "UTF-8"));
		} catch (Exception e) {
			CommLogD.error("[WSBaseSocketListener] 协议处理协议信息处理时错误:", e);
		}
		return -2;
	}

}
