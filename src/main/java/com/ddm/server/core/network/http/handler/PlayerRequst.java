package com.ddm.server.core.network.http.handler;

import BaseTask.SyncTask.SyncTaskManager;
import com.alibaba.fastjson.JSON;
import com.ddm.common.proto.c2s.cclass.RedBagInfo;
import com.ddm.common.proto.c2s.cclass.RedBagResultInfo;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.utils.secure.MD5;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerGM;
import com.ddm.server.business.player.feature.PlayerRedBag;
import com.ddm.server.core.database.game.bo.RedBagRecordBO;
import com.ddm.server.core.network.http.proto.RedBag_Result;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class PlayerRequst {
    // json转换类
    public Gson gson = new Gson();
	private Object Lock = new Object();
	
    @RequestMapping(uri = "/playerRedBagInfos")
    public void playerRedBagInfos(HttpRequest request, HttpResponse response) throws Exception {
//    	String jsonPost = StringUtils.getString(request.getRequestBody());
//    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
    	synchronized (Lock) {
    		// 获取用户Uid 参数
	        String uid = request.getParam("uid");
	        String sign = request.getParam("sign");
	        // 检查 uid 是否存在
	        if (!StringUtils.isNotStrNull(uid)) {
	        	response.response(RedBag_Result.make(205, "uid == null"));
	        	return;
	        }
	        if(!StringUtils.isNotStrNull(sign)) {
	        	response.response(RedBag_Result.make(205, "sign == null"));
	        	return;
	        }
			
	        String md5Str = MD5.md5("uid="+uid+ "&key=" +HttpUtils.ZLE_KEY_RECHARGE).toUpperCase();
	        if (!md5Str.equals(sign)) {
	        	response.response(RedBag_Result.make(205, "md5 error"));
	        	return;
	        }
	        
            SyncTaskManager.task(() -> {
                try{
        	        // 查询用户的红包记录
        	        List<RedBagRecordBO> rBagRecordBOs = getRedBagList(response,uid,0);
        	        if (null == rBagRecordBOs || rBagRecordBOs.size() <= 0) {
        	        	return;
        	        }
        	        ArrayList<RedBagInfo> redBagInfos = new ArrayList<>();
        	        RedBagInfo redBagInfo = null;
        	        for (RedBagRecordBO rBo : rBagRecordBOs) {
        	        	// 检查 红包记录是否存在
        	        	if (null == rBo)
        	        		continue;
        	        	redBagInfo = new RedBagInfo();
        	        	redBagInfo.setActName(rBo.getact_name());
        	        	redBagInfo.setSendName(rBo.getsend_name());
        	        	redBagInfo.setTotalAmount(rBo.getMoney());
        	        	redBagInfo.setWishing(rBo.getWishing());
        	        	redBagInfo.setWxUnionid(uid);
        	        	redBagInfo.setSignId(MD5.md5(String.valueOf(rBo.getId())));
        	        	redBagInfo.setMchBillno(String.valueOf(rBo.getorder_number()));
        	        	redBagInfos.add(redBagInfo);
        	        	rBo.setState(1);
        	        	rBo.setupdate_time(CommTime.nowSecond());
        	        	rBo.saveAll_sync();
        	        }
        			// 如果玩家可领取红包数量 > 0
        	        if (redBagInfos.size() > 0 ) {
        	            response.response(RedBag_Result.make(200, redBagInfos));
        	        } else {
        	        	response.response(RedBag_Result.make(204, "redBagInfos.size() <= 0 "));
        	        }

                }catch (Exception e) {
                	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                    response.response(RedBag_Result.make(204, "error"));
				}
                
            });
	        

    	}
    }
        
    
    /**
     * 检查玩家红包
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/checkPlayerRedBag")
    public void checkPlayerRedBag(HttpRequest request, HttpResponse response) throws Exception {
    	String uid = request.getParam("wxUnionid");
    	String redBagInfoList = request.getParam("redBagInfoList");
        String sign = request.getParam("sign");
    	
        if (!StringUtils.isNotStrNull(uid)) {
    		response.response(RedBag_Result.make(205, "uid == null"));
    	}
    	if (!StringUtils.isNotStrNull(redBagInfoList)) {
    		response.response(RedBag_Result.make(205, "redBagInfoList == null"));
    	}
    	if (!StringUtils.isNotStrNull(sign)) {
    		response.response(RedBag_Result.make(205, "sign == null"));
    	}
    	
        String md5s = MD5.md5("redBagInfoList="+URLDecoder.decode(redBagInfoList, "UTF-8")+"&wxUnionid="+uid+"&key=" +HttpUtils.ZLE_KEY_RECHARGE).toUpperCase();
        if (!md5s.equals(sign)) {
    		response.response(RedBag_Result.make(205, "md5 error"));
        	return;
        }

    	
    	List<RedBagResultInfo> cBagInfo = JSON.parseArray(redBagInfoList,RedBagResultInfo.class);
    	if (null == cBagInfo) {
    		response.response(RedBag_Result.make(205, "null == cBagInfo"));
    	}

    	if (cBagInfo== null || cBagInfo.size()<=0) {
    		response.response(RedBag_Result.make(205, "cBagInfo.getRedBagInfoList() == null || cBagInfo.getRedBagInfoList().size()<=0"));
    	}
    	
    	synchronized (Lock) {	    	
            SyncTaskManager.task(() -> {
                try{
        	        // 查询用户的红包记录
        	        List<RedBagRecordBO> rBagRecordBOs = getRedBagList(response,uid,1);
        	        if (null == rBagRecordBOs || rBagRecordBOs.size() <= 0) {
        	        	return;
        	        }
        	
        	    	RedBagResultInfo rbIf = null;
        	    	RedBagRecordBO rBo = null;
        	    	String md5Str ="";
        	    	for (Iterator<RedBagResultInfo> redBResIt=cBagInfo.iterator();redBResIt.hasNext();) {
        	    		rbIf = redBResIt.next();
        	    		if (null == rbIf)
        	    			continue;
        	        	for (Iterator<RedBagRecordBO> redBRecIt=rBagRecordBOs.iterator();redBRecIt.hasNext();) {
        	        		rBo = redBRecIt.next();
        	        		if (null == rBo)
        	        			continue;
        	        		md5Str = MD5.md5(String.valueOf(rBo.getId()));
        	        		if (rbIf.getId().equals(md5Str)) {
        	        			if (rbIf.isIssucees()) {
        	        				rBo.setState(2);
        	        			} else {
        	        				rBo.setState(0);
        	        			}
                	        	rBo.setupdate_time(CommTime.nowSecond());
                	        	rBo.saveAll_sync();
        	        			redBRecIt.remove();
        	        			redBResIt.remove();
        	        		}
        	        	}
        	    	}
        	    	response.response(RedBag_Result.make(200, "success"));
                }catch (Exception e) {
                	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                    response.response(RedBag_Result.make(204, "error"));
				}
                
            });

	    	
    	}
    }
    
    /**
     * 获取 红包记录
     * @param response
     * @param uid
     * @return
     */
    private List<RedBagRecordBO> getRedBagList(HttpResponse response,String uid,int state) {
    	// 通过UID获取玩家信息
    	Player player = PlayerMgr.getInstance().uidGetPlayer(uid);
        if (null == player) {
        	response.response(RedBag_Result.make(202, "player not uid"));
        	return null;
        }
        // 查询用户的红包记录
        List<RedBagRecordBO> rBagRecordBOs = player.getFeature(PlayerRedBag.class).getGroupingBy(state);
        // 查询指定状态的红包记录
        if (null == rBagRecordBOs || rBagRecordBOs.size() <= 0) {
        	// 无指定状态的红包记录
        	response.response(RedBag_Result.make(203, "player not RedBagRecordBO"));
        	return null;
        }
        return rBagRecordBOs;
    }
    
    
    
    
    /**
     * 2017/9/11 新增不要进行改动
     * 掌乐后台更新用户信息
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/updatePlayer")
    public void updatePlayer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        // 用户Id
        String updatePidStr = HttpUtils.getString(dataJson, "updatePid");
 
        long playerId = StringUtils.getPid(updatePidStr);
        // 用户信息
        Player player = PlayerMgr.getInstance().getPlayer(playerId);
        if (player == null) {
            response.response(ZleRecharge_Result.make(false,"找不到该玩家:"+playerId));
            return;
        }
        if (PlayerMgr.getInstance().updatePlayer(playerId)) {  
            // 返回PHP
            response.response(ZleRecharge_Result.make(true,"success"));
        } else {
            response.response(ZleRecharge_Result.make(false,"更新玩家失败:"+playerId));
            return;
        }
    }

    
    
    /**
     * 
     * 更新 微信ID
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/wxUnionidPlayer")
    public void unionidPlayer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        // 用户Id
        String wxUnionId = HttpUtils.getString(dataJson, "wxUnionId");
        String pidStr = HttpUtils.getString(dataJson, "pidStr");
        if (!StringUtils.isNotStrNull(wxUnionId)) {
        	response.response(ZleRecharge_Result.make(false,"wxUnionId not null"));
        	return;
        }
        if (!StringUtils.isNotStrNull(pidStr)) {
        	response.response(ZleRecharge_Result.make(false,"pidStr not null"));
        	return;
        }
        long playerId = StringUtils.getPid(pidStr);
        // 用户信息
        Player player = PlayerMgr.getInstance().getPlayer(playerId);
        if (player == null) {
            response.response(ZleRecharge_Result.make(false,"找不到该玩家:"+playerId));
            return;
        }
        player.saveWx_unionid(wxUnionId);
        response.response(ZleRecharge_Result.make(true,"success"));
        }

    
    /**
     * 玩家停机维护的测试权限
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/gmLevelPlayer")
    public void gmLevelPlayer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        // 用户Id
    	String pidStr = HttpUtils.getString(dataJson, "pid");
    	int type = HttpUtils.getInt(dataJson, "type");//改为传值
    	long pid = StringUtils.getPid(pidStr);
        // 用户信息
        Player player = PlayerMgr.getInstance().getPlayer(pid);
        if (player == null) {
            response.response(ZleRecharge_Result.make(false,"找不到该玩家:"+pid));
            return;
        }
        if (type >= 0) {
        	player.getPlayerBO().saveGmLevel(type);
        } else {
           response.response(ZleRecharge_Result.make(false,"玩家权限失败:"+pid));
           return;
        }
        response.response(ZleRecharge_Result.make(true,"success"));
    }

    /**
     * 玩家踢出并解散玩家房间
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/kickPlayer")
    public void kickPlayer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        // 用户Id
    	String pidStr = HttpUtils.getString(dataJson, "pid");
    	long pid = StringUtils.getPid(pidStr);

        // 用户信息
        Player player = PlayerMgr.getInstance().getPlayer(pid);
        if (player == null) {
            response.response(ZleRecharge_Result.make(false,"找不到该玩家:"+pid));
            return;
        }
        player.getFeature(PlayerGM.class).gmKickPlayer();
        response.response(ZleRecharge_Result.make(true,"success"));
    }

    
}
