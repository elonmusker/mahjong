package com.ddm.server.core.logger.flow.impl;

import com.ddm.common.server.logger.flow.db.DBFlowMgr;
import com.ddm.server.core.logger.flow.GameFlowLogger;
import com.ddm.server.core.logger.flow.impl.db.*;

public class DBFlowLogger extends GameFlowLogger {

    public boolean isOpen() {
        return true;
    }

    // ArenaToken Charge 竞技币消费日志
	@Override
    public void arenaTokenChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new ArenaTokenChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Coin Charge 水晶消费日志
	@Override
    public void crystalChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new CrystalChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // EquipInstanceMaterial Charge 装备副本材料消费日志
	@Override
    public void EquipInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new EquipInstanceMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Exp Charge 经验消费日志
	@Override
    public void expChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new ExpChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Room Card 房卡消费日志
	@Override
    public void fastCardLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new FastCardLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // GemInstanceMaterial Charge 宝石副本消费日志
	@Override
    public void GemInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new GemInstanceMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // GemMaterial Charge 宝石消费日志
	@Override
    public void gemMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new GemMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Coin Charge 金币消费日志
	@Override
    public void goldChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new GoldChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // User Info 玩家邮件日志表
	@Override
    public void mail(long cid, long accountID, int vip_level, int level, long mail_id, String title, String item_ids, String item_nums, String sender, String type) {
        DBFlowMgr.getInstance().add(new MailFlow(cid, accountID, vip_level, level, mail_id, title, item_ids, item_nums, sender, type));
    }

    // MeridianInstanceMaterial Charge 经脉消费日志
	@Override
    public void meridianInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new MeridianInstanceMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // MerMaterial Charge 经脉丹消费日志
	@Override
    public void merMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new MerMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Player Online 在线人数
	@Override
    public void playerOnLineChargeLog(int onlineCount) {
        DBFlowMgr.getInstance().add(new PlayerOnLineChargeLogFlow(onlineCount));
    }

    // Recharge 充值订单记录日志表
	@Override
    public void rechargeLog(long cid, long accountID, int vip_level, int level, String order_id, String tp_order_id, String goods_id, int money, int coin_num, String status, int pay_time, String pay_time_date, int order_time, String order_time_date, String adfrom, String adfrom2, String ar_ip, int ar_time, String ar_time_date, String adid,int referrer,long familyID,int onelevel_agents_id,int top_agents_id) {
        DBFlowMgr.getInstance().add(new RechargeLogFlow(cid, accountID, vip_level, level, order_id, tp_order_id, goods_id, money, coin_num, status, pay_time, pay_time_date, order_time, order_time_date, adfrom, adfrom2, ar_ip, ar_time, ar_time_date, adid,referrer,familyID,onelevel_agents_id,top_agents_id));
    }

    // RedPiece Charge 神装碎片消费日志
	@Override
    public void redPieceChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new RedPieceChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // Room Card 房卡消费日志
	@Override
    public void roomCardChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type,int referrer,long familyID,int onelevel_agents_id,int top_agents_id,int gameType,int rechargeType) {
    	
    	

    	DBFlowMgr.getInstance().add(new RoomCardChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type,referrer,familyID,onelevel_agents_id,top_agents_id,gameType,rechargeType));
    }

    // StarMaterial Charge 升星石消费日志
	@Override
    public void starMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new StarMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // StrengthenMaterial Charge 强化消费日志
	@Override
    public void strengthenMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new StrengthenMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // WingMaterial Charge 羽毛消费日志
	@Override
    public void wingMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        DBFlowMgr.getInstance().add(new WingMaterialChargeLogFlow(pid, vip_level, level, reason, num, cur_remainder, pre_value, type));
    }

    // PlayerDataLogFlow 玩家数据日志
	@Override
    public void playerDataLog(long pid, long reg_time, int trial_mark) {
		DBFlowMgr.getInstance().add(new PlayerDataLogFlow(pid, reg_time, trial_mark));
    }
 
    // PlayerRoomLog 玩家房间日志
	@Override
    public void playerRoomLog(long ownner_id, long room_id, int set_count) {
		DBFlowMgr.getInstance().add(new PlayerRoomLogFlow(ownner_id, room_id, set_count));
    }
 	
}