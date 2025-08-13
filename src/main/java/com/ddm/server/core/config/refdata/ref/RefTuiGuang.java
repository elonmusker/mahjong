package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

public class RefTuiGuang extends RefBaseGame {

    @RefField(iskey = true)
    public int id; // 唯一ID
    public String name;
    public int roomCard;
    public int playerNum;
	
	@Override
	public boolean Assert() {
		// TODO Auto-generated method stub
		return true;
	}

	@Override
	public boolean AssertAll(RefContainer<?> all) {
		// TODO Auto-generated method stub
		return true;
	}

}
