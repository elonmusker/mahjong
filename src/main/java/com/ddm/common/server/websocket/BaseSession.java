/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.websocket;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.MessageHeader;
import org.apache.mina.core.session.IoSession;

import java.net.SocketAddress;


/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public abstract class BaseSession {

    protected IoSession session;
    protected long sessionID;
    protected String _remoteIP = "";
    protected int _remotePort;
    private PkgCacheMgr pkgCacheMgr = new PkgCacheMgr();

    public BaseSession(IoSession session, long sessionID) {
        this.session = session;
        this.sessionID = sessionID;
        CommLogD.info("create session id:{} from ip:{}", getSessionId(), remoteIP());
    }

    public void close() {
        CommLogD.info("close session id:{} from ip:{}", getSessionId(), remoteIP());
        session.close(true);
    }

    public long getSessionId() {
        return sessionID;
    }

    public PkgCacheMgr getPkgCacheMgr() {
        return pkgCacheMgr;
    }

    public SocketAddress remoteAddress() {
        return session.getRemoteAddress();
    }

    public SocketAddress localAddress() {
        return session.getLocalAddress();
    }

    public boolean isConnected() {
        return session.isConnected() && !session.isClosing();
    }

    public String remoteIP() {
        try {
            if (this._remoteIP == null || this._remoteIP.isEmpty()) {
                String remoteIp = remoteAddress().toString().replaceFirst("/", "");
                int indexOfFound = remoteIp.indexOf(':');
                remoteIp = remoteIp.substring(0, indexOfFound);
                this._remoteIP = remoteIp;
            }
            return this._remoteIP;
        } catch (Throwable e) {
            CommLogD.error("{} - remoteIP:() session not connected!", CommTime.getStringMS());
            return "";
        }
    }

    public int remotePort() {
        try {
            if (this._remotePort == 0) {
                String remoteAddr = remoteAddress().toString().replaceFirst("/", "");
                int indexOfFound = remoteAddr.indexOf(':');
                if (indexOfFound >= 0) {
                    String strPort = remoteAddr.substring(indexOfFound + 1, remoteAddr.length());
                    this._remotePort = Integer.parseInt(strPort);
                }
            }
            return this._remotePort;
        } catch (Throwable e) {
            CommLogD.error("remotePort:() session not connected!");
            return 0;
        }
    }

    public void onSent(String message) {
        CommLogD.debug("session {} sent {} chars, webaccept:{}", this.hashCode(), message.length(), message);
    }

    public void onReceived(MessageHeader header, String message) {
        CommLogD.debug("session {} received ({}), {} bytes", this.hashCode(), header.event, message.length());
    }

    public abstract void onCreated();

    public abstract void onClosed();

}
