package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.RankType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.common.utils.Maps;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class RefRankReward extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // 唯一ID
    public RankType Type; // 排行榜类型
    public int MailId; // 邮件ID
    public int MinRank; // 排行榜下限
    public int MaxRank; // 排行榜上限

    @RefField(isfield = false) // <排行榜类型枚举，奖励List列表>
    private static Map<RankType, List<RefRankReward>> rankRewardByType = Maps.newConcurrentMap();

//    public Reward reward() {
//        RefMail refMail = RefDataMgr.get(RefMail.class, MailId);
//        if (refMail == null) {
//            return null;
//        }
//        RefReward refReward = RefDataMgr.get(RefReward.class, refMail.RewardId);
//        if (refReward == null) {
//            return null;
//        }
//        return refReward.genReward();
//    }

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean AssertAll(RefContainer<?> all) {
        for (RankType rankType : RankType.values()) {
            rankRewardByType.put(rankType, Lists.newArrayList());
        }
        for (RefRankReward rankReward : (Collection<RefRankReward>) all.values()) {
            rankRewardByType.get(rankReward.Type).add(rankReward);
        }
        return true;
    }

    public static List<RefRankReward> getRewards(RankType rank) {
        return rankRewardByType.get(rank);
    }

    public static RefRankReward getReward(RankType type, int rank) {
        List<RefRankReward> rewardList = rankRewardByType.get(type);
        for (RefRankReward ref : rewardList) {
            if (rank >= ref.MinRank && (rank <= ref.MaxRank || ref.MaxRank == -1)) {
                return ref;
            }
        }
        return null;
    }
}
