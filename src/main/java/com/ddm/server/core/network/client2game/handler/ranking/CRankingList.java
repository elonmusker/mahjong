package com.ddm.server.core.network.client2game.handler.ranking;

import com.ddm.common.proto.c2s.cclass.rank.RankItem;
import com.ddm.common.proto.c2s.iclass.rank.CRanking_List;
import com.ddm.common.proto.c2s.iclass.rank.SRanking_List;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

/**
 * 排行榜列表
 * @author Huaxing
 *
 */
public class CRankingList extends BaseHandler {

	@Override
	public void handle(WebSocketRequest request, String message) throws IOException {
        final CRanking_List req = new Gson().fromJson(message, CRanking_List.class);
        if (null == req) {
        	request.error(ErrorCode.NotAllow, "null == req");
        	return;
        }
        List<RankItem> rankItems = RankMgr.getInstance().getRankingList(req.rankQueryType);
        if (null == rankItems) {
        	request.error(ErrorCode.NotAllow, "null == rankItems");
        	return;
        }
        request.response(SRanking_List.make(rankItems));
	}
}