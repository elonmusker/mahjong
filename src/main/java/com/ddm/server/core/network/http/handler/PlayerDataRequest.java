package com.ddm.server.core.network.http.handler;

import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;

/**
 * 后台获取玩家数据
 * @author Administrator
 *
 */
public class PlayerDataRequest {
    /**
     * 获取当前在线人数
     */
    @RequestMapping(uri = "/onlinePlayerSize")
    public void onlinePlayerSize(HttpRequest request, HttpResponse response) throws Exception {
    	int onlinePlayerSizeInt = PlayerMgr.getInstance().getOnlinePlayerSize();
		response.response(ZleRecharge_Result.make(true,String.valueOf(onlinePlayerSizeInt)));
    }

    
}
