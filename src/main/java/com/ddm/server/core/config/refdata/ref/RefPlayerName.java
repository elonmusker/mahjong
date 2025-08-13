package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author blade
 */
public class RefPlayerName extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // 卡牌ID
    public String PrefixName; // 称谓
    public String MidName; // 形容
    public String SuffixName; // 名称

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
