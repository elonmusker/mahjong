package com.ddm.common.cenum.mj;

public class MJCEnum {
	public static enum MJCardCfg {
		NOT(0), WANG(1), // 万
		TIAO(2), // 条
		TONG(3), // 筒
		FENG(4), // 风
		JIAN(4), // 箭 （白板 发财）
		ZHONG(4), // 红中
		FA(4), // 发
		BAI(4), // 白
		HUA(5) // 花
		;
		private int value;

		private MJCardCfg(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};

	public static enum MJCType {
		NOT, KE, SHUN, DUIZI,
	}

	/**
	 * 麻将胡的动作类型，自摸和平胡
	 */
	public static enum MJHuOpType {
		ZiMo, PingHu, DanDiao, TianHu, QGHu, DiHu, GSKH
	}

	public enum LYMJState {
		BuHuaState(0), // 补花开始
		BuHuaEnd(1), // 补花结束

		;
		private int value;

		private LYMJState(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static LYMJState valueOf(int value) {
			for (LYMJState flow : LYMJState.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return LYMJState.BuHuaState;
		}
	}

	/**
	 * 十三幺，查牌 0：不能查牌，1：提示查牌，2：玩家选择查牌，3：玩家取消查牌
	 *
	 * @author Huaxing
	 *
	 */
	public enum SSYSeeState {
		// 不能查牌
		No(0),
		// 提示查牌
		Allow(1),
		// 玩家明查牌
		See(2),
		// 玩家暗查牌
		AnSee(3),;
		private int value;

		private SSYSeeState(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static SSYSeeState valueOf(int value) {
			for (SSYSeeState flow : SSYSeeState.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return SSYSeeState.No;
		}
	}

	public static enum OpAType {
		Not(0), // 空操作
		Hu(1), // 胡
		Peng(2), // 碰
		Gang(3), // 补杠
		JieGang(4), // 接杠
		AnGang(5), // 暗杠
		Chi(6), // 吃
		Out(7), // 出牌
		Pass(8), // 过
		QiangGangHu(9), // 抢杠胡
		BuHua(10), // 补花
		DanYou(11), // 单游
		ShuangYou(12), // 双游
		SanYou(13), // 三游
		DDHu(24), // 对对胡
		TianHu(25), // 天胡
		PingHu(26), // 平胡
		Ting(27), // 听
		HunYiSe(32), // 混一色
		QingYiSe(33), // 清一色
		DiHu(39), // 地胡
		DaDuiPeng(41), // 大对碰
		DanDiao(42), // 单吊
		HHDDHu(43), // 豪华对对胡
		DaSanYuan(44), // 大三元
		QYS_DanDiao(45), // 清一色单吊
		QYS_DaDuiPeng(46), // 清一色大对碰
		QYS_DDHu(47), // 清一色对对胡
		QYS_HHDDHu(48), // 清一色豪华对对胡
		QYS_QGH(49), // 清一色轻抢杠胡
		QYS_DaSanYuan(50), // 清一色大三元
		SanJinYou(51), // 三金游
		BT_DDHu(52), // 爆头对对胡
		LuanFeng(53), // 乱风
		CS_Tou(54), // 财神头
		SC_Ke(55), // 三财一刻
		Not_Jin(56), // 无财
		Cai_Gui1(57), Cai_Gui2(58), Cai_Gui3(59),;
		private int value;

		private OpAType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

	};

	public static enum OpType {
		Not(0), // 空操作
		Hu(1), // 胡
		Peng(2), // 碰
		Gang(3), // 补杠
		JieGang(4), // 接杠
		AnGang(5), // 暗杠
		Chi(6), // 吃
		Out(7), // 出牌
		Pass(8), // 过
		QiangGangHu(9), // 抢杠胡
		BuHua(10), // 补花
		DanYou(11), // 单游
		ShuangYou(12), // 双游
		SanYou(13), // 三游
		QiangJin(14), // 抢金
		SanJinDao(15), // 三金倒
		SQPass(16), // 过去
		SiJinDao(17), // 四金 天杠
		WuJinDao(18), // 五金
		LiuJinDao(19), // 六金
		See(20), // 明查
		AnSee(21), // 暗查
		ShiSanYao(22), // 十三幺
		TingYouJin(23), // 听游金
		DDHu(24), // 对对胡 七对
		TianHu(25), // 天胡
		PingHu(26), // 平胡
		Ting(27), // 听
		JinQue(28), // 金雀
		JinLong(29), // 金龙
		YiZhangHua(30), // 一张花
		WHuaWGang(31), // 无花无杠
		HunYiSe(32), // 混一色
		QingYiSe(33), // 清一色
		GuangYou(34), // 明游
		JinGang(38), // 金杠
		DiHu(39), // 地胡
		XDDHu(40), // 小对对胡
		DaDuiPeng(41), // 大对碰 碰碰胡
		DanDiao(42), // 单吊
		HHDDHu(43), // 豪华对对胡
		DaSanYuan(44), // 大三元
		QYS_DDHu(47), // 清一色对对胡
		QYS_HHDDHu(48), // 清一色豪华对对胡
		SanJinYou(51), // 三金游
		LuanFeng(53), // 乱风
		CS_Tou(54), // 财神头
		SC_Ke(55), // 三财一刻
		SSBK(56), // 十三不靠
		SSBK_Qing(57), // 十三不靠清
		Check_QYS(58), // 检查-清一色
		MenZi(59), // 门子 不求人
		ChiLiang(60), // 吃亮
		GSKH(61), // 杠上开花

		BuQiuR(62), // 不求人 胡牌
		NiuPai(63), // 扭牌
		KouTing(65), // 扣听
		HaiDiLao(66), // 海底捞
		QingLong(67), // 青龙
		SanAnKe(68), // 三暗刻
		TingKan(69),// 听牌看牌
		;
		private int value;

		private OpType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static OpType valueOf(int value) {
			for (OpType flow : OpType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return OpType.Out;
		}

	};

	public enum HuType {
		NotHu(0), // 没胡
		ZiMo(1), // 自摸
		QGH(2), // 抢杠胡
		FHZ(3), // 4红中
		SanJinDao(4), // 三金倒
		DanYou(5), // 单游
		ShuangYou(6), // 双游
		SanYou(7), // 三游
		QiangJin(8), // 抢金
		SiJinDao(9), // 四金
		WuJinDao(10), // 五金
		LiuJinDao(11), // 六金
		ShiSanYao(12), // 十三幺
		DDHu(13), // 对对胡
		TianHu(14), // 天胡
		PingHu(15), // 平胡
		JinQue(16), // 金雀
		JinLong(17), // 金龙
		YiZhangHua(18), // 一张花
		WHuaWGang(19), // 无花无杠
		HunYiSe(20), // 混一色
		QingYiSe(21), // 清一色
		JinGang(25), // 金杠
		DiHu(26), // 地胡
		XDDHu(27), // 小对对胡
		DaDuiPeng(28), // 大对碰
		DaSanYuan(29), // 大三元
		SanJinYou(30), // 三金游
		DianPao(31), // 点炮
		DanDiao(32), // 单吊
		LuanFeng(33), // 乱风
		CS_Tou(34), // 财神头
		SC_Ke(35), // 三财一刻
		SSBK(36), // 十三不靠
		SSBK_Qing(37), // 十三不靠清
		PiHu(38), // 屁胡
		MenZi(39), // 门子
		JieDao(40), // 接刀
		GSKH(41), // 杠上开花

		BuQiuR(42), // 不求人 胡牌
		KouTing(43), // 扣听
		HaiDiLao(44), // 海底捞
		QingLong(45), // 青龙
		SanAnKe(46), // 三暗刻
		ZhuoPao(47), // 捉炮
		ShouBaYi(48),// 手把一
		;
		private int value;

		private HuType(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static HuType valueOf(int value) {
			for (HuType flow : HuType.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return HuType.NotHu;
		}
	}

	// 特殊胡法操作
	public static enum OpHuEnum {
		Not(0), Not_Jin(1), // 没金
		Cai_Gui(2), // 财归（金归位）
		Jin(3),;
		private int value;

		private OpHuEnum(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	}

	public static enum ReturnHuEnum {
		Not(0), // 没有胡
		Normal(1), // 正常
		Not_Jin(2), // 没金
		Cai_Gui3(3), // 财归（金归位）
		Cai_Gui2(4), // 财归（金归位）
		Cai_Gui1(5), // 财归（金归位）
		CST_HDDH_Cui2(6), // 财神头
		DanDiao(7), // 单吊

		PP_DD(8), // 碰碰 单吊
		PP_Jin(9), // 碰碰金
		PP_Not(10), // 碰碰没金

		QX_SSL_Jin(11), // 余干 七星十三烂，金
		QX_SSL_Not(12), // 余干 七星十三烂，没金

		SSL_Jin(13), // 余干 十三烂，金
		SSL_Not(14), // 余干 十三烂，没金

		DD_Jin(15), // 余干 对对胡，金
		DD_Not(16), // 余干 对对胡，没金
		TianHu(17), // 天胡
		DiHu(18), // 地胡
		QGH(19), // 抢杠胡
		GSKH(20), // 杠上开花

		Bian_Hu(21), // 边胡
		Kan_Hu(22), // 坎胡
		Diao_Hu(23), // 吊胡

		QYS_Bian_Hu(24), // 清一色，边胡
		QYS_Kan_Hu(25), // 清一色，坎胡
		QYS_Diao_Hu(26), // 清一色，吊胡
		QYS_Long(27), // 清一色，龙

		SanAnKe_QD(28), // 三暗刻
		BuQiuR_QD(29),// 不求人
		DanDiao_Jin(30),//单吊宝牌
		;
		private int value;

		private ReturnHuEnum(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static ReturnHuEnum valueOf(int value) {
			for (ReturnHuEnum flow : ReturnHuEnum.values()) {
				if (flow.value() == value) {
					return flow;
				}
			}
			return ReturnHuEnum.Not;
		}

	}

	/**
	 * 龙岩麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum LYMJCfg {
		J_Y, // 有金必游
		F_B,// 庄家翻倍

		;
	};

	/**
	 * 厦门麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum XMMJCfg {
		// D_P, //大牌
		// GenDa,
		// J_P_H,//有金不平胡
		// S_J_Y,//双金必游
		// LianZhuang,//连庄翻倍
		// KeShui,//刻算水
		// H_G, //花杠
		;

		public static enum XMMJDP {
			NotZi, Zi,
		}

		public static enum XMMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
		};

		public static enum XMMJDiFen {
			Zhuang(16), Xian(8),;
			private int value;

			private XMMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

		public static enum XMMJBeiShu {
			BS4(4), BS5(5), BS8(8),;
			private int value;

			private XMMJBeiShu(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static XMMJBeiShu valueOf(int value) {
				for (XMMJBeiShu flow : XMMJBeiShu.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return XMMJBeiShu.BS4;
			}
		}
	};

	/**
	 * 福州麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum FZMJCfg {
		HuaPai, // 有花牌
		JinLong, // 金龙
		QHYiSe, // 清混一色
		DanJinNotPingHu, // 单吊剩金不平胡
		JinQueNotPingHu,// 金雀开口不平胡
		;
		public static enum FZMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
			DanShuang;// 放胡双倍单赔

		};

		public static enum FZMJDiFen {
			Yi(1), Er(2), Wu(5),;
			private int value;

			private FZMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static FZMJDiFen valueOf(int value) {
				for (FZMJDiFen flow : FZMJDiFen.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return FZMJDiFen.Yi;
			}
		}
	};

	/**
	 * 泉州麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum QZMJCfg {
		LianZhuang, // 连庄 加5翻
		ShuangJin, // 双金
		GuangYou, // 光游
		HuaGang, // 花杠
		DanJin, // 单金
		DianPao,// 点炮
		;
		public static enum QZMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
		};

		public static enum QZMJDiFen {
			Zhuang(10), Xian(5),;
			private int value;

			private QZMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static QZMJDiFen valueOf(int value) {
				for (QZMJDiFen flow : QZMJDiFen.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return QZMJDiFen.Zhuang;
			}
		}

	};

	/**
	 * 漳州麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum ZZMJCfg {
		LianZhuang,// 连庄

		;
		public static enum ZZMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
			WuDianPao,// 点炮
		};

		public static enum ZZMJDiFen {
			Z1X1(1, 1), Z2X1(2, 1), Z3X2(3, 2),;
			private int zhuang;
			private int xian;

			private ZZMJDiFen(int zhuang, int xian) {
				this.zhuang = zhuang;
				this.xian = xian;
			}

			public int getZhuang() {
				return this.zhuang;
			}

			public int getXian() {
				return this.xian;
			}

			public static ZZMJDiFen valueOf(int value) {
				for (ZZMJDiFen flow : ZZMJDiFen.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return ZZMJDiFen.Z2X1;
			}
		}

	};

	/**
	 * 莆田麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum PTMJCfg {
		PingHu, // 平胡
		LianZhuangJiaFen, // 连庄
		BaiBanTiJin,// 白板替金
		;

		public static enum PTMJDiFen {
			DiFen(0),;
			private int value;

			private PTMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

	};

	/**
	 * 宁德麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum NDMJWf {
		Quan, // 放胡全赔
		Dan, // 放胡单赔
		;
		public static NDMJWf valueOf(int value) {
			for (NDMJWf flow : NDMJWf.values()) {
				if (flow.ordinal() == value) {
					return flow;
				}
			}
			return NDMJWf.Quan;
		}

		public static enum NDMJDiFen {
			diFen(1),;
			private int value;

			private NDMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

	};

	/**
	 * 南平麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum NPMJCfg {
		;

		public static enum NPMJWf {

			;

		}

		public static enum NPMJDiFen {
			diFen(1),;
			private int value;

			private NPMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}

	};

	/**
	 * 仙游麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum XYMJCfg {
		JinJin, // 进金
		ChiHu, // 吃胡
		LianZhuang, // 连庄
		ShuangYou,// 双游三游
		;

		public static enum XYMJZiMo {
			Fen_1(1), Fen_2(2),;
			private int value;

			private XYMJZiMo(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static XYMJZiMo valueOf(int value) {
				for (XYMJZiMo flow : XYMJZiMo.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return XYMJZiMo.Fen_1;
			}
		}

		public static enum XYMJFangGang {
			Fen_1(1), Fen_2(2), Fen_3(3),;
			private int value;

			private XYMJFangGang(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static XYMJFangGang valueOf(int value) {
				for (XYMJFangGang flow : XYMJFangGang.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return XYMJFangGang.Fen_1;
			}
		}

		public static enum XYMJDiFen {
			diFen(0),;
			private int value;

			private XYMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

	};

	/**
	 * 石狮麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum SSMJCfg {
		ShuangJin, // 双金
		GuangYou, // 光游
		HuaGang, // 花杠
		DianPao,// 点炮
		;
		public static enum SSMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
		};

		public static enum SSMJDiFen {
			Zhuang(2), Xian(1),;
			private int value;

			private SSMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

	};

	/**
	 * 南安麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum NAMJCfg {
		LianZhuang, // 连庄 加5翻
		ShuangJin, // 双金
		GuangYou, // 光游
		HuaGang, // 花杠
		DanJin, // 单金
		DianPao,// 点炮
		;
		public static enum NAMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
		};

		public static enum NAMJDiFen {
			Zhuang(10), Xian(5),;
			private int value;

			private NAMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

		}

	};

	/**
	 * 三明麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum SMMJCfg {
		PingHu,;

		public static enum SMMJWf {

			;

		}

		public static enum SMMJDiFen {
			diFen(1),;
			private int value;

			private SMMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}

	};

	/**
	 * 红中麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum HZMJCfg {
		QiDui, SiHzQm,

		;
		public static enum HZMJWf {
			Quan, // 放胡全赔
			Dan, // 放胡单赔
		};

		public static enum HZZhuaMa {
			TwoMa, FourMa, SixMa, Ymqz, Yzdm,
		};

		public static enum HZMJDiFen {
			DiFen(1),;
			private int value;

			private HZMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}
	};

	/**
	 * 莆田13张
	 *
	 * @author Administrator
	 *
	 */
	public static enum PT13MJCfg {
		PingHu, // 平胡
		LianZhuangJiaFen, // 连庄
		QiangGangHu,// 抢杠胡
		;

		public static enum PT13MJDiFen {
			DiFen(0),;
			private int value;

			private PT13MJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}

	};

	/**
	 * 血战到底
	 *
	 * @author Administrator
	 *
	 */
	public static enum XZDDMJCfg {
		PingHu, // 平胡
		LianZhuangJiaFen, // 连庄
		QiangGangHu,// 抢杠胡
		;

		public static enum XZDDMJDiFen {
			DiFen(0),;
			private int value;

			private XZDDMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}

	};

	/**
	 * 南平光泽麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum NPGZMJCfg {
		ZhaMa159, // 扎码159
		ZhaMaYaZhu, // 扎码押注
		;

		public static enum NPGZZhaMa {
			Not, TwoMa, FourMa, SixMa,

		};

		public static enum NPGZMJDiFen {
			DiFen(0),;
			private int value;

			private NPGZMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}
		}

	};

	/**
	 * 浙江金华麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum ZJJHMJCfg {

		;
		public static enum ZJJHMJWf {
			KaiFang, // 开放
			BuKaiFang, // 不开放
		};

		public static enum ZJJHMJDiFen {
			DiFen_3(3), DiFen_4(4),

			;
			private int value;

			private ZJJHMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static ZJJHMJDiFen valueOf(int value) {
				for (ZJJHMJDiFen flow : ZJJHMJDiFen.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return ZJJHMJDiFen.DiFen_3;
			}

		}

	};

	/**
	 * 湖北阳新麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum HBYXMJCfg {
		LZFB, // 亮中发白
		SKFF, // 四口翻翻 吃、碰、杠了4次以后翻倍，发财晃、红中晃下 为“三口翻番”
		QJQD, // 清金七对
		HHDD, // 豪华对对
		KCBP, // 可吃宝牌
		KQBH, // 可抢宝胡
		GSKH, // 杠上开花
		JZMH, // 仅自摸胡
		JDPS,// 仅点炮输

		;
		public static enum HBYXMJWf {
			YX, // 阳新晃
			Hong, // 红中晃
			Fa, // 发财晃
		};

		public static enum HBYXMJFengD {
			FengD_4(4), // 4倍
			FengD_8(8), // 8倍
			FengD_16(16),; // 16倍
			private int value;

			private HBYXMJFengD(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static HBYXMJFengD valueOf(int value) {
				for (HBYXMJFengD flow : HBYXMJFengD.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return HBYXMJFengD.FengD_4;
			}

		};

		public static enum HBYXMJDiFen {
			DiFen_1(1), DiFen_2(2), DiFen_3(3), DiFen_5(5),

			;
			private int value;

			private HBYXMJDiFen(int value) {
				this.value = value;
			}

			public int value() {
				return this.value;
			}

			public static HBYXMJDiFen valueOf(int value) {
				for (HBYXMJDiFen flow : HBYXMJDiFen.values()) {
					if (flow.ordinal() == value) {
						return flow;
					}
				}
				return HBYXMJDiFen.DiFen_1;
			}
		}

	};

	/**
	 * 青岛麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum QDMJCfg {
		// LZFB, // 亮中发白
		// SKFF, // 四口翻翻 吃、碰、杠了4次以后翻倍，发财晃、红中晃下 为“三口翻番”
		// QJQD, // 清金七对
		// HHDD, // 豪华对对
		// KCBP, // 可吃宝牌
		// KQBH, // 可抢宝胡
		// GSKH, // 杠上开花
		// JZMH, // 仅自摸胡
		// JDPS,// 仅点炮输

		;
		public static enum QDMJWf {
			WuLaiZi, // 无赖子
			LaiZi, // 有赖子
		};
	};

	/**
	 * 余干麻将
	 *
	 * @author Administrator
	 *
	 */
	public static enum YGMJCfg {
		TPKP,// 听牌看牌
		;
		// 余干麻将玩法
		public static enum YGMJWf {
			JBF, // 见宝飞
			DBH, // 带宝胡

		};
	};

	/**
	 * 扣牌麻将
	 *
	 * @author Administrator
	 *
	 */
	/**
	 * 可选玩法
	 *
	 * @author Administrator
	 *
	 */
	public static enum KPMJCfg {
		Feng, // 风牌
		KouPai, // 扣牌
		;
		// 余干麻将玩法
		public static enum KPMJWf {

		};

		// 扣牌麻将-胡类型
		public static enum KPMJZhuangType {
			Lian, // 连庄
			Not, // 不连庄
		};

		// 扣牌麻将-胡类型
		public static enum KPMJHuType {
			ZiMo, // 自摸
			DianPao, // 点炮
		};

	};

}
