/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.websocket;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Maps;
import org.apache.mina.core.service.IoHandler;
import org.apache.mina.core.service.IoServiceStatistics;
import org.apache.mina.core.session.IdleStatus;
import org.apache.mina.core.session.IoSession;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.util.Calendar;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * @date 2016年1月12日
 */
public abstract class BaseIoHandler<Session extends BaseSession> implements IoHandler {

    public static final Object SESSION_ID = new Object(); // SESSION_ID
    private static final AtomicLong _IDFactory = new AtomicLong(1);
    protected final Map<Long, Session> connections = Maps.newConcurrentHashMap();
    protected IMessageDispatcher<Session> messageDispatcher;

    public Session getSession(long sessionId) {
        Session client = connections.get(sessionId);
        return client;
    }

    public abstract Session createSession(IoSession session, long sessionID);

    public void setMessageDispatcher(IMessageDispatcher<Session> messageDispatcher) {
        this.messageDispatcher = messageDispatcher;
    }

    @Override
    public void messageSent(IoSession session, Object message) throws Exception {
        if (!(message instanceof String)) {
            return;
        }
        long sessionId = (long) session.getAttribute(SESSION_ID);
        final BaseSession client = connections.get(sessionId);
        if (client == null) {
            return;
        }
        SyncTaskManager.task(() -> client.onSent((String) message));
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        long sessionId = (long) session.getAttribute(SESSION_ID);
        if (messageDispatcher == null) {
            CommLogD.error("协议派发器未初始化");
            return;
        }
        Session client = connections.get(sessionId);
        if (client == null) {
            return;
        }

        if (message instanceof String) {
            session.write(this.getSecWebSocketAccept((String) message));
        } else if (message instanceof ByteBuffer) {
            messageDispatcher.handleRawMessage(client, (ByteBuffer) message);
        }
    }

    public String getSecWebSocketAccept(String msg) throws UnsupportedEncodingException {
        String secKey = getSecWebSocketKey(msg);

        secKey += "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(secKey.getBytes("iso-8859-1"), 0, secKey.length());
            byte[] sha1Hash = md.digest();
            secKey = new String(org.apache.mina.util.Base64.encodeBase64(sha1Hash));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "HTTP/1.1 101 Switching Protocols\r\n" // 头
                + "Upgrade: websocket\r\n" // upgrade
                + "Connection: Upgrade\r\n" // connect
                + "Sec-WebSocket-Accept: " + secKey + "\r\n\r\n";
    }

    private String getSecWebSocketKey(String req) {
        Pattern p = Pattern.compile("^(Sec-WebSocket-Key:).+", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
        Matcher m = p.matcher(req);
        if (m.find()) {
            String foundstring = m.group();
            return foundstring.split(":")[1].trim();
        } else {
            return null;
        }
    }

    @Override
    public void sessionIdle(IoSession session, IdleStatus status) throws Exception {
        StringBuilder s = new StringBuilder();
        s.append(Calendar.getInstance().getTime().toString());
        s.append(":\n session status:\n");
        IoServiceStatistics stat = session.getService().getStatistics();
        s.append("Read Bytes:").append(stat.getReadBytesThroughput()).append("B/S\n");
        s.append("Write Bytes:").append(stat.getWrittenBytesThroughput()).append("B/S\n");
        s.append("Read Message:").append(stat.getReadMessagesThroughput()).append("pkt/S\n");
        s.append("Write Message:").append(stat.getWrittenMessagesThroughput()).append("pkt/S\n");
        CommLogD.info(s.toString());
    }

    @Override
    public void sessionCreated(IoSession session) throws Exception {
        if (session.getRemoteAddress() == null) {
            CommLogD.error("session {} created, but no remote address!", session.getRemoteAddress());
            return;
        }
        long sessionId = _IDFactory.incrementAndGet();
        session.setAttribute(SESSION_ID, sessionId);
        final Session client = createSession(session, sessionId);
        connections.put(sessionId, client);
        if (client != null) {
            SyncTaskManager.task(() -> {
                if (client != null) {
                    client.onCreated();
                }
            });
        }
        CommLogD.debug("create session:{}, id:{}!!!", client.getClass().getName(), sessionId);
    }

    @Override
    public void sessionOpened(IoSession session) throws Exception {
        CommLogD.debug("session {} opened at {}", SESSION_ID, CommTime.nowSecond());
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        long sessionId = (long) session.getAttribute(SESSION_ID);
        final BaseSession client = connections.remove(sessionId);
        if (client == null) {
            CommLogD.error("close session:{}, id:{}!!!", session.getClass().getName(), sessionId);
            return;
        }
        CommLogD.debug("close client:{}, id:{}!!!", client.getClass().getName(), sessionId);
        SyncTaskManager.task(() -> client.onClosed());
    }

    @Override
    public void exceptionCaught(IoSession session, final Throwable cause) throws Exception {
        session.close(true);
        CommLogD.info("client exceptionCaughted closed sessionid:{}", session.getAttribute(SESSION_ID));
    }

    public void inputClosed(IoSession session) throws Exception {
        session.close(true);
        CommLogD.info("client inputClosed sessionid:{}", session.getAttribute(SESSION_ID));
    }
}
