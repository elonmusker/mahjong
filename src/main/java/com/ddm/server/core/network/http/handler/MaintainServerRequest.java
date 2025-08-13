package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.GM.MaintainServerMgr;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.JsonObject;

public class MaintainServerRequest {
    /**
     * 维护服务器
     */
    @RequestMapping(uri = "/maintainServer")
    public void maintainServer(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
    	
    	int maintainServerInt = HttpUtils.getInt(dataJson, "type");
    	boolean result = false;
    	if (maintainServerInt == 1) {
    		MaintainServerMgr.getInstance().checkRestartServerTime();
    		result = true;
    	} else if (maintainServerInt == 2) {
    		MaintainServerMgr.getInstance().completeServer();
    		result = true;
    	}
		if (!result) {
			response.response(ZleRecharge_Result.make(false,"维护服务器 类型:"+maintainServerInt));
			return;
		}
		response.response(ZleRecharge_Result.make(true,"success"));
    	
    	
    }

}
