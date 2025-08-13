package com.ddm.server.business.global.mjbase;

/**
 * 麻将特殊结算(记录)
 * 
 * @author Huaxing
 *
 */
public class MJCalcEnum {

	public static enum ZJJH_CalcEnum {
		Not(0), //
		
		DDHu(1),//对对胡
		DaDuiPeng(2),//大对碰
		HHDDHu(3),//豪华对对胡
		QingYiSe(4),//清一色
		QiaoXiang(5),//单吊
		LuanFeng(6),//乱风
		CS_Tou(7),//财神头
		SC_Ke(8),//三财一刻
		Not_Jin(9),//无财
		Cai_Gui1(10),
		Cai_Gui2(11),
		Cai_Gui3(12),
		SSBK(13),//十三不靠
		SSBK_Qing(14),//十三不靠清
		Hu(15),//胡
		QQR(16),//胡
		
		GangBao(17),//杠爆
		GSKH(18),//杠上开花
		HDLY(19),//海底捞月
		DiHu(20),//地胡
		TianHu(21),
		Normal(22),//正确
		QGH(23),
		;
		private int value;

		private ZJJH_CalcEnum(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}
	
	
	public static enum HBYX_CalcEnum {
		Not(0),//没胡
		QYS(1),//清一色
		HHDDHu(1),//完美对对
		HGang(1),//花杠
		HDLY(1),//海底捞月
		DDHu(12),//对对胡
		Hu(3),//胡
		;
		private int value;

		private HBYX_CalcEnum(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}
	
	public static enum YG_CalcEnum {
		Not(0),//没胡
		FB(15),//飞宝
		SBFL(40),//四宝飞龙
		HGang(2),//花杠
		;
		private int value;

		private YG_CalcEnum(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}
	
}
