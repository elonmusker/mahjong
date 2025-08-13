package com.ddm.common.server.websocket.handler;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.def.TerminalType;
import com.ddm.common.server.websocket.server.ServerSession;

public abstract class MessageDispatcher<Session extends ServerSession> {

    protected int thisServerId;
    protected int thisServerType;

    public MessageDispatcher(TerminalType thisServerType, int thisServerId) {
        this.thisServerType = thisServerType.ordinal();
        this.thisServerId = thisServerId;
    }

    public int dispatch(final Session session, MessageHeader header, String message) {
        if (header == null) {
            CommLogD.error("[MessageHandler]解析协议头部信息时发生错误,返回头部信息为空。");
            return -1;
        }
        SyncTaskManager.task(() -> {
            try {
                // 本服直接处理
                handle(session, header, message);
//                if (thisServerId == header.descId || thisServerType == header.descType) {
//                    // 本服直接处理
//                    handle(session, header, message);
//                } else {
//                    // 非本服消息，进行转发
//                    forward(session, header, message);
//                }
                session.onReceived(header, message);
            } catch (Exception e) {
                final String handleName = this.getClass().getSimpleName() + " with [" + header.event + "]";
                CommLogD.error("exception in NetHandlerContainerAdaptor: op:{}, sub:{}, error:", header.event, handleName, e);
            }
        });
        return 0;
    }

    public abstract void handle(Session session, MessageHeader header, String body);

    public abstract void forward(Session session, MessageHeader header, String body);

    public abstract void addHandler(IBaseHandler handler);
}
