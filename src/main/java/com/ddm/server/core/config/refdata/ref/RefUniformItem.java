package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 * 物品总表定义
 * 
 * 
 */
public class RefUniformItem extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 统一物品ID
    public PrizeType Type; // 物品类型, 若物品无ID,则填0
    public int ItemID; // ItemID 指向对应的表中的ID
    public String Name;// 物品名称
    public int Price; // 售价(出售给系统的价格)
    public int RecoveryReward; // 回收
    public int Quality;

    @Override
    public boolean Assert() {
//        if (Type == PrizeType.Equip) {
//            if (Price != 0) {
//                CommLogD.error(String.format("UniformID=%s的类型为装备，不能配置出售价格，如需价格请配置在对应的Equip表中", id));
//                return false;
//            }
//        }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
