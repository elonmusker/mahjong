package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.gameconfig.GameConfigMgr;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.Gson;
import com.google.gson.JsonObject;


public class GameRequst {
    // json转换类
    public Gson gson = new Gson();
    


        
    
    /**
     * 设置游戏配置
     * 更新游戏配置
     * @param request
     * @param response
     * @throws Exception
     */
    @RequestMapping(uri = "/gameConfig")
    public void gameConfig(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
        int roomCard = HttpUtils.getInt(dataJson, "roomCard");
        int minTime = HttpUtils.getInt(dataJson, "minTime");
        
        if (minTime <= 0 || roomCard <= 0) {
            response.response(ZleRecharge_Result.make(false,"房卡 设置 : "+roomCard+",时间 设置 : "+minTime));
            return;
        }
        GameConfigMgr.getInstance().getGameConfig().setRoomCard(roomCard);
        GameConfigMgr.getInstance().getGameConfig().setRoomTime(minTime);
        GameConfigMgr.getInstance().getGameConfig().saveAll();
        response.response(ZleRecharge_Result.make(true,"success"));
    }

    
}
