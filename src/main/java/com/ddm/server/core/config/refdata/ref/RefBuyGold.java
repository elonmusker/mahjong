package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.CommMath;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;

import java.util.List;

public class RefBuyGold extends RefBaseGame {
    @RefField(iskey = true)
    public int FrequencyID; // 购买次数
    public int CrystalCost; // 消耗水晶
    public int GoldCount; // 购买金币数
    public List<Integer> CriticalChance; // 暴击概率
    public List<Integer> CriticalTimes; // 暴击倍数
    public int RewardId; // 奖励Id

    /**
     * 获取暴击倍数
     * 
     * @return
     */
    public int getCritTimes() {
        return CommMath.getRandomValue(CriticalChance, CriticalTimes);
    }

    /**
     * 获取获得金币数量
     * 
     * @param player
     * @param critTimes
     * @return
     */
    public int getAddGold(Player player, int critTimes) {
        return (GoldCount + player.getLv() * RefDataMgr.getFactor("BuyGoldFactor", 10000000) / 10000) * critTimes;
    }

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
