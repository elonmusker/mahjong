package com.ddm.server.core.network.client2game.handler.base;

import com.ddm.common.proto.c2s.iclass.C1004_Login;
import com.ddm.common.proto.c2s.iclass.S1004_Login;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.http.client.HttpAsyncClient;
import com.ddm.common.server.http.client.IResponseHandler;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.world.WorldInfoManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.WorldBO;
import com.ddm.server.core.database.zle.bo.RecommendBO;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.network.client2game.handler.BaseHandler;
import com.ddm.server.core.server.DynamicConfig;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HTTP;

import java.io.IOException;

public class C1004Login extends BaseHandler {

	@Override
	public void handle(WebSocketRequest request, String data) throws IOException {
		final C1004_Login req = new Gson().fromJson(data, C1004_Login.class);
		long accountID = req.accountID;
		String token = req.token;
		String version = req.version;
		if (!version.equalsIgnoreCase("1.0.1")) {
			request.error(ErrorCode.KickOut_ClientVersion, String.format("版本号错误(%s)!=(1.0.1)", version));
			return;
		}

		//

		// 人数限制
		int onlineCount = PlayerMgr.getInstance().getOnlinePlayers().size();
		if (onlineCount >= DynamicConfig.get("OnlineLimit", 20000)) {
			request.error(ErrorCode.ErrorSysMsg, "World_MaxOnLine");
			return;
		}
		// 服务器判断
		int serverID = req.serverID;
		// 先注释后续开启判断
		// if (!ServerConfig.SERVER_MIDList().contains(serverID)) {
		// request.error(ErrorCode.InvalidParam, "服务器列表:" +
		// ServerConfig.SERVER_MIDList() + ",您选择的是:" + serverID);
		// return;
		// }

		String url = System.getProperty("AccounterServerUrl");
		// String sign = MD5.md5(param + "&secret_key=" +
		// ServerConfig.AAY_SecretKey());
		url = url + "?Sign=DDCat&ServerName=JavaServer";

		// ClientSession session = (ClientSession) request.getSession();
		// session.setAccessToken(token);

		StringEntity stringEntity = null;
		try {

			JsonObject json = new JsonObject();
			json.addProperty("_Head", "java.0x000D.account");
			json.addProperty("AccountID", accountID);
			json.addProperty("Token", token);
			json.addProperty("ServerID", serverID);

			stringEntity = new StringEntity(json.toString(), "UTF-8");
			stringEntity.setContentEncoding(new BasicHeader(HTTP.CONTENT_TYPE, "application/json"));

		} catch (Exception e) {
			CommLogD.error("请求[{}]封装post参数失败:{}", url, e.toString());
		}

		if (stringEntity == null) {
			request.error(ErrorCode.KickOut_AccountAuthorizationFail, "");
			return;
		}
		HttpPost httpPost = new HttpPost(url);
		httpPost.addHeader("Content-Type", "application/json;charset=utf-8");
		httpPost.setEntity(stringEntity);

		// 通知系统
		HttpAsyncClient.startHttpPost(httpPost, new IResponseHandler() {

			@Override
			public void compeleted(String response) {
				login(request, response, req);

			}

			@Override
			public void failed(Exception exception) {
				String url = System.getProperty("AccounterServerUrl");
				CommLogD.error("url:{} 通知回包失败：{}", url, exception.toString());
				login(request, "{\"Code\":4}", req);
			}
		});

	}

	private void login(WebSocketRequest request, String resultString, C1004_Login req) {
		String url = System.getProperty("AccounterServerUrl");

		try {
			JsonObject resJson = new JsonParser().parse(resultString).getAsJsonObject();

			int code = resJson.get("Code").getAsInt();
			if (code != 0) {
				request.error(ErrorCode.KickOut_AccountAuthorizationFail, "");
				return;
			}

			long accountID = resJson.get("AccountID").getAsLong();
			int serverID = resJson.get("ServerID").getAsInt();

			ClientSession session = (ClientSession) request.getSession();
			session.setValid(true);
			session.setAccountID(accountID);
			session.setPlayerSid(serverID);
			session.setWxUnionid(req.unionid);
			PlayerMgr playerMgr = PlayerMgr.getInstance();

			byte isNeedCreateRole = 0;
			// 如果已经存在player实例
			if (playerMgr.havePlayerByAccountID(accountID)) {
				Player player = playerMgr.getPlayerByAccountID(accountID);
				if (player.isBanned()) {
					request.error(ErrorCode.ErrorSysMsg, "Role_Banned");
					return;
				}
				// 连接账号玩家
				playerMgr.connectPlayer(session, player);
				isNeedCreateRole = 0;

				player.updateHeadImageUrl(req.headImageUrl, req.nickName);
			}
			// 是新建账号登录
			else {
				isNeedCreateRole = 1;
				playerMgr.addWaitCreateAccountID(accountID, session);
			}

			getZleDB("wx_" + req.unionid, accountID);

			WorldBO worldBO = WorldInfoManager.getInstance().getWorldBO();

			S1004_Login resultInfo = new S1004_Login();
			resultInfo.time = CommTime.nowMS();
			resultInfo.timeZone = CommTime.timezone().getRawOffset();
			resultInfo.startServerTime = worldBO.getFirstStartTime();
			resultInfo.defaultFamilyID = worldBO.getDefaultFamilyID();
			resultInfo.isNeedCreateRole = isNeedCreateRole;

			// 发送前台
			request.response(resultInfo);

		} catch (Exception e) {
			CommLogD.error("账号服务器({})返回({}),验证解析失败", url, resultString, e);
			request.error(ErrorCode.KickOut_AccountAuthorizationFail, "");
		}
	}

	/**
	 * 获取掌乐后台数据
	 * 
	 * @param wx_unionid
	 * @param player
	 */
	public void getZleDB(String wx_unionid, long accountID) {
		//CommLogD.info("获取掌乐后台数据 getZleDB wx_unionid : {},accountID:{}", wx_unionid, accountID);
		RecommendBO rBo = ZleBM.getBM(RecommendBO.class).findOne("wx_unionid", wx_unionid);
		if (rBo != null) {
			rBo.saveAccountid(accountID);
		}
	}

}
