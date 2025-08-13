package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.Attribute;
import com.ddm.common.cenum.EquipPos;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

/**
 *
 * @author blade
 */
public class RefStrengthenType extends RefBaseGame {
    @RefField(iskey = true)
    public EquipPos id; // 唯一ID
    public Attribute StrengthenType	;//强化属性
    public Attribute GemType;//宝石强化属性



    @Override
    public boolean Assert() {
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
    
    

}
