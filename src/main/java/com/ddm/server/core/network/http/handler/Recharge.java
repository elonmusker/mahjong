package com.ddm.server.core.network.http.handler;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.common.server.http.server.RequestException;
import com.ddm.server.business.global.recharge.RechargeMgr;
import com.ddm.server.business.global.recharge.RechargeMgr.OrderStatus;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefRecharge;
import com.ddm.server.core.database.game.bo.RechargeOrderBO;
import com.google.gson.JsonObject;

public class Recharge {

    private Object Lock = new Object();

    @RequestMapping(uri = "/game/recharge/notify")
    public void recharge(HttpRequest request, HttpResponse response) throws Exception {
        // WIKI http://redmine3/redmine/projects/login_service/wiki/Recharge
        CommLogD.info("收到充值回调：", request.getRequestBody());
        synchronized (Lock) {
            JsonObject params = HttpUtils.abstractGMParams(request.getRequestBody(), HttpUtils.SIGN_KEY_RECHARGE);
            int ordertype = HttpUtils.getInt(params, "ordertype");
            if (ordertype != 1) { // ordertype 支付类型//1增加，2减少
                response.error(30011, "暂不支持退单功能");
                return;
            }
            long cid = HttpUtils.getLong(params, "cid");
            Player player = PlayerMgr.getInstance().getPlayer(cid);
            if (player == null) {
                response.error(30011, "该服务器上无该玩家[%s]", cid);
                return;
            }

            SyncTaskManager.task(() -> {
                try {
                    String cporderid = HttpUtils.getString(params, "cporderid");
                    RechargeOrderBO bo = BM.getBM(RechargeOrderBO.class).findOne("cporderid", cporderid);
                    if (bo != null && bo.getStatus().equals(OrderStatus.Delivered.toString())) {
                        response.error(1000, "已经处理过该订单[%s]", cporderid);
                        return;
                    }
                    if (bo == null) {
                        bo = new RechargeOrderBO();
                        bo.setCporderid(cporderid);
                        bo.setCarrier(HttpUtils.getString(params, "carrier"));
                        bo.setPlatform(HttpUtils.getString(params, "platform"));
                        bo.setAdfrom(HttpUtils.getString(params, "adfrom"));
                        bo.setAdfrom2(HttpUtils.getString(params, "adfrom2"));
                        bo.setGameid(HttpUtils.getString(params, "gameid"));
                        bo.setServerID(HttpUtils.getString(params, "server_id"));
                        bo.setAppID(HttpUtils.getString(params, "appid"));
                        bo.setAccountID(HttpUtils.getLong(params, "accountID"));
                        bo.setPid(cid);
                        bo.setAdfromOrderid(HttpUtils.getString(params, "adfrom_orderid"));
                        bo.setQuantity(HttpUtils.getInt(params, "quantity"));
                        bo.setProductid(HttpUtils.getString(params, "productid"));// 配表里面对应的id
                        bo.setOrderTime(CommTime.nowSecond());
                        bo.setStatus(OrderStatus.Paid.toString());
                        bo.insert();
                        // 记录日志
                        RechargeMgr.getInstance().rechargeLog(player, bo);
                    }

                    if (player.isOnline()) {
                        RechargeMgr.getInstance().sendPrize(bo);// 在线玩家直接发送奖励
                    } else {
                        RechargeMgr.getInstance().cacheOrder(bo); // 离线玩家先存下来，等上线领取
                    }

                    JsonObject rtn = new JsonObject();
                    rtn.addProperty("state", 1000);
                    rtn.addProperty("msg", "success");
                    rtn.addProperty("cporderid", cporderid);
                    long accountID = player.getPlayerBO().getAccountID();
                    rtn.addProperty("uid", String.valueOf(accountID));
                    response.response(rtn.toString());
                } catch (RequestException e) {
                    Throwable cause = e.getCause();
                    if (cause != null && cause instanceof RequestException) {
                        RequestException re = (RequestException) cause;
                        response.error(re.getCode(), re.getMessage());
                    } else {
                        response.error(300001, "服务器发生未知错误，错误信息：%s", e.getMessage());
                    }
                }
            });
        }
    }

    @RequestMapping(uri = "/game/recharge/reset")
    public void reset(HttpRequest request, HttpResponse response) throws Exception {
        JsonObject params = HttpUtils.abstractGMParams(request.getRequestBody());
        String goodsid = HttpUtils.getString(params, "goodsid");

        RefRecharge ref = RefDataMgr.get(RefRecharge.class, goodsid);
        if (ref == null) {
            response.error(30011, "并无商品[%s]", goodsid);
            return;
        }
        RechargeMgr.getInstance().reset(goodsid);
        JsonObject rtn = new JsonObject();
        rtn.addProperty("state", 1000);
        rtn.addProperty("msg", "success");
        response.response(rtn.toString());
    }
}
