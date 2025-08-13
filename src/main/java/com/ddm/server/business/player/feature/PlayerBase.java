package com.ddm.server.business.player.feature;

import com.ddm.common.proto.c2s.iclass.S1005_PlayerInfo;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.exception.WSException;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.features.MailFeature;
import com.ddm.server.business.player.feature.pve.DungeonFeature;
import com.ddm.server.core.config.refdata.ref.RefRobot;
import com.ddm.server.core.database.game.bo.PlayerBO;

import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class PlayerBase extends Feature {

    public PlayerBase(Player data) {
        super(data);
    }

    public int chatTime = 0;

    public void onCreate(int selected) throws WSException {
        // 获得初始卡牌
//        player.getFeature(CharFeature.class).unlockChar(selected, ItemFlow.PlayerCreate);
    }

    // 補全角色信息
    public void onCreate(RefRobot init) throws WSException {
//        List<Integer> simulateTeam = init.randTeam();
//        CharFeature feature = player.getFeature(CharFeature.class);
//        int leader = 0;
//        for (Integer simulateId : simulateTeam) {
//            int cardid = feature.simulate(simulateId);
//            if (leader == 0)
//                leader = cardid;
//        }
//        this.player.getPlayerBO().saveIcon(leader);
//        feature.updateRobotPower();
    }

	public void onLevelUp(int nowLvl) {
        // 更新等级排行榜
//        RankManager.getInstance().update(RankType.Level, player.getPid(), nowLvl);
        // 成就逻辑
//        AchievementFeature achievement = player.getFeature(AchievementFeature.class);
        // 将战队等级提升至{0}级
//        achievement.updateMax(AchievementType.PlayerLevel, nowLvl);

        // 刷新竞技场商店
//        StoreFeature feature = player.getFeature(StoreFeature.class);
//        PlayerStore playerStore = feature.getOrCreate(StoreType.ArenaStore);
//        playerStore.doAutoRefresh(); // 刷新列表

        // 七日活动
//        ActivityMgr.getActivity(RankLevel.class).UpdateMaxRequire_cost(player, nowLvl);

    }

    public void onBanned(Player player) {
        // 删除排行榜数据
//        RankManager.getInstance().clearPlayerData(player);

    }

    // 已经online - 登陆事件
    public void onConnect() {
        // 可能错过了离线重载
        player.getDailyRefreshFeature().reload();
        // 立即刷新
        player.getDailyRefreshFeature().process(CommTime.nowSecond());
        // 领取邮箱内的邮件
        player.getFeature(MailFeature.class).onConnect();
        // 计算挂机离线收益
        player.getFeature(DungeonFeature.class).calcOfflineReward();

    }



    // =========================== 接口 ========================
    public void sendMsg(String key) {
    }

    public void sendMsg(String key, List<String> msgList) {
    }

    public void sendSysMessage(String msg) {
    }

    public void sendPopupMessage(String msg) {
    }

    // 改这里了，记得改下面的worldProto
    public S1005_PlayerInfo fullInfo() {
    	S1005_PlayerInfo info = new S1005_PlayerInfo();
        PlayerBO bo = player.getPlayerBO();
        info.pid = bo.getId();
        
        info.accountID = bo.getAccountID();
        info.name = bo.getName();
        info.icon = bo.getIcon();
        info.sex = bo.getSex();
        info.headImageUrl = bo.getHeadImageUrl();
        info.createTime = bo.getCreateTime();
        
        info.lv = bo.getLv();
        info.gmLevel = bo.getGmLevel();
        info.vipLv = bo.getVipLevel();
        info.vipExp = bo.getVipExp();
        info.totalRecharge = bo.getTotalRecharge();
        
        int sumRoomCard = bo.getRoomCard() + bo.getZleRoomCard();   
        info.roomCard = sumRoomCard;
        info.fastCard = bo.getFastCard();
        
        info.crystal = bo.getCrystal();
        info.gold = bo.getGold();
        info.realName = bo.getRealName();
        info.realNumber = bo.getRealNumber();
        info.currentGameType = bo.getCurrentGameType();
        return info;
    }


    @Override
    public void loadDB() {
    }
}
