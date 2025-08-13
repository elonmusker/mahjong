package com.ddm.common.proto.c2s.cclass.yglfl;

/**
 * 余干六副里宏定义
 * @author zaf
 * **/
public class YGLFL_define {

	/**
	 * 余干六副里游戏状态
	 * @author Administrator
	 *
	 */
	public static enum YGLFL_GameStatus{
		YGLFL_GAME_STATUS_COMPAER(0), //比牌
		YGLFL_GAME_STATUS_RESULT(1), //结算
		;

		private int value;
		private YGLFL_GameStatus(int value) {this.value = value;}
		public int value() {return this.value;}

		public static YGLFL_GameStatus getGameStatus(String value) {
			String gameTypyName = value.toUpperCase();
			for (YGLFL_GameStatus flow : YGLFL_GameStatus.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return YGLFL_GameStatus.YGLFL_GAME_STATUS_COMPAER;
		}

		public static YGLFL_GameStatus valueOf(int value) {
			for (YGLFL_GameStatus flow : YGLFL_GameStatus.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return YGLFL_GameStatus.YGLFL_GAME_STATUS_COMPAER;
		}
	};

	//玩法
	public static enum YGLFL_WANFA{
		YGLFL_WANFA_JIANGLI2(0),  	//奖励两家
		YGLFL_WANFA_JIANGLI3(1),  	//奖励三家

		;
		private int value;
		private YGLFL_WANFA(int value) {this.value = value;}
		public int value() {return this.value;}

		public static YGLFL_WANFA getGameType(String value) {
			String gameTypyName = value.toUpperCase();
			for (YGLFL_WANFA flow : YGLFL_WANFA.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return YGLFL_WANFA.YGLFL_WANFA_JIANGLI2;
		}

		public static YGLFL_WANFA valueOf(int value) {
			for (YGLFL_WANFA flow : YGLFL_WANFA.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return YGLFL_WANFA.YGLFL_WANFA_JIANGLI2;
		}
	};


	//牌类型
	public static enum YGLFL_CARD_TYPE{
		YGLFL_CARD_TYPE_NOMARL(0),			//默认状态
		YGLFL_CARD_TYPE_BUCHU(1),			//不出
		YGLFL_WANFA_SINGLECARD(2), 			//单牌
		YGLFL_CARD_TYPE_DUIZI(3),  			//对子
		YGLFL_CARD_TYPE_THREE(4),  			//三张
		YGLFL_CARD_TYPE_ZHADAN(5),  		//炸弹

		;
		private int value;
		private YGLFL_CARD_TYPE(int value) {this.value = value;}
		public int value() {return this.value;}

		public static YGLFL_CARD_TYPE getGameType(String value) {
			String gameTypyName = value.toUpperCase();
			for (YGLFL_CARD_TYPE flow : YGLFL_CARD_TYPE.values()) {
				if (flow.toString().equals(gameTypyName)) {
					return flow;
				}
			}
			return YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_DUIZI;
		}

		public static YGLFL_CARD_TYPE valueOf(int value) {
			for (YGLFL_CARD_TYPE flow : YGLFL_CARD_TYPE.values()) {
				if (flow.value == value) {
					return flow;
				}
			}
			return YGLFL_CARD_TYPE.YGLFL_CARD_TYPE_DUIZI;
		}
	};
}
