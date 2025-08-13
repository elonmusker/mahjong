package com.ddm.server.business.global.room.base;


import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.server.business.global.lymj.LYMJRoom;
import com.ddm.server.business.global.mj.fzmj.FZMJRoom;
import com.ddm.server.business.global.mj.hbyxmj.HBYXMJRoom;
import com.ddm.server.business.global.mj.hzmj.HZMJRoom;
import com.ddm.server.business.global.mj.namj.NAMJRoom;
import com.ddm.server.business.global.mj.ndmj.NDMJRoom;
import com.ddm.server.business.global.mj.npgzmj.NPGZMJRoom;
import com.ddm.server.business.global.mj.npmj.NPMJRoom;
import com.ddm.server.business.global.mj.pt13mj.PT13MJRoom;
import com.ddm.server.business.global.mj.ptmj.PTMJRoom;
import com.ddm.server.business.global.mj.qdmj.QDMJRoom;
import com.ddm.server.business.global.mj.qzmj.QZMJRoom;
import com.ddm.server.business.global.mj.smmj.SMMJRoom;
import com.ddm.server.business.global.mj.ssmj.SSMJRoom;
import com.ddm.server.business.global.mj.xmmj.XMMJRoom;
import com.ddm.server.business.global.mj.xymj.XYMJRoom;
import com.ddm.server.business.global.mj.ygmj.YGMJRoom;
import com.ddm.server.business.global.mj.zjjhmj.ZJJHMJRoom;
import com.ddm.server.business.global.mj.zzmj.ZZMJRoom;
import com.ddm.server.business.global.pk.nn.NNRoom;
import com.ddm.server.business.global.pk.pdk.PDKRoom;
import com.ddm.server.business.global.pk.sg.SGRoom;
import com.ddm.server.business.global.pk.sss.SSSRoom;
import com.ddm.server.business.global.pk.yglfl.YGLFLRoom;
import com.ddm.server.business.global.pk.zjh.ZJHRoom;
import com.ddm.server.business.global.pk.zypk.ZYPKRoom;

public class RoomClass {
	/**
	 * 获取类名称
	 * 
	 * @param gameType
	 * @return
	 */
	public static Class<?> getClassName(GameType gameType) {
		Class<?> className = null;
		switch (gameType) {
		case HZMJ:
			className = HZMJRoom.class;
			break;
		case LYMJ:
			className = LYMJRoom.class;
			break;
		case SSS:
			className = SSSRoom.class;
			break;
		case XMMJ:
			className = XMMJRoom.class;
			break;
		case NN:
			className = NNRoom.class;
			break;
		case FZMJ:
			className = FZMJRoom.class;
			break;
		case QZMJ:
			className = QZMJRoom.class;
			break;
		case ZZMJ:
			className = ZZMJRoom.class;
			break;
		case ZJH:
			className = ZJHRoom.class;
			break;
		case PDK:
			className = PDKRoom.class;
			break;
		case YGLFL:
			className = YGLFLRoom.class;
			break;
		case PTMJ:
			className = PTMJRoom.class;
			break;
		case NDMJ:
			className = NDMJRoom.class;
			break;
		case XYMJ:
			className = XYMJRoom.class;
			break;
		case NPMJ:
			className = NPMJRoom.class;
			break;
		case SSMJ:
			className = SSMJRoom.class;
			break;
		case NAMJ:
			className = NAMJRoom.class;
			break;
		case SMMJ:
			className = SMMJRoom.class;
			break;
		case PT13MJ:
			className = PT13MJRoom.class;
			break;
		case SG:
			className = SGRoom.class;
			break;
		case NPGZMJ:
			className = NPGZMJRoom.class;
			break;
		case ZJJHMJ:
			className = ZJJHMJRoom.class;
			break;
		case HBYXMJ:
			className = HBYXMJRoom.class;
			break;
		case QDMJ:
			className = QDMJRoom.class;
			break;
		case ZYPK:
			className = ZYPKRoom.class;
			break;	
		case YGMJ:
			className = YGMJRoom.class;
			break;
		default:
			break;
		}
		return className;

	}

	
	
}
