package com.ddm.common.server.websocket.def;

public enum MessageType {
    None, // 空白定义
    /**
     * 对request的反馈，无需回包
     */
    Response,
    /**
     * 向其他服务器请求，必定回包
     */
    Request,
    /**
     * 向其他服务器发送监控信息，无需回包
     */
    Notify,
}
