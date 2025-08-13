package com.ddm.server.core.network.http.handler;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefDiamondStore;
import com.ddm.server.core.database.game.bo.PlayerRechargeBO;
import com.ddm.server.core.database.game.bo.ZleRechargeBO;
import com.ddm.server.core.network.http.proto.OrderRecharge_Result;
import com.ddm.server.core.network.http.proto.WebJava_Result;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.Date;
import java.util.HashMap;

public class ServerRequest {
	
	private Object Lock = new Object();
	
    @RequestMapping(uri = "/ServerPack")
    public void serverPack(HttpRequest request, HttpResponse response) throws Exception {
    	CommLogD.info("ServerPack：{}", request.getRequestBody());
    	
    	JsonObject dataJson = HttpUtils.abstractGMParams(request.getRequestBody(), HttpUtils.SIGN_KEY_RECHARGE);
    	
    	
    	int head = HttpUtils.getInt(dataJson, "Head");
    	
    	if (head == 2){
    		this.recharge(response, dataJson);
    	}
    	else{
    		CommLogD.error("serverPack head:{} not find", head);
    		response.response(WebJava_Result.make(4, "OK"));
    	}	
    }
    
    //充值回调
    public void recharge(HttpResponse response, JsonObject dataJson) throws Exception{
        // WIKI http://redmine3/redmine/projects/login_service/wiki/Recharge
        CommLogD.info("=====ServerRequest recharge()收到充值回调===：{}", dataJson);
        
        synchronized (Lock) {
            long pid = HttpUtils.getLong(dataJson, "HeroID");
            int productID = HttpUtils.getInt(dataJson, "ProductID");
            int productCount = HttpUtils.getInt(dataJson, "ProductCount");
            int orderType = HttpUtils.getInt(dataJson, "OrderType");
            String orderID = HttpUtils.getString(dataJson, "OrderID");
            String itemType = HttpUtils.getString(dataJson, "ItemType");
            long accountID = HttpUtils.getLong(dataJson, "AccountID");
            
            String result = "";
            
            Player player = PlayerMgr.getInstance().getPlayer(pid);
            if (player == null) {
            	result = "HeroIDError";
            	response.response(OrderRecharge_Result.make(pid, productID, productCount, orderType, orderID, itemType, result, 0, 0));
            	return;
            }
            RefDiamondStore data = RefDataMgr.get(RefDiamondStore.class, productID);
            if(data == null){
            	result = "ExchangeError";
            	response.response(OrderRecharge_Result.make(pid, productID, productCount, orderType, orderID, itemType, result, 0, 0));
            	return;
            }
            
            
            
            
            
            int DiamondNum = data.DiamondNum;
            int AppPrice = data.AppPrice;

            
            SyncTaskManager.task(() -> {
                try{
                	PlayerRechargeBO pRechargeBO = new PlayerRechargeBO();
                	pRechargeBO.setAccountID(accountID);
                	pRechargeBO.setFamilyID(player.getFamiliID());
                	pRechargeBO.setOnelevel_agents_id(player.getOnelevel_agents_id());
                	pRechargeBO.setReferer(player.getReferer());
                	pRechargeBO.setTop_agents_id(player.getTop_agents_id());
                	pRechargeBO.setUpdatetime(String.valueOf(new Date().getTime()));
                	pRechargeBO.setApp_price(AppPrice);
                	pRechargeBO.insert_sync();
                	
                	player.getFeature(PlayerCurrency.class).gain(PrizeType.RoomCard, DiamondNum, ItemFlow.Recharge,-1,RechargeType.DirectCharge.value(),ResOpType.Gain);
                	
                	response.response(OrderRecharge_Result.make(pid, productID, productCount, orderType, orderID, itemType, "success", AppPrice, DiamondNum));

                }catch (Exception e) {
                	CommLogD.error("服务器发生未知错误，错误信息：%s", e.getMessage());
                    response.response(WebJava_Result.make(4, "OK"));
				}
                
            });
        }
    }

    
    
    @RequestMapping(uri = "/zle/ServerPack")
    public void zleServerPack(HttpRequest request, HttpResponse response) throws Exception {
    	CommLogD.info("zleServerPack：{}", request.getRequestBody());
    	String jsonPost = getString(request.getRequestBody());
    	CommLogD.info("POST 数据转JSON：{}", request.getRequestBody());

    	
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
    	this.zleRecharge(response, dataJson);
	
    }
    
