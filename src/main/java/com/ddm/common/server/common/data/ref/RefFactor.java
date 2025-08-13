package com.ddm.common.server.common.data.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author yoey
 */
public class RefFactor extends RefBase {
    @RefField(iskey = true)
    public String id; // 系数名称
    public int Value; // 系数值
    public String Remarks; // 备注

    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
