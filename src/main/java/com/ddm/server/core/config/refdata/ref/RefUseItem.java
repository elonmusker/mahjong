package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.ConstEnum;
import com.ddm.common.server.common.data.RefAssert;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.data.ref.matcher.NumberRange;
import com.ddm.server.business.player.item.Reward;

import java.util.ArrayList;

public class RefUseItem extends RefBaseGame {
    @RefField(iskey = true)
    public int ID; // 主键ID
    public ConstEnum.BoxMatcherType MatcherType;// 匹配类型
    public int Times; // 匹配次数
    public ArrayList<Integer> Probabilities; // 权重列表
    public ArrayList<Integer> Items; // 物品列表
    public ArrayList<NumberRange> NumberRange; // 物品数量

    /**
     * 获得奖励信息
     * 
     * @return
     */
    public Reward reward() {
        Reward reward = new Reward();
        return reward;
    }

    @Override
    public boolean Assert() {
        if (!RefAssert.inRef(Items, RefUniformItem.class)) {
            return false;
        }
        if (!RefAssert.listSize(Probabilities, Items, NumberRange)) {
            return false;
        }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
