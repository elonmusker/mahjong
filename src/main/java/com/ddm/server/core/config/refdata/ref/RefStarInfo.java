package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author blade
 */
public class RefStarInfo extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // 唯一ID
    public int Attribute;// 属性加成
    public int Gold;// 消耗金币
    public int Material;// 消耗材料

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }

}
