package com.ddm.server.core.network.http.handler;

import BaseTask.SyncTask.SyncTaskManager;
import com.ddm.common.cenum.ArenaEnum.ArenaStateEnum;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.annotation.RequestMapping;
import com.ddm.common.server.http.server.HttpRequest;
import com.ddm.common.server.http.server.HttpResponse;
import com.ddm.common.server.http.server.HttpUtils;
import com.ddm.server.business.global.arena.ArenaMgr;
import com.ddm.server.core.database.game.bo.ArenaBO;
import com.ddm.server.core.network.http.proto.WebJava_Result;
import com.ddm.server.core.network.http.proto.ZleRecharge_Result;
import com.google.gson.JsonObject;

/**
 * 比赛场
 * 作用
 * 
 * time_type
 * time_state 
 * @author Administrator
 *
 */
public class ArenaRequest {
	private Object Lock = new Object();
    @RequestMapping(uri = "/insertArena")
    public void insertArena(HttpRequest request, HttpResponse response) throws Exception {
    	String jsonPost = StringUtils.getString(request.getRequestBody());
    	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
    	this.insertArena(response, dataJson);
    }
    
	


    
    //添加比赛场
    public void insertArena(HttpResponse response, JsonObject dataJson) throws Exception{
        CommLogD.info("=====insertArena ArenaRequest()===：{}", dataJson);
        
        synchronized (Lock) {
            long admin_id = HttpUtils.getLong(dataJson, "admin_id");
            int admin_type = HttpUtils.getInt(dataJson, "admin_type");
            String arena_name = HttpUtils.getString(dataJson, "arena_name");      
            String arena_icon = HttpUtils.getString(dataJson, "arena_icon");
            int arena_cost = HttpUtils.getInt(dataJson, "arena_cost");
            String arena_prize = HttpUtils.getString(dataJson, "arena_prize");          
            String arena_cfg = HttpUtils.getString(dataJson, "arena_cfg");
            int start_condition = HttpUtils.getInt(dataJson, "start_condition");
            int game_type = HttpUtils.getInt(dataJson, "game_type");
            int prize_type = HttpUtils.getInt(dataJson, "prize_type");
            int arena_start_type = HttpUtils.getInt(dataJson, "arena_start_type");
            int arena_type = HttpUtils.getInt(dataJson, "arena_type");
            int exclusive_key = HttpUtils.getInt(dataJson, "exclusive_key");
            int format_type = HttpUtils.getInt(dataJson, "format_type");
            String format_state = HttpUtils.getString(dataJson, "format_state");     
            int time_type = HttpUtils.getInt(dataJson, "time_type");
            int time_state = HttpUtils.getInt(dataJson, "time_state");
            int start_time_type = HttpUtils.getInt(dataJson, "start_time_type");
            int club_id = HttpUtils.getInt(dataJson, "club_id");
            String level_list = HttpUtils.getString(dataJson, "level_list");
            
            // 检查字符串是否为空
            String strInfo = this.isStringNull(arena_name, arena_icon, arena_prize, arena_cfg, format_state);
            if (!strInfo.equals("success")) {
            	response.response(ZleRecharge_Result.make(false,strInfo));
            	return;
            }
            
            // 检查int型数值是否正确
            String intInfo = this.isIntErr(arena_cost, start_condition, prize_type, arena_start_type, arena_type, format_type, time_type, time_state,start_time_type,club_id,level_list,exclusive_key);
            if (!intInfo.equals("success")) {
            	response.response(ZleRecharge_Result.make(false,intInfo));
            	return;
            }
           
            SyncTaskManager.task(() -> {
                try{                
                	ArenaBO aBo = new ArenaBO();
                	aBo.setAdminId(admin_id);
                	aBo.setAdminType(admin_type);
                	aBo.setArenaName(arena_name);
                	aBo.setArenaIcon(arena_icon);
                	aBo.setArenaCost(arena_cost);
                	aBo.setArenaPrize(arena_prize);
                	aBo.setArenaCfg(arena_cfg);
                	aBo.setStartCondition(start_condition);
                	aBo.setGameType(game_type);
                	aBo.setPrizeType(prize_type);
                	aBo.setArenaStartType(arena_start_type);
                	aBo.setArenaType(arena_type);
                	aBo.setExclusiveKey(exclusive_key);
                	aBo.setFormat_type(format_type);
                	aBo.setFormat_state(format_state);
                	aBo.setTime_type(time_type);
                	aBo.setTime_state(time_state);
                	aBo.setupdate_time(CommTime.nowSecond());
                	aBo.setcreate_time(CommTime.nowSecond());
                	aBo.setClub_id(club_id);
                	aBo.setLevel_list(level_list);
                	aBo.setArenaState(ArenaStateEnum.WAIT.value());
                	aBo.insert();
                	ArenaMgr.getInstance().createArena(aBo);
                	response.response(ZleRecharge_Result.make(true,"success"));
                }catch (Exception e) {
                	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                    response.response(WebJava_Result.make(4, "OK"));
				}
                
            });
        }
    }
    
