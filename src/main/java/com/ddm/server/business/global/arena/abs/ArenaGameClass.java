package com.ddm.server.business.global.arena.abs;

import com.ddm.common.cenum.ArenaEnum.FormatTypeEnum;
import com.ddm.server.business.global.arena.FixedSetArena;
import com.ddm.server.business.global.arena.SetOutArena;
import com.ddm.server.business.global.arena.ShiftPosArena;

public class ArenaGameClass {
	/**
	 * 获取赛事类名称
	 * 
	 * @param gameType
	 * @return
	 */
	public static Class<?> getClassName(FormatTypeEnum fTypeEnum) {
		Class<?> className = FixedSetArena.class;
		switch (fTypeEnum) {
		case FixedSet:
			className = FixedSetArena.class;
			break;
		case SetOut:
			className = SetOutArena.class;
			break;
		case ShiftPos:
			className = ShiftPosArena.class;
			break;
		default:
			break;
		}
		return className;

	}

}
