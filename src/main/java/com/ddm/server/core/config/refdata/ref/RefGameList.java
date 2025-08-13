package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

public class RefGameList extends RefBaseGame {
    @RefField(iskey = true)
    public int id; // // ID潜规则
    public String gameName; // 游戏名称
    public String gameType; // 游戏类型
    public String region; // 所属地区
    public String imgUrl;//图片地址
    public int sortNum;//显示排序
    public int isOpen;//是否已开放
        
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
