package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

/**
 * 道具表
 * 
 * @author blade
 */
public class RefItem extends RefBaseGame {

    @RefField(iskey = true)
    public int ID; // 唯一ID
    public String Name; // 道具名称
    public String IconID; // 图标ID
    public boolean CanUse; // 是否可使用,通过RewardList字段配置奖励
    public ArrayList<Integer> RewardList; // 奖励物品列表,对应reward表ID字段
    public String Description; // 道具描述
    public int SuccessRatio; // 物品携带的成功率[万分比]
    public int CarryExp; // 物品携带经验

    public static List<RefItem> refineStone = Lists.newArrayList();

    @Override
    public boolean Assert() {
        // if (!RefAssert.inRef(this.RewardList, RefReward.class, 0)) {
        // return false;
        // }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }

    public static List<RefItem> getRefineStoneList() {
        return refineStone;
    }
}
