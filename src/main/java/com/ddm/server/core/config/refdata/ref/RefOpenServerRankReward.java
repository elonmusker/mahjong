package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.ConstEnum.RankRewardType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.data.ref.matcher.NumberRange;
import com.ddm.common.server.common.utils.Lists;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RefOpenServerRankReward extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // id
    public NumberRange RankRange;// 排名区间
    public RankRewardType Type; // 类型
    public int MailId;// 邮件ID

    @RefField(isfield = false) // 商店映射<商店类型,商店列表>
    public static Map<RankRewardType, List<RefOpenServerRankReward>> RankRewardByType = new HashMap<>();

    @Override
    public boolean Assert() {
        return true;
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean AssertAll(RefContainer<?> all) {
        for (RankRewardType type : RankRewardType.values()) {
            RankRewardByType.put(type, Lists.newArrayList());
        }

        for (RefOpenServerRankReward ref : (Collection<RefOpenServerRankReward>) all.values()) {
            RankRewardByType.get(ref.Type).add(ref);
        }

        return true;
    }
}
