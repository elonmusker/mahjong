package com.ddm.server.core.network.http.handler;


import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.family.FamilyManager;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.JsonObject;

public class FamilyRequest {
	
//	@RequestMapping(uri = "/family/createFamilyByList")
//	public void createFamilyByList(HttpRequest request, HttpResponse response) throws Exception {
//		
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		
//		List<Long> familyIDList = HttpUtils.getLongList(postParam, "familyIDList");
//		int proxyID = HttpUtils.getInt(postParam, "proxyID");
//		
//		boolean result = FamilyManager.getInstance().createFamilyByList(familyIDList, proxyID);
//		
//		int code = 4;
//		String msg = "创建工会失败";
//		if(result){
//			code = 0;
//			msg = "创建工会成功";
//		}
//
//		response.response(WebJava_Result.make(code, msg));
//	}
//	
//	
//	@RequestMapping(uri = "/family/createFamily")
//	public void createFamily(HttpRequest request, HttpResponse response) throws Exception {
//		
//		int code = 4;
//		String msg = "创建工会失败";
//
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		String familyName = HttpUtils.getString(postParam, "familyName");
//		int proxyID = HttpUtils.getInt(postParam, "proxyID");
//		
//		FamilyManager familyManager = FamilyManager.getInstance();
//		
//		if(familyManager.haveFamily(familyID)){
//			msg = "工会ID已经被使用:" + familyID;
//			response.response(WebJava_Result.make(code, msg));
//			return;
//		}
//		
//		if(familyManager.haveFamily(familyName)){
//			msg = "工会名字已经存在:" + familyName;
//			response.response(WebJava_Result.make(code, msg));
//			return;
//		}
//		
//
//		Family family = familyManager.createFamily(familyID, familyName, proxyID);
//		if (family != null) {
//			code = 0;
//			msg = "创建工会成功";
//		}
//		else{
//			code = 4;
//			msg = "创建工会失败";
//		}
//		
//		response.response(WebJava_Result.make(code, msg));
//	}
//
//	@RequestMapping(uri = "/family/changFamilyName")
//	public void changFamilyName(HttpRequest request, HttpResponse response) throws Exception {
//		
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		
//		String name = HttpUtils.getString(postParam, "name");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//		String resultString = FamilyManager.getInstance().changeFamilyName(familyID, name);
//		
//		response.response(resultString);
//	}
//	
//	@RequestMapping(uri = "/family/setOwnerPid")
//	public void setOwnerPid(HttpRequest request, HttpResponse response) throws Exception {
//		
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		
//		long playerID = HttpUtils.getLong(postParam, "pid");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//		String resultString = FamilyManager.getInstance().setOwnerPid(familyID, playerID);
//		
//		response.response(resultString);
//	}
//
//	@RequestMapping(uri = "/family/addVicePid")
//	public void addVicePid(HttpRequest request, HttpResponse response) throws Exception {
//		
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		long playerID = HttpUtils.getLong(postParam, "pid");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//		String resultString = FamilyManager.getInstance().addVicePid(familyID, playerID);
//		response.response(resultString);
//	}
//	
//	@RequestMapping(uri = "/family/delVicePid")
//	public void delVicePid(HttpRequest request, HttpResponse response) throws Exception {
//
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		long playerID = HttpUtils.getLong(postParam, "pid");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//		String resultString = FamilyManager.getInstance().delVicePid(familyID, playerID);
//		response.response(resultString);
//	}
//
//	@RequestMapping(uri = "/family/setState")
//	public void setState(HttpRequest request, HttpResponse response) throws Exception {
//		int code = 4;
//		String msg = "设置工会状态失败";
//
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		int state = HttpUtils.getInt(postParam, "state");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//
//		Family family = FamilyManager.getInstance().getFamily(familyID);
//		if (family != null) {
//			code = 0;
//			msg = "修改工会状态成功";
//			family.getFamilyBO().setState(state);
//			//TODO:通过工会所有玩家?
//		}
//		else{
//			msg = "工会不存在:" + familyID;
//		}
//
//		response.response(WebJava_Result.make(code, msg));
//	}
//	
//	@RequestMapping(uri = "/family/leaveFamily")
//	public void leaveFamily(HttpRequest request, HttpResponse response) throws Exception {
//		int code = 4;
//		String msg = "退出工会状态失败";
//
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		long playerID = HttpUtils.getLong(postParam, "pid");
//
//		boolean result = FamilyManager.getInstance().leaveFamily(playerID);
//		if (result) {
//			code = 0;
//			msg = "退出工会成功";
//		}
//
//		response.response(WebJava_Result.make(code, msg));
//	}
//	
//	@RequestMapping(uri = "/family/joinFamily")
//	public void joinFamily(HttpRequest request, HttpResponse response) throws Exception {
//		int code = 4;
//		String msg = "加入工会失败";
//
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		long playerID = HttpUtils.getLong(postParam, "pid");
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//
//		boolean result = FamilyManager.getInstance().joinFamily(playerID, familyID);
//		if (result) {
//			code = 0;
//			msg = "加入工会成功";
//		}
//
//		response.response(WebJava_Result.make(code, msg));
//	}
//	
//
//	@RequestMapping(uri = "/family/setDefaultFamilyID")
//	public void setDefaultFamilyID(HttpRequest request, HttpResponse response) throws Exception {
//		
//		JsonObject postParam = HttpUtils.abstractGMParams(request.getRequestBody());
//		long familyID = HttpUtils.getLong(postParam, "familyID");
//		
//		WorldInfoManager.getInstance().setDefaultFamilyID(familyID);
//		
//		response.response(WebJava_Result.make(0, "设置默认工会ID成功"));
//	}
	
	
    /**
     * 2017/10/12 新增不要进行改动
     * 掌乐后台更新工会信息
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/updateFamily")
    public void updateFamily(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        // 用户Id
        String familyID = HttpUtils.getString(dataJson, "familyID");
        
    
		boolean result = FamilyManager.getInstance().checkAddFamily(TypeUtils.StringTypeLong(familyID));
		if (!result) {
			response.response(ZleRecharge_Result.make(false,"该工会信息错误:"+familyID));
			return;
		}
		response.response(ZleRecharge_Result.make(true,"success"));
    }
    

}
