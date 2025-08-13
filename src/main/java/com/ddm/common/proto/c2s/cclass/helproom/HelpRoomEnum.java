package com.ddm.common.proto.c2s.cclass.helproom;

public class HelpRoomEnum {
	
	/**
	 * 房主权限
	 * @author Huaxing
	 *
	 */
	public static enum OwnerDroitEnum {
		/**空*/
		Not(0),
		/**解散*/
		Dissolve(1),
		/**踢人*/
		KickOut(2),
		;
		private int value;
		private OwnerDroitEnum(int value) {this.value = value;}
		public int value() {return this.value;}
		public static OwnerDroitEnum valueOf(int value) {
			for (OwnerDroitEnum flow : OwnerDroitEnum.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return OwnerDroitEnum.Not;
		}
	}

	
	
	
}
