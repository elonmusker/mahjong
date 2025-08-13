package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.Achievement.AchievementType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

/**
 * 
 * 
 *
 */
public class RefRecharge extends RefBaseGame {
    @RefField(iskey = true)
    public String id; // ID号
    public int Price; // 价格/人民币
    public int First; // 首冲获得的钻石数量
    public int Crystal; // 首冲之后获得钻石数量
    public int VipExp; // 获得的VIP经验
    public AchievementType RebateAchievement; // 返利对应的每日任务
    public int RebateDays; // 月卡年卡返利天数
    public int RepurchaseDaysLimit; // 再次购买时间限制
    public int CostFreeCount; // 赠送数量
    public String Icon; // 条目Icon（读取Icon表）
    public String BgTexture;// 条目背景图
    public String Title; // 标题
    public String ContentBefore; // 说明
    public String ContentAfter; // 说明
    public String LimitDesc; // 限制说明
    public String ThridProductId; // 第三方的产品id

    @RefField(isfield = false)
    public static List<Integer> rechargePrice = Lists.newArrayList();

    @RefField(isfield = false)
    private Map<String, String> _thirdProductId;

    public String getThridProductId(String chennal) {
        String idString = _thirdProductId.get(chennal);
        return idString == null ? "" : idString;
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
