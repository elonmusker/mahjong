package com.ddm.server.core.logger.flow;

import com.ddm.common.server.logger.flow.FlowLoggerMgrBase;


public class FlowLogger extends FlowLoggerMgrBase<GameFlowLogger> {

    private static FlowLogger instance = new FlowLogger();

    public static FlowLogger getInstance() {
        return instance;
    }

    // ArenaToken Charge 竞技币消费日志
    public static void arenaTokenChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("arenaTokenChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Coin Charge 水晶消费日志
    public static void crystalChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("crystalChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // EquipInstanceMaterial Charge 装备副本材料消费日志
    public static void EquipInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("EquipInstanceMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Exp Charge 经验消费日志
    public static void expChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("expChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Room Card 房卡消费日志
    public static void fastCardLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("fastCardLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // GemInstanceMaterial Charge 宝石副本消费日志
    public static void GemInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("GemInstanceMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // GemMaterial Charge 宝石消费日志
    public static void gemMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("gemMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Coin Charge 金币消费日志
    public static void goldChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("goldChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // User Info 玩家邮件日志表
    public static void mail(long cid, long accountID, int vip_level, int level, long mail_id, String title, String item_ids, String item_nums, String sender, String type) {
        instance.log("mail", cid, accountID, vip_level, level, mail_id, title, item_ids, item_nums, sender, type);
    }

    // MeridianInstanceMaterial Charge 经脉消费日志
    public static void meridianInstanceMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("meridianInstanceMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // MerMaterial Charge 经脉丹消费日志
    public static void merMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("merMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Player Online 在线人数
    public static void playerOnLineChargeLog(int onlineCount) {
        instance.log("playerOnLineChargeLog", onlineCount);
    }

    // Recharge 充值订单记录日志表
    public static void rechargeLog(long cid, long accountID, int vip_level, int level, String order_id, String tp_order_id, String goods_id, int money, int coin_num, String status, int pay_time, String pay_time_date, int order_time, String order_time_date, String adfrom, String adfrom2, String ar_ip, int ar_time, String ar_time_date, String adid,int referer,long familyID,int onelevel_agents_id,int top_agents_id) {
        instance.log("rechargeLog", cid, accountID, vip_level, level, order_id, tp_order_id, goods_id, money, coin_num, status, pay_time, pay_time_date, order_time, order_time_date, adfrom, adfrom2, ar_ip, ar_time, ar_time_date, adid,referer,familyID,onelevel_agents_id,top_agents_id);
    }

    // RedPiece Charge 神装碎片消费日志
    public static void redPieceChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("redPieceChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // Room Card 房卡消费日志
    public static void roomCardChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type,int referer,long familyID,int onelevel_agents_id,int top_agents_id,int gameType,int rechargeType) {
        instance.log("roomCardChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type,referer,familyID,onelevel_agents_id,top_agents_id,gameType,rechargeType);
    }

    // StarMaterial Charge 升星石消费日志
    public static void starMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("starMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // StrengthenMaterial Charge 强化消费日志
    public static void strengthenMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("strengthenMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // WingMaterial Charge 羽毛消费日志
    public static void wingMaterialChargeLog(long pid, int vip_level, int level, int reason, int num, int cur_remainder, int pre_value, int type) {
        instance.log("wingMaterialChargeLog", pid, vip_level, level, reason, num, cur_remainder, pre_value, type);
    }

    // PlayerDataLogFlow 玩家数据日志
    public static void playerDataLog(long pid, long reg_time, int trial_mark) {
        instance.log("playerDataLog", pid, reg_time, trial_mark);
    }
    
    // PlayerRoomLogFlow 玩家房间日志
    public static void playerRoomLog(long ownner_id, long room_id, int set_count) {
        instance.log("playerRoomLog", ownner_id, room_id, set_count);
    }
    
}