package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.server.core.config.refdata.RefDataMgr;

/**
 *
 * @author blade
 */
public class RefCrystalPrice extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 次数编号
    public int ArenaResetFightCD; // 清除竞技场挑战时间
    public int ArenaResetRefreshCD;// 清除竞技场刷新对手时间
    public int ArenaAddChallenge;// 增加竞技场挑战次数
    public int DroiyanSearch;// 决战检索消耗
    public int EquipInstanceAddChallenge;// 增加装备副本挑战次数
    public int GemInstanceAddChallenge;// 增加宝石副本挑战次数
    public int MeridianInstanceAddChallenge;// 增加经脉副本挑战次数
    public int PackageBuyTimes;// 购买背包次数

    @RefField(isfield = false)
    private static int max = 0;

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        RefCrystalPrice.max = all.size() - 1;

        return true;
    }

    public static RefCrystalPrice getPrize(int times) {
        if (times > max)
            times = max;
        return RefDataMgr.get(RefCrystalPrice.class, times);
    }
}
