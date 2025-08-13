package com.ddm.common.server.websocket.server;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.BaseSession;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.def.MessageType;
import com.ddm.common.server.websocket.def.TerminalType;
import com.ddm.common.server.websocket.handler.MessageHeader;
import com.ddm.common.server.websocket.handler.response.ResponseHandler;
import com.google.gson.Gson;
import org.apache.mina.core.session.IoSession;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


/**
 * server连接代理对象
 *
 * @author blade
 */
public abstract class ServerSession extends BaseSession {

	private Map<String, ServerSocketRequestMgr> requestMgrs = new HashMap<>();

	private int remoteServerID = -1;
	private TerminalType remoteServerType;

	private int localServerid;
	private TerminalType localServerType;

	public ServerSession(TerminalType localServerType, int localServerid, TerminalType remoteServerType, IoSession session, long sessionID) {
		super(session, sessionID);
		this.localServerType = localServerType;
		this.localServerid = localServerid;
		this.remoteServerType = remoteServerType;
	}

	public void setRemoteServerID(int serverID) {
		this.remoteServerID = serverID;
	}

	public int getRemoteServerID() {
		return this.remoteServerID;
	}

	public TerminalType getRemoteServerType() {
		return this.remoteServerType;
	}

	public int getLocalServerid() {
		return this.localServerid;
	}

	private ServerSocketRequestMgr getRequestMgr(String opcode) {
		ServerSocketRequestMgr requestMgr = this.requestMgrs.get(opcode);
		if (requestMgr == null) {
			synchronized (this.requestMgrs) {
				requestMgr = this.requestMgrs.get(opcode);
				if (requestMgr == null) {
					requestMgr = new ServerSocketRequestMgr(this, opcode);
					this.requestMgrs.put(opcode, requestMgr);
				}
			}
		}
		return requestMgr;
	}

	public void request(TerminalType desctype, long descid, String opcode, Object protocol, ResponseHandler handler) {
		ServerSocketRequest request = this.getRequestMgr(opcode).genRequest(handler);
		if (request != null) {
			this.sendRequest(MessageType.Request, desctype, descid, opcode, request.getSequence(), protocol);
		} else {
			CommLogD.error("[ServerSession]消息请求队列已满，发送失败!");
		}
	}

	public void request(String opcode, Object protocol, ResponseHandler handler) {
		this.request(this.remoteServerType, this.remoteServerID, opcode, protocol, handler);
	}

	public void notifyMessage(TerminalType serverType, long serverid, String opcode, Object protocol) {
		// System.out.println("Go To SererSesion
		// MessageType.Request"+serverType);
		// System.out.println("Go To SererSesion serverid"+serverid);
		// System.out.println("Go To SererSesion opcode"+opcode);
		// System.out.println("Go To SererSesion protocol"+protocol.toString());

		this.sendRequest(MessageType.Request, serverType, serverid, opcode, (short) -1, protocol);
	}

	public void notifyMessage(String opcode, Object protocol) {

		this.notifyMessage(this.remoteServerType, this.remoteServerID, opcode, protocol);
	}

	public ServerSocketRequest popRequest(String opcode, short sequence) {
		return this.getRequestMgr(opcode).popRequest(sequence);
	}

	public void checkTimeoutRequest() {
		for (ServerSocketRequestMgr requestMgr : new ArrayList<>(this.requestMgrs.values())) {
			requestMgr.checkTimeoutRequest();
		}
	}

	public void sendRequest(MessageType messageType, TerminalType desctype, long descId, String opcode, short sequence, Object proto) {
		MessageHeader header = new MessageHeader();
		header.messageType = messageType;
		header.srcType = this.localServerType.value();
		header.srcId = this.localServerid;
		header.descType = (byte) desctype.ordinal();
		header.descId = descId;
		header.event = opcode;
		header.sequence = sequence;
		this.sendPacket(header, proto);
	}

	public void sendResponse(MessageHeader srcHeader, String body) {
		this.sendPacket(srcHeader.genResponseHeader(), body);
	}

	public void sendResponse(MessageHeader srcHeader, Object body) {
		this.sendPacket(srcHeader.genResponseHeader(), body);
	}

