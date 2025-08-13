package com.ddm.common.cenum;


public class LuckDrawEnum {
	/**
	 * 抽奖的枚举
	 * @author Huaxing
	 *
	 */
	public static enum LuckDrawState {
		Not(0),
		/**未领取*/
		Unreceived(1),
		/**已领取*/
		Already_Receive(2),
		;
		private int value;
		private LuckDrawState(int value) {this.value = value;}
		public int value() {return this.value;}
		public static LuckDrawState valueOf(int value) {
			for (LuckDrawState flow : LuckDrawState.values()) {
				if (flow.value == value)
					return flow;
			}
			return LuckDrawState.Not;
		}
	}

}
