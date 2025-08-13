package com.ddm.server.core.network.http.handler;

import com.ddm.common.proto.c2s.cclass.club.Club_define.Club_MINISTER;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.core.network.http.proto.WebJava_Result;
import com.google.gson.JsonObject;


public class ClubRequest {
	
	private Object Lock = new Object();
	
    /**
     * 掌乐后台更新 俱乐部玩家信息
     */
    @RequestMapping(uri = "/updateStatus")
    public void updateStatus(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        
    	this.onUpdateStatus(response, dataJson);
    }
    

    /**
     * 掌乐后台更新 俱乐部信息
     */
    @RequestMapping(uri = "/updateClub")
    public void updateClub(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
       
    	this.onUpdateClub(response, dataJson);
    }
    
    
    /**
     * 掌乐后台更新 插入俱乐部成员信息
     */
    @RequestMapping(uri = "/insertClubMember")
    public void insertClubMember(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
       
    	this.onInsertClubMember(response, dataJson);
    }
    
    //掌乐后台更新 俱乐部玩家信息
    public void onUpdateStatus(HttpResponse response, JsonObject dataJson) throws Exception{
    	CommLogD.info("=====ClubRequest onUpdateStatus()收到回调===：{}", dataJson);
    	synchronized (Lock) {
    		long id = HttpUtils.getLong(dataJson, "id");
    		if(ClubMgr.getInstance().getClubMemberMgr().onUpdateStatus(id)){
    			response.response(WebJava_Result.make(0, "OK"));
    		}else{
    			response.response(WebJava_Result.make(4, "onUpdateStatus update error"));
    		}
		}
    }
    
    //掌乐后台更新 俱乐部信息
    public void onInsertClubMember(HttpResponse response, JsonObject dataJson) throws Exception{
    	CommLogD.info("=====ClubRequest onInsertClubMember()收到回调===：{}", dataJson);
    	synchronized (Lock) {
    		long clubID = HttpUtils.getLong(dataJson, "clubID");
    		int playerID = HttpUtils.getInt(dataJson, "playerID");
    		int status = HttpUtils.getInt(dataJson, "status");
    		int minister = Club_MINISTER.Club_MINISTER_GENERAL.value();
    		if(dataJson.has("minister")){
    			minister = HttpUtils.getInt(dataJson, "minister");
    		}
    		if(ClubMgr.getInstance().getClubMemberMgr().onInsertClubMember(clubID, playerID, status, minister)){
    			response.response(WebJava_Result.make(0, "OK"));
    		}else{
    			response.response(WebJava_Result.make(4, "onInsertClubMember update error"));
    		}
		}
    }
    
    
    //掌乐后台更新 俱乐部信息
    public void onUpdateClub(HttpResponse response, JsonObject dataJson) throws Exception{
    	CommLogD.info("=====ClubRequest onUpdateClub()收到回调===：{}", dataJson);
    	synchronized (Lock) {
    		long clubID = HttpUtils.getLong(dataJson, "clubID");
    		if(ClubMgr.getInstance().getClubListMgr().onUpdateClub(clubID)){
    			response.response(WebJava_Result.make(0, "OK"));
    		}else{
    			response.response(WebJava_Result.make(4, "onUpdateClub update error"));
    		}
		}
    }
}
