package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.ConstEnum;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.Lists;

import java.util.ArrayList;
import java.util.List;

public class RefVipAward extends RefBaseGame {

    @RefField(iskey = true)
    public int id;
    public ConstEnum.VIPGiftType VIPGiftType;
    public int VipLV;
    public int Price;
    public int Discount;
    public ArrayList<Integer> BuyTimes;

    @RefField(isfield = false)
    public static List<RefVipAward> weeksAwards = Lists.newArrayList();

    @Override
    public boolean Assert() {

        if (this.VIPGiftType == ConstEnum.VIPGiftType.Weekly) {
            weeksAwards.add(this);
        }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
