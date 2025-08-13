package com.ddm.server.business.global.mjbase;

public class MJCardEnum {
	public static enum MJCardType {
		Not(0), //
		JBCard(1), // 基本牌型
		JCard(2), // 箭牌
		FCard(3), // 风牌
		HuaCard(4), // 花牌
		;
		private int value;

		private MJCardType(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static MJCardType valueOf(int value) {
			for (MJCardType flow : MJCardType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJCardType.Not;
		}
	};
	
	public static enum ChangeEnum {
		Reverse,	//逆序交换
		Order,		//顺序交换
		Opposite,	//相对交换
	}
	
	public static enum MJOpType {
		Not(0), 	// 空
		AnKe(1),	// 暗刻
		Peng(2), 	// 碰
		Gang(3), 	// 补杠
		JieGang(4), // 接杠
		AnGang(5), 	// 暗杠
		
		
		;
		private int value;

		private MJOpType(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static MJOpType valueOf(int value) {
			for (MJOpType flow : MJOpType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJOpType.Not;
		}
	};
	
	
	public static enum XMMJPoint {
		Not(0), // 空
		
		JBAnKe(1), 		// 基本暗刻牌型
		JBGang(2), 		// 基本明杠牌型
		JBAnGang(3), 	// 基本暗杠牌型
		
		JPeng(1), 	// 箭碰牌
		JAnKe(2), 	// 箭暗刻牌
		JGang(3), 	// 箭明杠牌
		JAnGang(4), // 箭暗杠牌
		
		FPeng(1), 	// 风碰牌
		FAnKe(2), 	// 风暗刻牌
		FGang(3), 	// 风明杠牌
		FAnGang(4), 	// 风暗杠牌	
		
		JinCard(1),		// 金牌
		FlowerCard(1),	// 花牌
		CXQD(8),		// 春夏秋冬
		MLZJ(8),		// 梅兰竹菊
		AllFlower(16),	// 全部
		
		BuGang(2),		// 补杠
		Gang(2),		// 明杠
		AnGang(3),		// 暗杠
		CX(1),			// 春夏
		CXQ(2),			// 春夏秋
		CXQMLZ(6),		// 春夏秋梅兰竹
		CXQDM(9),		// 春夏秋冬梅
		
		
		DanYou(4),
		ShuangYou(8),
		SanYou(12),
		TianHu(4),
		SanJinDao(4),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		QiangJin(4),
		
		
		;
		private int value;

		private XMMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static XMMJPoint valueOf(int value) {
			for (XMMJPoint flow : XMMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return XMMJPoint.Not;
		}
	}

	public static enum FZMJPoint {
		Not(0), // 空
		CXQD(6),		// 春夏秋冬
		MLZJ(6),		// 梅兰竹菊
		QingYiSe(240),
		HunYiSe(120),
		JinLong(120),
		JinQue(60),
		WHuaWGang(30),
		YiZhangHua(15),
		TianHu(30),
		QiangJin(30),
		SanJinDao(40),
		PingHu(0),
		ZiMo(0),
		;
		private int value;

		private FZMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static FZMJPoint valueOf(int value) {
			for (FZMJPoint flow : FZMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return FZMJPoint.Not;
		}
	}
	
	public static enum QZMJPoint {
		Not(0), // 空
		CXQD(6),		// 春夏秋冬
		MLZJ(6),		// 梅兰竹菊
		DanYou(3),
		DanYouPint(0),
		ShuangYou(6),
		ShuangYouPint(0),
		SanYou(9),
		SanYouPint(0),
		TianHu(4),
		SanJinDao(3),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		;
		private int value;

		private QZMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static QZMJPoint valueOf(int value) {
			for (QZMJPoint flow : QZMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return QZMJPoint.Not;
		}
	}
	

	public static enum ZZMJPoint {
		Not(0), // 空
		DanYou(4),
		ShuangYou(8),
		SanYou(16),
		TianHu(3),
		SanJinDao(3),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		QiangJin(2),
		
		
		;
		private int value;

		private ZZMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static ZZMJPoint valueOf(int value) {
			for (ZZMJPoint flow : ZZMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return ZZMJPoint.Not;
		}
	}

	
	public static enum PTMJPoint {
		Not(0), // 空	
		DanYou(4),
		ShuangYou(8),
		SanYou(16),
		TianHu(4),
		SanJinDao(2),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		QiangJin(2),
		;
		private int value;

		private PTMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static PTMJPoint valueOf(int value) {
			for (PTMJPoint flow : PTMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return PTMJPoint.Not;
		}
	}

	
	public static enum NDMJPoint {
		Not(0), // 空	
		PingHu(2),//平胡
		ZiMo(4),//自摸
		DDHu(4),//对对胡
		SanJinDao(10),//三金倒
		SiJinDao(20),//四金倒
		DiHu(20),//地胡
		TianHu(20),//天胡
		JinQue(20),//金雀
		JinLong(30),//金龙
		QingYiSe(40),//清一色
		JinGang(100),//金杠
		;
		private int value;

		private NDMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static NDMJPoint valueOf(int value) {
			for (NDMJPoint flow : NDMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return NDMJPoint.Not;
		}
	}

	
	public static enum NPMJPoint {
		Not(0), // 空	
		PingHu(1),//平胡
		ZiMo(2),//自摸	
		TianHu(8),//天胡
		DDHu(8),//对对胡
		XDDHu(6),//小对对胡
		DiHu(12),//地胡
		QingYiSe(10),//清一色
		;
		private int value;

		private NPMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static NPMJPoint valueOf(int value) {
			for (NPMJPoint flow : NPMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return NPMJPoint.Not;
		}
	}
	
	
	public static enum SSMJPoint {
		Not(0), // 空
		CXQD(6),		// 春夏秋冬
		MLZJ(6),		// 梅兰竹菊
		DanYou(3),
		DanYouPint(0),
		ShuangYou(6),
		ShuangYouPint(0),
		SanYou(9),
		SanYouPint(0),
		TianHu(4),
		SanJinDao(3),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		;
		private int value;

		private SSMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static SSMJPoint valueOf(int value) {
			for (SSMJPoint flow : SSMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SSMJPoint.Not;
		}
	}


	public static enum NAMJPoint {
		Not(0), // 空
		CXQD(6),		// 春夏秋冬
		MLZJ(6),		// 梅兰竹菊
		DanYou(3),
		DanYouPint(0),
		ShuangYou(6),
		ShuangYouPint(0),
		SanYou(9),
		SanYouPint(0),
		TianHu(4),
		SanJinDao(3),
		PingHu(1),
		QGH(2),
		ZiMo(2),
		;
		private int value;

		private NAMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static NAMJPoint valueOf(int value) {
			for (NAMJPoint flow : NAMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return NAMJPoint.Not;
		}
	}

	public static enum SMMJPoint {
		Not(0), // 空			
		QingYiSe(18),//清一色
		JinLong(15),
		JinQue(13),
		SanJinDao(8),
		DanYou(8),
		WuShuiHu(8),
		TianHu(8),//天胡
		PingHu(1),//平胡
		ZiMo(2),//自摸	
		
		
		
		
		
		
		;
		private int value;

		private SMMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}

		public static SMMJPoint valueOf(int value) {
			for (SMMJPoint flow : SMMJPoint.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SMMJPoint.Not;
		}
	}

	
	public static enum NPGZMJPoint {
		Not(0), // 空	
		PingHu(1),//平胡
		ZiMo(2),//自摸	
		TianHu(8),//天胡
		DDHu(8),//对对胡
		XDDHu(6),//小对对胡
		DiHu(12),//地胡
		QingYiSe(10),//清一色
		;
		private int value;

		private NPGZMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}

	public static enum ZJJHMJPoint {
		Not(0), // 空	
		SCYK(6),
		CST(5),
		
		
		;
		private int value;

		private ZJJHMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}

	/**
	 * 余干麻将
	 * @author Administrator
	 *
	 */
	public static enum YGMJPoint {
		Not(0), // 空	
		PP_DD(16),//碰碰胡单吊-系列
		DD_Not(8),//无宝对对胡-系列
		QX_SSL_Jin(4),//带宝七星十三烂-系列
		DD_Jin(2),//带宝七对
		Normal(1),//带宝平胡
		DiHu(5),//地胡
		TianHu(5),// 天胡
		SBFL(40),//四宝飞龙
		FB(5),//飞宝
		AnGang(2),//暗杠
		Gang(1),//杠
		;
		private int value;

		private YGMJPoint(int value) {
			this.value = value;
		}

		public int value() {
			return value;
		}
	}

	
}
