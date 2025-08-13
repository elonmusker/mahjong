package com.ddm.common.cenum.mj;

public class MJHuEnum {
	public static enum MJ_QiangJin{
		NORMAL(1),
		FZMJ(2),
		
		;
		private int value;
		private MJ_QiangJin(int value) {this.value = value;}
		public int value() {return value;}
		public static MJ_QiangJin valueOf(int value) {
			for (MJ_QiangJin flow : MJ_QiangJin.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_QiangJin.FZMJ;
		}
	};
	
	
	public static enum MJ_YouJin{
		PTMJ(1),
		XYMJ(2),
		;
		private int value;
		private MJ_YouJin(int value) {this.value = value;}
		public int value() {return value;}
		public static MJ_YouJin valueOf(int value) {
			for (MJ_YouJin flow : MJ_YouJin.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_YouJin.PTMJ;
		}
	};
	
	
	public static enum MJ_DDHu{
		XDDHu(1),
		HHDDHu(2),
		
		;
		private int value;
		private MJ_DDHu(int value) {this.value = value;}
		public int value() {return value;}
		public static MJ_DDHu valueOf(int value) {
			for (MJ_DDHu flow : MJ_DDHu.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return MJ_DDHu.XDDHu;
		}
	};

}
