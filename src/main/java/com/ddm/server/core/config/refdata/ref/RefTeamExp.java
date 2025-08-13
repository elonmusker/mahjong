package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;


public class RefTeamExp extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 等级
    public int UpExp; // 升级所需经验值
    public int EnergyToExpRate; // 关卡消耗体力转化经验值系数(百分比)
    public int AddCurrEnergy; // 升级时恢复体力值
    public int MaxEnergy; // 体力最大值
    public int TokensToGoldRate; // 消耗战令转化为金币系数(百分比)
    public int MaxTokens; // 战令最大值
    public int TotalBattleNumber; // 开启上阵位置总数
    public int TotalLittleFriend; // 开启小伙伴总数
    public int LevelRewardID; // 等级礼包奖励ID

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        if (all.size() == 0) {
            CommLogD.error("[teanExp]配表不能为空");
            return false;
        }
        return true;
    }
}
