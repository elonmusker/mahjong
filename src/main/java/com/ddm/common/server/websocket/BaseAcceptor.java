/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.websocket;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.websocket.codecfactory.WebDecoder;
import com.ddm.common.server.websocket.codecfactory.WebEncoder;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.buffer.SimpleBufferAllocator;
import org.apache.mina.core.filterchain.DefaultIoFilterChainBuilder;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.logging.LoggingFilter;
import org.apache.mina.transport.socket.SocketSessionConfig;
import org.apache.mina.transport.socket.nio.NioSocketAcceptor;

import java.net.InetSocketAddress;


/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 *
 *
 * @date 2016年1月12日
 */
public abstract class BaseAcceptor<Session extends BaseSession> {

    private String ip;
    private int port;

    protected NioSocketAcceptor acceptor;
    protected final BaseIoHandler<Session> handler;
    protected final ProtocolCodecFilter codecFilter;

    public BaseAcceptor(BaseIoHandler<Session> ioHandler) {
        this.handler = ioHandler;
        this.codecFilter = new ProtocolCodecFilter(new WebEncoder(), new WebDecoder());
    }

    public boolean startSocket(String ip, int port) {
        this.ip = ip;
        this.port = port;
        try {
            int threadCount = Runtime.getRuntime().availableProcessors() * 2;
            this.acceptor = new NioSocketAcceptor(threadCount);
            this.config();
            DefaultIoFilterChainBuilder chain = this.acceptor.getFilterChain();
            chain.addLast("logger", new LoggingFilter());
            chain.addLast("codec", this.codecFilter);
            this.acceptor.setHandler(this.handler);
            this.acceptor.bind(new InetSocketAddress(ip, port));
            CommLogD.info("Service {} listening on ip {}, port {}", this.getClass().getName(), ip, port);
            return true;
        } catch (Throwable ex) {
            CommLogD.error("Service {} on ip {}, port {}, faield!!!\n{}", this.getClass().getName(), ip, port, ex);
            System.exit(-1);
            return false;
        }
    }

    public void close() {
        this.acceptor.dispose();
        CommLogD.error("Service {} on ip {}, port {}, closed!", this.getClass().getName(), this.ip, this.port);
    }

    public boolean isOpened() {
        return this.acceptor.isActive() && !this.acceptor.isDisposing();
    }

    private void config() {
        SocketSessionConfig sessioncfg = this.acceptor.getSessionConfig();
        sessioncfg.setReceiveBufferSize(8192);
        sessioncfg.setSendBufferSize(8192 * 4);
        sessioncfg.setKeepAlive(true);
        sessioncfg.setTcpNoDelay(false);

        IoBuffer.setUseDirectBuffer(false);
        IoBuffer.setAllocator(new SimpleBufferAllocator());

        this.acceptor.setBacklog(1024);
        this.acceptor.setReuseAddress(true);
    }

    /**
     * 监听指定端口所有IP地址的通信
     *
     * @param port
     * @return
     */
    public boolean startSocket(Integer port) {
        return this.startSocket("0.0.0.0", port);
    }
}
