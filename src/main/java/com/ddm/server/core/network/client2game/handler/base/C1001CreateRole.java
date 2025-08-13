package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.proto.c2s.iclass.C1001_CreateRole;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerBase;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.database.game.bo.RefererReceiveListBO;
import com.ddm.server.core.database.zle.bo.RecommendBO;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.google.gson.Gson;

import java.io.IOException;

public class C1001CreateRole extends BaseHandler {
	//默认工会ID
	public static final long DefaultFamilyID = 10001L;


    @Override
    public void handle(WebSocketRequest request, String message) throws IOException {
    	    	
        final C1001_CreateRole req = new Gson().fromJson(message, C1001_CreateRole.class);
        
        String nickName = req.nickName;
        long accountID = req.accountID;
        String headImageUrl = req.headImageUrl;
        int sex = req.sex;
        
        ClientSession session = (ClientSession) request.getSession();
        
        long sessionAccountID = session.getAccountID();
        if(sessionAccountID != accountID){
        	request.error(ErrorCode.ErrorSysMsg, "创建角色失败,绑定的accountID不同");
        	return;
        }
        int serverID = session.getPlayerSid();
        
        PlayerMgr playerMgr = PlayerMgr.getInstance();
        
        ClientSession waitSession = playerMgr.getWaitCreateSessionByAccountID(accountID);
        if(waitSession != session){
        	request.error(ErrorCode.ErrorSysMsg, "创建角色失败,缓存的session错误");
        	return;
        }
        playerMgr.deleteWaitCreateAccountID(accountID);
        
        // 是否存在
        if (playerMgr.havePlayerByAccountID(accountID)) {
            request.error(ErrorCode.ErrorSysMsg, "账号已经创建过角色了,不能重复创建角色");
            return;
        }
        // 0：玩家，1：游客
        int tourist = StringUtils.isNotStrNull(nickName) && StringUtils.isNotStrNull(headImageUrl) ? 0:1;
        //如果传空,默认取名字
        if(nickName.length() == 0){
        	nickName = "游客_" + accountID;
        }
        
        //如果名字被使用了添加账号ID后缀
        if(playerMgr.havePlayerByName(nickName)){
        	nickName = nickName + "_" + accountID;     
        	//如果依然被使用,则返回提示
        	if(playerMgr.havePlayerByName(nickName)){
        		request.error(ErrorCode.ErrorSysMsg, "CreatRole_FindName");
        		return;
        	}
        }
        
        int referer = 0;
        long familyID = DefaultFamilyID;
        int onelevel_agents_id = 0;
        int top_agents_id = 0;
        int real_referer = 0;
        RecommendBO rBo=ZleBM.getBM(RecommendBO.class).findOne("accountid",accountID);
        if (rBo != null) {
        	referer = rBo.getReferer();
        	familyID = rBo.getFamilyID();
        	onelevel_agents_id = rBo.getOnelevel_agents_id();
        	top_agents_id = rBo.getTop_agents_id();
        	real_referer = rBo.getReal_referer();
        }
        
        familyID = familyID == 0L? DefaultFamilyID :familyID ;
        ErrorCode rslt = playerMgr.createPlayer(session, accountID, serverID, nickName, headImageUrl, sex,referer,familyID,onelevel_agents_id,top_agents_id,real_referer,tourist);
        if (rslt != ErrorCode.Success) {
            request.error(rslt, "创建角色失败, 详细错误信息看服务端控制台or游戏服日志");
            return;
        }
        
        if(rBo != null) {
			FamilyManager familyManager = FamilyManager.getInstance();
	    	if(!familyManager.joinFamily(session.getPlayer().getPid(), rBo.getFamilyID())){
		    	CommLogD.error("C1001CreateRole 获取掌乐后台数据  加入公会失败");
	    	} else {
	    		if (familyID != DefaultFamilyID) {
	    			session.getPlayer().getFeature(PlayerFamily.class).roomCardReward();
	    		}
	    	}
	    	
	    	
	    } else {
	    	if (!Config.DE_DEBUG()) { 
//            WorldBO worldBO = WorldInfoManager.getInstance().getWorldBO();
				FamilyManager familyManager = FamilyManager.getInstance();
		    	if(!familyManager.joinFamily(session.getPlayer().getPid(), DefaultFamilyID)){
			    	CommLogD.error("加入默认公会 10001 失败");
		    	}
	    	}
	    }
        

        if (real_referer > 0)
        	receiveList(session.getPlayer().getPid(),real_referer);

        // 发送前台
        request.response(session.getPlayer().getFeature(PlayerBase.class).fullInfo());
        return;
    }
    
    private void receiveList (long pid,int refererId) {
		RefererReceiveListBO receiveList=BM.getBM(RefererReceiveListBO.class).findOne("pid",pid);
		if (null == receiveList) {
			RefererReceiveListBO receiveListBO = new RefererReceiveListBO();
			receiveListBO.setPid(pid);
			receiveListBO.setRefererId(refererId);
			receiveListBO.setCreateTime(CommTime.nowSecond());
			receiveListBO.insert_sync();
		}
    }
}
