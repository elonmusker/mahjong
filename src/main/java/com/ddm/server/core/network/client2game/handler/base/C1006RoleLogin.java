package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.proto.c2s.iclass.C1006_RoleLogin;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerBase;
import com.ddm.server.core.database.zle.bo.RecommendBO;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class C1006RoleLogin extends BaseHandler {

    

    @Override
    public void handle(WebSocketRequest request, String data) throws IOException {
    	
    	final C1006_RoleLogin req = new Gson().fromJson(data, C1006_RoleLogin.class);
    	long accountID = req.accountID;
        
        ClientSession session = (ClientSession) request.getSession();
        Player player = session.getPlayer();
        long sessionAccountID = session.getAccountID();
        
        if(sessionAccountID != accountID){
        	request.error(ErrorCode.NotAllow, "角色登录失败,session绑定账号ID不同");
        	CommLogD.error("登录账号({}) != session绑定账号ID({})", accountID, sessionAccountID);
        	return;
        }
        
        if(player == null){
        	request.error(ErrorCode.NotAllow, "角色登录失败,账号未授权登录过");
        	CommLogD.error("账号({})没有login", sessionAccountID);
        	return;
        }
        
        int referer = 0;
        long familyID = 0L;
        int onelevel_agents_id = 0;
        int top_agents_id = 0;
        if (player.getPlayerBO().getFamilyID() == 10001) {
	        RecommendBO rBo=ZleBM.getBM(RecommendBO.class).findOne("accountid",accountID);
	        if (rBo != null) {
	        	CommLogD.info("C1006RoleLogin 登录角色获取 掌乐数据库数据  ============= ");
	        	referer = rBo.getReferer();
	        	familyID = rBo.getFamilyID();
	        	onelevel_agents_id = rBo.getOnelevel_agents_id();
	        	top_agents_id = rBo.getTop_agents_id();
	        	if (familyID > 10001) {
	        		try {
		            	player.getPlayerBO().setReferer(referer);
		            	player.getPlayerBO().setFamilyID(familyID);
		            	player.getPlayerBO().setOnelevel_agents_id(onelevel_agents_id);
		            	player.getPlayerBO().setTop_agents_id(top_agents_id);
		            	player.getPlayerBO().saveAll_sync();
		            	
		    			FamilyManager familyManager = FamilyManager.getInstance();
		    	    	if(!familyManager.joinFamily(player.getPid(), rBo.getFamilyID())){
		    		    	CommLogD.error("C1006RoleLogin 获取掌乐后台数据  加入公会失败");
		    	    	}
	        		} catch (Exception e) {
	                    CommLogD.error("玩家登陆时，更新数据库 出现错误 :referer{},familyID{},onelevel_agents_id{},top_agents_id{}",referer,familyID,onelevel_agents_id,top_agents_id,e.toString());
	                }

	        	} 
	        }
        }
        
        request.response(player.getFeature(PlayerBase.class).fullInfo());

    }
    

}
