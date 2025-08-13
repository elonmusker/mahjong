/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.core.network.client2game;

import com.ddm.common.proto.c2s.iclass.S0110_KickOut;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.websocket.def.TerminalType;
import com.ddm.common.server.websocket.server.ServerSession;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.server.ServerConfig;
import org.apache.mina.core.session.IoSession;

/**
 * 客户端连接代理对象,用于连接账号信息和连接句柄
 *
 * @author Clark
 */
/**
 * @author Deniulor
 *
 */
public class ClientSession extends ServerSession {

    private Player player;
    private long accountID;
    private int playerSid;
    private String accessToken;
    private int encryptedkey;
    private boolean valid;
    private boolean isPrint = false;
    private String remoteAddress;
    private String wxUnionid;//微信ID
    public ClientSession(IoSession session, long sessionID) {
        super(TerminalType.GameServer, ServerConfig.ServerID(), TerminalType.Client, session, sessionID);
        this.valid = false;
        this.encryptedkey = (int) sessionID;
        remoteAddress = session.getRemoteAddress().toString();
    }

    
    
    
    public Player getPlayer() {
        return player;
    }

    public void bindPlayer(Player player) {
        this.player = player;
    }

    public void losePlayer() {
        this.player = null;
        S0110_KickOut msg = S0110_KickOut.make(2);
        this.notifyMessage("kickout", msg);
        close();
    }

    public boolean isPrint() {
        return isPrint;
    }

    public void setPrint(boolean isPrint) {
        this.isPrint = isPrint;
    }

    public void setAccessToken(String access_token) {
        this.accessToken = access_token;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public int getEncryptedkey() {
        return encryptedkey;
    }

    public void setEncryptedkey(int encryptedkey) {
        this.encryptedkey = encryptedkey;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean isValid) {
        this.valid = isValid;
    }

    public long getAccountID(){
    	return accountID;
    }
    
    public void setAccountID(long accountID){
    	this.accountID = accountID;
    }

    public int getPlayerSid() {
        return playerSid;
    }

    public void setPlayerSid(int playerSid) {
        this.playerSid = playerSid;
    }

    @Override
    public void onCreated() {
    }

    @Override
    public void onClosed() {
        // 断开链接
        if (this.player != null)
            player.loseSession();
        
    }




	public String getRemoteAddress() {
		return remoteAddress;
	}
	
	public void setRemoteAddress(String remoteAddress) {
		this.remoteAddress = remoteAddress;
	}
    
	public String getWxUnionid() {
		return wxUnionid;
	}
	public void setWxUnionid(String wxUnionid) {
		if (!StringUtils.isNotStrNull(wxUnionid))
			return;
		this.wxUnionid = wxUnionid;
	}

    
}
