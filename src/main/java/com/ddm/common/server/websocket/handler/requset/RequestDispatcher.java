package com.ddm.common.server.websocket.handler.requset;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.def.TerminalType;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.common.server.websocket.handler.IBaseHandler;
import com.ddm.common.server.websocket.handler.MessageDispatcher;
import com.ddm.common.server.websocket.handler.MessageHeader;
import com.ddm.common.server.websocket.server.ServerSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;


public abstract class RequestDispatcher<Session extends ServerSession> extends MessageDispatcher<Session> {
    protected final Map<String, RequestHandler> _requestHandlers;

    public RequestDispatcher(TerminalType thisServerType, int thisServerId) {
        super(thisServerType, thisServerId);
        this._requestHandlers = new HashMap<>();
    }

    public RequestDispatcher(TerminalType serverType, int serverId, Map<String, RequestHandler> requestHandlers) {
        super(serverType, serverId);
        this._requestHandlers = requestHandlers;
    }

    @Override
    public void handle(Session session, MessageHeader header, String data) {
        try {
            RequestHandler handler = _requestHandlers.get(header.event);
            if (handler == null) {
                session.sendError(header, ErrorCode.Request_NotFoundHandler, "协议[" + header.event + "]未找到处理器");
                return;
            }
            handler.handleMessage(new WebSocketRequest(session, header), data);
        } catch (WSException e) {
            CommLogD.warn("handle [0x{}] request failed, reason: {}", header.event, e.getMessage());
            session.sendError(header, e.getErrorCode(), e.getMessage());
            e.callback();
        } catch (IOException e) {
            CommLogD.error("handle [0x{}] request parse message error, detail:{}", header.event, e.getMessage(), e);
            session.sendError(header, ErrorCode.Unknown, "proto trans error");
        } catch (Throwable e) {
            CommLogD.error("handle [0x{}] request failed, reason: {}", header.event, e.getMessage(), e);
            session.sendError(header, ErrorCode.Unknown, "internal error");
        }
    }

    public void addHandler(IBaseHandler handler) {
        if (_requestHandlers.containsKey(handler.getEvent())) {
            CommLogD.error("有Handler重名:", handler.getEvent());
            System.exit(0);
        }
        _requestHandlers.put(handler.getEvent(), (RequestHandler) handler);
    }

    public RequestHandler getHandler(int opcode) {
        return _requestHandlers.get(opcode);
    }
}
