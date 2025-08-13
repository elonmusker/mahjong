package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.JsonObject;


public class EMailRequest {
	
	private Object Lock = new Object();
	
    /**
     * 掌乐后台发送邮件 通知所有人
     */
    @RequestMapping(uri = "/sendAllEMail")
    public void sendAllEMail(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	
    	CommLogD.info("sendAllEMail jsonPost = " + jsonPost);
    	
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        
    	this.onSendAllEMail(response, dataJson);
    }
    
   
    /**
     * 掌乐后台发送邮件 针对摸一个玩家
     */
    @RequestMapping(uri = "/sendEMailToPlayer")
    public void sendEMailToPlayer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	CommLogD.info("sendEMailToPlayer jsonPost = " + jsonPost);
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        
    	this.onSendEMailToPlayer(response, dataJson);
    }

    
    /**
     * 掌乐后台发送邮件 通知所有人
     */
    public void onSendAllEMail(HttpResponse response, JsonObject dataJson) throws Exception {

    	CommLogD.info("=====EMailRequest sendAllEMail()收到回调===：{}", dataJson);
    	
    	synchronized (Lock) {
    		
    		boolean isOnlinePlayer = HttpUtils.getInt(dataJson, "isOnlinePlayer")  != 0 ;
    		String title = HttpUtils.getString(dataJson, "title");
    		String msgInfo = HttpUtils.getString(dataJson, "msgInfo");
    		
    		String sender = HttpUtils.getString(dataJson, "sender");
    		int status = HttpUtils.getInt(dataJson, "status");
    		int isHaveAnyAttachment = HttpUtils.getInt(dataJson, "isHaveAnyAttachment");
    		String rewardString = HttpUtils.getString(dataJson, "rewardString");
    		
    		if(EMailMgr.getInstance().onInsertEMail(isOnlinePlayer, title, msgInfo, sender, status, isHaveAnyAttachment, rewardString)){
    			response.response(ZleRecharge_Result.make(true, "OK"));
    		}else{
    			response.response(ZleRecharge_Result.make(false, "sendAllEMail update error"));
    		}
		}
    }
    
   
    /**
     * 掌乐后台发送邮件 针对摸一个玩家
     */
    public void onSendEMailToPlayer(HttpResponse response, JsonObject dataJson) throws Exception {
    
    	CommLogD.info("=====EMailRequest sendEMailToPlayer()收到回调===：{}", dataJson);
    	
    	synchronized (Lock) {
    		
    		int playerID = HttpUtils.getInt(dataJson, "playerID");
    		String title = HttpUtils.getString(dataJson, "title");
    		String msgInfo = HttpUtils.getString(dataJson, "msgInfo");
    		String sender = HttpUtils.getString(dataJson, "sender");
    		int status = HttpUtils.getInt(dataJson, "status");
    		int isHaveAnyAttachment = HttpUtils.getInt(dataJson, "isHaveAnyAttachment");
    		String rewardString = HttpUtils.getString(dataJson, "rewardString");
    		
    		if(EMailMgr.getInstance().onInsertEMail(playerID, title, msgInfo, sender, status, isHaveAnyAttachment, rewardString)){
    			response.response(ZleRecharge_Result.make(true, "OK"));
    		}else{
    			response.response(ZleRecharge_Result.make(false, "sendEMailToPlayer update error"));
    		}
		}
    }
}
