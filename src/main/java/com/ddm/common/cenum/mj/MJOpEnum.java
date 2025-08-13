package com.ddm.common.cenum.mj;

public class MJOpEnum {
	public static enum MJ_Normal {
		NORMAL(0),;
		private int value;

		private MJ_Normal(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_Normal valueOf(int value) {
			for (MJ_Normal flow : MJ_Normal.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_Normal.NORMAL;
		}
	};

	public static enum MJ_Hu {
		PiHu_HBYX(1), PiHu_YG(2), QingLong_QD(3), SanAnKe_QD(4);
		private int value;

		private MJ_Hu(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_Hu valueOf(int value) {
			for (MJ_Hu flow : MJ_Hu.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_Hu.PiHu_HBYX;
		}
	};

	public static enum MJ_Chi {
		Not_BaiBan(1), Chi_Jin(2), Chi_Liang(3), Chi_YG(4), Chi_QD(5);
		private int value;

		private MJ_Chi(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_Chi valueOf(int value) {
			for (MJ_Chi flow : MJ_Chi.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_Chi.Not_BaiBan;
		}
	};

	public static enum MJ_Ting {
		BaiBan(1), FZMJ(2), NDMJ(3), NPMJ(4), SMMJ(5), NPGZMJ(6), ZJJHMJ(7), HBYXMJ(8), YGMJ(9), KouTing_QDMJ(10), Ting_QDMJ(11);
		private int value;

		private MJ_Ting(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_Ting valueOf(int value) {
			for (MJ_Ting flow : MJ_Ting.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_Ting.BaiBan;
		}
	};

	public static enum MJ_KaiJin {
		Not_Hua(1), JinJin(2), HBYX(3), Jin_YG(4);
		private int value;

		private MJ_KaiJin(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_KaiJin valueOf(int value) {
			for (MJ_KaiJin flow : MJ_KaiJin.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_KaiJin.Not_Hua;
		}
	};

	public static enum MJ_QingYiSe {

		QYS_DD(1), QYS_HDD(2), CHECK_QYS(3), QYS_DQ(4),;
		private int value;

		private MJ_QingYiSe(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_QingYiSe valueOf(int value) {
			for (MJ_QingYiSe flow : MJ_QingYiSe.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_QingYiSe.QYS_DD;
		}
	};

	public static enum MJ_DaDuiPeng {
		DaSanYuan(1), PPHu_YG(2), DDH_QD(3);
		private int value;

		private MJ_DaDuiPeng(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_DaDuiPeng valueOf(int value) {
			for (MJ_DaDuiPeng flow : MJ_DaDuiPeng.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_DaDuiPeng.DaSanYuan;
		}
	};

	public static enum MJ_SSBK {
		SSBK_Qing(1), SSBK_YG(2);
		private int value;

		private MJ_SSBK(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_SSBK valueOf(int value) {
			for (MJ_SSBK flow : MJ_SSBK.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_SSBK.SSBK_Qing;
		}
	};

	public static enum MJ_QiangJin {
		NORMAL(1), FZMJ(2),

		;
		private int value;

		private MJ_QiangJin(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_QiangJin valueOf(int value) {
			for (MJ_QiangJin flow : MJ_QiangJin.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_QiangJin.FZMJ;
		}
	};

	public static enum MJ_YouJin {
		PTMJ(1), XYMJ(2), ZJJHMJ(3),

		;
		private int value;

		private MJ_YouJin(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_YouJin valueOf(int value) {
			for (MJ_YouJin flow : MJ_YouJin.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_YouJin.PTMJ;
		}
	};

	public static enum MJ_DDHu {
		XDDHu(1), HHDDHu(2), QDDHu(3), HHDDHu_HBYX(4), DDHu_HBYX(5), DDHu_YG(6), DDHu_QD(7);
		private int value;

		private MJ_DDHu(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}

		public static MJ_DDHu valueOf(int value) {
			for (MJ_DDHu flow : MJ_DDHu.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_DDHu.XDDHu;
		}
	};

	public static enum MJ_HYS {
		CHECK_HYS(1), HYS_HDD_HBYX(2), HYS_QD(3);
		private int value;

		private MJ_HYS(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};

	public static enum MJ_Gang {
		MJ_PGang(1), Gang_Jin(2);
		private int value;

		private MJ_Gang(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};

	public static enum MJ_AnGang {
		AnGang_Jin(1),;
		private int value;

		private MJ_AnGang(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};

	public static enum MJ_JieGang {
		JieGang_Jin(1),;
		private int value;

		private MJ_JieGang(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};

	public static enum MJ_Peng {
		Peng_Jin(1),;
		private int value;

		private MJ_Peng(int value) {
			this.value = value;
		}

		public int value() {
			return this.value;
		}
	};
}
