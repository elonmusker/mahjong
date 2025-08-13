/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.core.network.client2game;

import com.ddm.common.server.websocket.BaseAcceptor;
import com.ddm.common.server.websocket.BaseIoHandler;
import org.apache.mina.core.session.IoSession;

public class ClientAcceptor extends BaseAcceptor<ClientSession> {

    public static class ClientAcceptorIoHandler extends BaseIoHandler<ClientSession> {

        @Override
        public ClientSession createSession(IoSession session, long sessionID) {
            return new ClientSession(session, sessionID);
        }
    }

    private static ClientAcceptor _instance = new ClientAcceptor();

    public static final ClientAcceptor getInstance() {
        return _instance;
    }

    public ClientAcceptor() {
        super(new ClientAcceptorIoHandler());
        ClientHandlerDispatcher dispatcher = new ClientHandlerDispatcher();
        dispatcher.init();
        this.handler.setMessageDispatcher(dispatcher);
    }
}
