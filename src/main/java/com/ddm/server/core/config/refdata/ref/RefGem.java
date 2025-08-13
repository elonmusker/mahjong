package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.Attribute;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author blade
 */
public class RefGem extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 宝石等级
    public int Material;// 材料数量
    public int ATK;// 攻击
    public int MaxHP;// 生命
    public int DEF;// 物防
    public int RGS;// 魔防
    public int Hit;// 命中
    public int Dodge;// 闪避
    public int Critical;// 暴击
    public int Tenacity;// 抗暴

    public int getValue(Attribute attr) {
        switch (attr) {
        case ATK:
            return this.ATK;
        case MaxHP:
            return this.MaxHP;
        case DEF:
            return this.DEF;
        case RGS:
            return this.RGS;
        case Hit:
            return this.Hit;
        case Dodge:
            return this.Dodge;
        case Critical:
            return this.Critical;
        case Tenacity:
            return this.Tenacity;
        default:
            return 0;
        }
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