    //充值回调
    public void zleRecharge(HttpResponse response, JsonObject dataJson) throws Exception{
        CommLogD.info("=====zleServerRequest recharge()收到充值回调===：{}", dataJson);
        
        synchronized (Lock) {
            String keyPidStr = HttpUtils.getString(dataJson, "keyId");
            String toPidStr = HttpUtils.getString(dataJson, "toId");
            int roomCard = HttpUtils.getInt(dataJson, "roomCard");
            int buy_roomcard_num = HttpUtils.getInt(dataJson, "buy_roomcard_num");
            int give_roomcard_num = HttpUtils.getInt(dataJson, "give_roomcard_num");

            long keyPid = getPid(keyPidStr);
            long toPid = getPid(toPidStr);

            
            String result = "";
            
            Player keyPlayer = PlayerMgr.getInstance().getPlayer(keyPid);
            if (keyPlayer == null) {
            	result = "keyPidError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }
            
            Player toPlayer = PlayerMgr.getInstance().getPlayer(toPid);
            if (toPlayer == null) {
            	result = "toPidError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }
            
            if (roomCard <= 0) {
            	result = "roomCardError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }  
            
           
            SyncTaskManager.task(() -> {
                try{
                	ZleRechargeBO zleRechargeBO = new ZleRechargeBO();
                	zleRechargeBO.setKeyId(Long.parseLong(keyPidStr));
                	zleRechargeBO.setToId(Long.parseLong(toPidStr));
                	zleRechargeBO.setRoomCard(roomCard);
                	zleRechargeBO.setCreateTime(CommTime.nowSecond());
                	zleRechargeBO.setBuy_roomcard_num(buy_roomcard_num);
                	zleRechargeBO.setGive_roomcard_num(give_roomcard_num);
                	zleRechargeBO.setType(1);
                	zleRechargeBO.insert_sync();
                	
                	toPlayer.getFeature(PlayerCurrency.class).gain(PrizeType.RoomCard, roomCard, ItemFlow.Recharge,-1,RechargeType.Platform.value(),ResOpType.Gain);
                	response.response(ZleRecharge_Result.make(true,"success"));


                }catch (Exception e) {
                	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                    response.response(WebJava_Result.make(4, "OK"));
				}
                
            });
        }
    }

    
    @RequestMapping(uri = "/zle/ServerRevoke")
    public void zleServerRevoke(HttpRequest request, HttpResponse response) throws Exception {
    	CommLogD.info("ServerRevoke：{}", request.getRequestBody());
    	String jsonPost = getString(request.getRequestBody());
    	CommLogD.info("POST 数据转JSON：{}", request.getRequestBody());
    	
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
    	this.zleRevoke(response, dataJson);
    }
    
    //回退回调
    public void zleRevoke(HttpResponse response, JsonObject dataJson) throws Exception{
        CommLogD.info("=====zleRevoke recharge()收到退回回调===：{}", dataJson);
        synchronized (Lock) {
            String keyPidStr = HttpUtils.getString(dataJson, "keyId");
            String toPidStr = HttpUtils.getString(dataJson, "toId");
            int roomCard = HttpUtils.getInt(dataJson, "roomCard");
            int buy_roomcard_num = HttpUtils.getInt(dataJson, "buy_roomcard_num");
            int give_roomcard_num = HttpUtils.getInt(dataJson, "give_roomcard_num");

            long keyPid = getPid(keyPidStr);
            long toPid = getPid(toPidStr);

            
            String result = "";
            
            Player keyPlayer = PlayerMgr.getInstance().getPlayer(keyPid);
            if (keyPlayer == null) {
            	result = "keyPidError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }
            
            Player toPlayer = PlayerMgr.getInstance().getPlayer(toPid);
            if (toPlayer == null) {
            	result = "toPidError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }
            
            if (roomCard <= 0) {
            	result = "roomCardError";
            	response.response(ZleRecharge_Result.make(false,result));
            	return;
            }  
            
           
            SyncTaskManager.task(() -> {
                try{
                	ZleRechargeBO zleRechargeBO = new ZleRechargeBO();
                	zleRechargeBO.setKeyId(Long.parseLong(keyPidStr));
                	zleRechargeBO.setToId(Long.parseLong(toPidStr));
                	zleRechargeBO.setRoomCard(roomCard);
                	zleRechargeBO.setCreateTime(CommTime.nowSecond());
                	zleRechargeBO.setBuy_roomcard_num(buy_roomcard_num);
                	zleRechargeBO.setGive_roomcard_num(give_roomcard_num);
                	zleRechargeBO.setType(2);
                	zleRechargeBO.insert_sync();
                	                	
                	if (toPlayer.getFeature(PlayerCurrency.class).checkConsumeConsume(roomCard, ItemFlow.Recharge, -1, ResOpType.Revoke)) {
                		response.response(ZleRecharge_Result.make(true,"success"));
                	} else {
                		response.response(ZleRecharge_Result.make(false,"roomCardError"));
                	}
                	
                	


                }catch (Exception e) {
                	System.out.println(e.getMessage());
                	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                    response.response(WebJava_Result.make(4, "OK"));
				}
                
            });
        }
    }

    
    private long getPid (String pid) {
    	try {
	    	StringBuffer buffer = new StringBuffer(pid);
	    	int len = pid.length();
	    	int num = 15-len;
	    	if (num == 0) {
	    		return Long.parseLong(pid);
	    	}
	    	StringBuffer strBuff = new StringBuffer();
	    	for (int i = 0;i<num;i++) {
	    		strBuff.append("0");
	    	}
	    	buffer.insert(4, strBuff);
	    	return Long.parseLong(buffer.toString());
		} catch (Exception e) {
			CommLogD.error("ServerRequest getPid ：{}", e.getMessage());
		}
		return 0;
    }
    
    
   private String getString (String body) {
	   	HashMap<String, String> hashMap = new HashMap<String, String>();
		String[] keyV = body.split("&");  
		for (int i = 0; i < keyV.length; i++) {  
			String[] v = keyV[i].split("=");
			for (int j = 0;j<v.length;j++) {
				String key = v[0];
				String value =  v[1];
				hashMap.put(key, value);   
			}
		}  
		
		 Gson gson = new Gson();
		 String jsonStr = gson.toJson(hashMap);
		 return jsonStr;		
   }    
   
}
