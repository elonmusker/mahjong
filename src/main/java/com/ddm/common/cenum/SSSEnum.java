package com.ddm.common.cenum;


public class SSSEnum {
	public enum SSSType {
		Not(-1,"无特殊"),
		WLong(0,"乌龙"), // 乌龙
		YDui(1,"一对"), // 一对
		LDui(2,"两对"), // 两对
		STiao(3,"三条"), // 三条
		SZi(4,"顺子"), // 顺子
		THua(5,"同花"), // 同花
		HLu(6,"葫芦"), // 葫芦
		TZhi(7,"铁支"), // 铁支
		THuaShun(8,"同花顺"), // 同花顺

		SShunZi(87,"三顺子"),//三顺子
		STongHua(88,"三同花"),//三同花
		LDuiBan(89,"六对半"),//六对半
		WDuiSanChong(90,"五对三冲"),//五对三冲
		STaoSanTiao(91,"四套三条"),//四套三条
		LGuiSanChong(92,"两对三冲"),
		CYiSe(93,"凑一色"),//凑一色
		QXiao(94,"全小"),//全小
		QDa(95,"全大"),//全大
		SFenTianXia(96,"三分天下"),//三分天下
		STongHuaShun(97,"三同花顺"),//三同花顺
		SErHuangzu(98,"十二皇族"),//十二皇族
		YTiaoLong(99,"一条龙"),//一条龙
		ZZunQinLong(100,"至尊清龙")//至尊青龙
		;
		private int value;
		private String name;
		private SSSType(int value,String name) {this.value = value; this.name = name;}
		public int value() {return this.value;}
		public String nameStr() {return this.name;}
		public static SSSType valueOf(int value) {
			for (SSSType flow : SSSType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SSSType.WLong;
		}

	}

}
