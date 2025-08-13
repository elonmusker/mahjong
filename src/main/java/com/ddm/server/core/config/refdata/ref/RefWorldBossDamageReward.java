package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.common.utils.Maps;
import com.ddm.server.core.config.refdata.RefDataMgr;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class RefWorldBossDamageReward extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 唯一编号
    public int BossId;// BOSSid
    public int BeginRank;// 开始名次
    public int EndRank;// 结束名次
    public int MailId;

    @RefField(isfield = false) // <排行榜类型枚举，奖励List列表>
    private static Map<Integer, List<RefWorldBossDamageReward>> damageRewardByBossId = Maps.newConcurrentMap();

    @Override
    public boolean Assert() {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean AssertAll(RefContainer<?> all) {
        for (RefWorldBoss refWorldBoss : RefDataMgr.getAll(RefWorldBoss.class).values()) {
            damageRewardByBossId.put(refWorldBoss.id, Lists.newArrayList());
        }
        for (RefWorldBossDamageReward damageReward : (Collection<RefWorldBossDamageReward>) all.values()) {
            damageRewardByBossId.get(damageReward.BossId).add(damageReward);
        }
        return true;
    }

    public static RefWorldBossDamageReward getReward(int bossId, int rank) {
        List<RefWorldBossDamageReward> rewardList = damageRewardByBossId.get(bossId);
        for (RefWorldBossDamageReward ref : rewardList) {
            if (rank >= ref.BeginRank && (rank <= ref.EndRank)) {
                return ref;
            }
        }
        return null;
    }
}
