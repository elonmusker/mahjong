package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.StoreType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author blade
 */
public class RefStoreRefresh extends RefBaseGame {
    @RefField(iskey = true)
    public StoreType id; // 商店类型
    public int UniformId; // 代币类型
    public int Count;// 消耗数量
    public int StoreFreeRefreshTimes;// 日常免费刷新次数
    public boolean ManualRefresh;// 能否手动刷新
    public boolean AutoRefresh;// 能否自动刷新
    public boolean ShowNextRefreshTime;// 是否显示下次刷新时间

    // 次数映射<商店枚举，免费次数>
    @RefField(isfield = false)
    public static Map<StoreType, Integer> FreeStoreTimes = new HashMap<>();

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean AssertAll(RefContainer<?> all) {
        for (StoreType type : StoreType.values()) {
            FreeStoreTimes.put(type, 10);
        }
        for (RefStoreRefresh ref : (Collection<RefStoreRefresh>) all.values()) {
            FreeStoreTimes.put(ref.id, ref.StoreFreeRefreshTimes);
        }
        return true;
    }
}