	public void sendError(MessageHeader srcHeader, ErrorCode errorCode, String message) {
		this.sendError(srcHeader.genResponseHeader(errorCode.value()), errorCode.value(), message);
	}

	public void sendError(MessageHeader srcHeader, short errorCode, String message) {
		this.sendPacket(srcHeader.genResponseHeader(errorCode), message);
	}

	public void forward(MessageHeader header, Object body) {
		this.sendPacket(header, body);
	}

	public void forward(MessageHeader header, String body) {
		this.sendPacket(header, body);
	}

	private void sendPacket(MessageHeader header, Object body) {
		String gson = new Gson().toJson(body);
//		if (!(header.event.equals("CHeartBeatHandler") || header.event.equals("SPlayerHeartBeat"))) {
		CommLogD.info("response service data json：{}, Interface：{}",gson,header.event);

//		} 
			
		this.sendPacket(header, gson);
	}

	private void sendPacket(MessageHeader header, String body) {

		StringBuilder playBack = new StringBuilder(body.toString());
		if (playBack != null) {
			int maxLength = playBack.length();
			int playBackNum = (maxLength / 10000) + 1;
			this.subPlayBack(0, 0, maxLength, playBack, playBackNum, header);
		}

	}

	/**
	 * 截取 回放数据分段
	 *
	 * @param idx
	 * @param start
	 * @param maxLength
	 * @param playBack
	 */
	public void subPlayBack(int idx, int start, int maxLength, StringBuilder playBack, int playBackNum, MessageHeader header) {
		int end = 0;
		end = start + 10000;
		if (end < maxLength) {
			String msg = playBack.substring(start, end);
			this.sendPacket(header, msg, playBackNum, idx);
		} else {
			String msg = playBack.substring(start, maxLength);
			this.sendPacket(header, msg, playBackNum, idx);
			return;
		}
		idx++;
		this.subPlayBack(idx, end, maxLength, playBack, playBackNum, header);

	}

	private void sendPacket(MessageHeader header, String body, int size, int id) {
		try {
			byte[] event = header.event.getBytes("utf-8");
			byte[] bodybytes = body.getBytes("utf-8");
			if (bodybytes.length > 65535) {
				CommLogD.error("发送协议过长无法发送. srctype:{}, srcid:{}, event:{}, sequance:{}, body:{}", //
						header.srcType, header.srcId, header.event, header.sequence, body //
				);
				return;
			}

//			CommLogD.error("发送协议. srctype:{}, srcid:{}, event:{}, sequance:{}, body:{}",
//					 header.srcType, header.srcId, header.event, header.sequence, body );

			int length = 1 + 1 + 8 + 1 + 8 + 2 + event.length + 2 + 2 + 2 + bodybytes.length + 2 + 2;
			ByteBuffer buff = ByteBuffer.allocate(length);
			buff.put((byte) header.messageType.ordinal());// 长度 1
			buff.put(header.srcType);// 长度 1
			buff.putLong(header.srcId);// 长度 8
			buff.put(header.descType);// 长度 1
			buff.putLong(header.descId);// 长度 8
			// 共几包
			buff.putShort((short) size);
			// 当前第几包
			buff.putShort((short) id);

			buff.putShort((short) event.length);
			// CommLogD.error("put event.length:{} {}", event.length, event);
			buff.put(event);// event.length
			buff.putShort(header.sequence);// 长度 2
			buff.putShort(header.errcode);// 长度 2
			buff.putShort((short) bodybytes.length);
			// CommLogD.error("put bodybytes.length:{} {}", bodybytes.length,
			// bodybytes);
			//CommLogD.info("[S->C]=========== srctype:{}, srcid:{}, event:{}, sequance:{}, body:{}", header.srcType, header.srcId, header.event, header.sequence, body);// jason
			buff.put(bodybytes);// bodybytes.length
			buff.flip();
			this.session.write(buff);
		} catch (Exception e) {
			CommLogD.error("发送协议发送错误. srctype:{}, srcid:{}, event:{}, sequance:{}, body:{}", //
					header.srcType, header.srcId, header.event, header.sequence, body, //
					e);
		}
	}

}