    /**
     * 检查字符串是否为空
     * @param arena_name 比赛场名称
     * @param arena_icon 图片
     * @param arena_prize 奖品信息
     * @param arena_cfg 游戏玩法
     * @param format_state 赛制设置
     * @return
     */
   private String isStringNull (String arena_name,String arena_icon,String arena_prize,String arena_cfg,String format_state) {
       // 检查比赛场 名称 是否为空
       if (!StringUtils.isNotStrNull(arena_name)) {
       		return "arena_name";
       }
       // 检查比赛场 图标 是否为空
       if (!StringUtils.isNotStrNull(arena_icon)) {
       		return "arena_icon";
       }

       // 检查比赛场 奖品信息 是否为空
       if (!StringUtils.isNotStrNull(arena_prize)) {
    	   return "arena_prize";
       }
       // 检查比赛场 游戏玩法 是否为空
       if (!StringUtils.isNotStrNull(arena_cfg)) {
    	   return "arena_cfg";
       }
       // 检查比赛场 赛制设置 是否为空
       if (!StringUtils.isNotStrNull(format_state)) {
    	   return "format_state";
       }
       
       return "success";
   }

   /**
    * 检查int型数值是否正确
    * @param arena_cost 费用
    * @param start_condition 启动条件(arena_start_type:1、时间，2、人数)
    * @param prize_type 消耗类型
    * @param arena_start_type 开始类型(1、时间，2、人数)
    * @param arena_type 竞技场类型(1、大众场，2、专属场)
    * @param format_type 赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛
    * @param time_type 玩家参加次数限制,1:无限次,2:按日,3:按周
    * @param time_state 与time_type匹配,次数
    * @param club_id 俱乐部ID
    * @return
    */
   private String isIntErr (int arena_cost,int start_condition,int prize_type,int arena_start_type,int arena_type,int format_type,int time_type,int time_state,int start_time_type,int club_id,String level_list,int exclusive_key) {
	  // 如果费用是 负数
	  if (arena_cost < 0) {
		  return "arena_cost";
	  }

	  PrizeType prizeType = PrizeType.valueOf(prize_type);
	  //消耗类型不正确
	  if (!(PrizeType.Gold.equals(prizeType) ||PrizeType.RoomCard.equals(prizeType))) {
		  return "prizeType";
	  }
	  
	  //  开始类型(1、时间，2、人数) 值范围在 [1,2]
	  if (arena_start_type < 1 || arena_start_type > 2) {
		  return "arena_start_type";
	  }
	  
	  // 竞技场类型(1、大众场，2、专属场) 值范围在 [1,2]
	  if (arena_type <1 && arena_type > 2) {
		  return "arena_type";
	  }
	  

	  // 赛制状态1.定局积分赛(默认)2.打立出局赛.3.瑞士移位赛  值范围在 [1,2,3]
	  if (format_type < 1 && format_type > 3) {
		  return "format_type";
	  }
	  // 玩家参加次数限制,1:无限次,2:按日,3:按周  值范围在 [1,2,3]
	  if (time_type < 1 && time_type > 3) {
		  return "time_type";
	  }

	  // 与time_type匹配,次数 
	  if (time_state < 0) {
		  return "time_state";
	  }
	  
	  if(start_time_type > 1 && start_time_type > 3) {
		  return "start_time_type";
	  }
	  
	  if (arena_type == 2 && exclusive_key <= 0 ) {
		  return "exclusive_key";
	  }
	return "success";
   }   
   
   
   
   @RequestMapping(uri = "/deleteArena")
   public void deleteArena(HttpRequest request, HttpResponse response) throws Exception {
   	String jsonPost = StringUtils.getString(request.getRequestBody());
   	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
   	this.deleteArena(response, dataJson);
   }
 
   //删除比赛场
   public void deleteArena(HttpResponse response, JsonObject dataJson) throws Exception{
       CommLogD.info("=====insertArena ArenaRequest()===：{}", dataJson);
       
       synchronized (Lock) {
           long aid = HttpUtils.getLong(dataJson, "aid");
           SyncTaskManager.task(() -> {
               try{
               		if (ArenaMgr.getInstance().deleteArena(aid)) {
               			response.response(ZleRecharge_Result.make(true,"success"));
               		} else {
               			response.response(ZleRecharge_Result.make(false,"not delete arena"));
               		}		
               }catch (Exception e) {
               	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                   response.response(WebJava_Result.make(4, "OK"));
				}
               
           });
       }
   }

   
   
   
   @RequestMapping(uri = "/endArena")
   public void endArena(HttpRequest request, HttpResponse response) throws Exception {
   	String jsonPost = StringUtils.getString(request.getRequestBody());
   	JsonObject dataJson = HttpUtils.abstractGMParams(jsonPost, HttpUtils.ZLE_KEY_RECHARGE);
   	this.endArena(response, dataJson);
   }
 
   //强制结束比赛场
   public void endArena(HttpResponse response, JsonObject dataJson) throws Exception{
       
       synchronized (Lock) {
           long aid = HttpUtils.getLong(dataJson, "aid");
           SyncTaskManager.task(() -> {
               try{
               		ArenaMgr.getInstance().removeArena(aid);
               		response.response(ZleRecharge_Result.make(true,"success"));
               }catch (Exception e) {
               	CommLogD.error("服务器发生未知错误，错误信息：{}", e.getMessage());
                   response.response(WebJava_Result.make(4, "OK"));
				}
               
           });
       }
   }

   
   
}
