package com.ddm.server.core.logger.flow;

import com.ddm.common.server.logger.flow.FlowLoggerBase;


public abstract class GameFlowLogger extends FlowLoggerBase {

    // ArenaToken Charge 竞技币消费日志
    public void arenaTokenChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Coin Charge 水晶消费日志
    public void crystalChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // EquipInstanceMaterial Charge 装备副本材料消费日志
    public void EquipInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Exp Charge 经验消费日志
    public void expChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Room Card 房卡消费日志
    public void fastCardLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // GemInstanceMaterial Charge 宝石副本消费日志
    public void GemInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // GemMaterial Charge 宝石消费日志
    public void gemMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Coin Charge 金币消费日志
    public void goldChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // User Info 玩家邮件日志表
    public void mail(long cid, long accountID, int vip_level, int level, long mail_id, String title, String item_ids, String item_nums, String sender, String type) {
    }

    // MeridianInstanceMaterial Charge 经脉消费日志
    public void meridianInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // MerMaterial Charge 经脉丹消费日志
    public void merMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Player Online 在线人数
    public void playerOnLineChargeLog(int onlineCount) {
    }

    // Recharge 充值订单记录日志表
    public void rechargeLog(long cid, long accountID, int vip_level, int level, String order_id, String tp_order_id, String goods_id, int money, int coin_num, String status, int pay_time, String pay_time_date, int order_time, String order_time_date, String adfrom, String adfrom2, String ar_ip, int ar_time, String ar_time_date, String adid,int referer,long familyID,int onelevel_agents_id,int top_agents_id) {
    }

    // RedPiece Charge 神装碎片消费日志
    public void redPieceChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // Room Card 房卡消费日志
    public void roomCardChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type,int referer,long familyID,int onelevel_agents_id,int top_agents_id,int gameType,int rechargeType) {
    }

    // StarMaterial Charge 升星石消费日志
    public void starMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // StrengthenMaterial Charge 强化消费日志
    public void strengthenMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }

    // WingMaterial Charge 羽毛消费日志
    public void wingMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
    }
    
    
    // PlayerDataLogFlow 玩家数据日志
    public void playerDataLog(long pid, long reg_time, int trial_mark) {
    }
 
    // PlayerRoomLogFlow 玩家房间日志
    public void playerRoomLog(long ownner_id, long room_id, int set_count) {
    }

    

}