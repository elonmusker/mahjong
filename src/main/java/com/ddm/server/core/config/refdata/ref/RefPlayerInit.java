package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author blade
 */
public class RefPlayerInit extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 等级
    public int GmLevel; // gm权限, 一般要求大于200
    public int VipLevel; // VIP等级
    public int Level; // 队伍等级
    public int Crystal; // 钻石
    public int Gold; // 金币
    public int RoomCard; // 水晶

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
