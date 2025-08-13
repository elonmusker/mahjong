package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;

public class RefPractice extends RefBaseGame {
	
    @RefField(iskey = true)
    public int id; // // ID潜规则
    public String gameType;//游戏类型
    public int lv;//
    public int baseMark;//基础分
    public int min;//最小
    public int max;//最大
    public String imgName;//图片名称
    public String fontColor;//字体颜色
    public String outLineColor;//线的颜色
    public String fontSize;//字体大小
    public String outLineSize;//线的字体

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
