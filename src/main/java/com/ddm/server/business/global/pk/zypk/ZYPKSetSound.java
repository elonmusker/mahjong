package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_RoundPos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKRoom_SetRound;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKSet_Pos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_Backups;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Op_Player;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.ZYPK_AnNiu;
import com.ddm.common.proto.c2s.iclass.zypk.CZYPK_PlayerOp;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_PosOpCard;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_StartRound;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * 自由扑克一局游戏逻辑
 * 
 * @author zaf
 *
 */

public class ZYPKSetSound {

	protected ZYPKRoomSet set;
	protected ZYPKRoom<?> room;
	protected int roundID;
	protected int startTime;
	protected int endTime;
	protected Hashtable<Integer, ZYPKRoundPos> roundPosDict = new Hashtable<>();
	protected Op_Player opType = null; // 是否操作出牌
	protected ZYPKSetSound waitDealRound = null; // 等待接受处理的round
	protected int waitOpPos;
	private ZYPKRoom_SetRound ret;

	public ZYPKRoomSet getSet() {
		return set;
	}

	public int getWaitOpPos() {
		return waitOpPos;
	}

	public Op_Player getOpType() {
		return opType;
	}

	public void setOpType(Op_Player opType) {
		this.opType = opType;
	}


	/**
	 * 清空
	 */
	public void clear() {
		this.roundID = 1;
		this.roundPosDict.clear();
		this.waitDealRound = null;
	}

	/**
	 * 获取操作位置
	 * 
	 * @return
	 */
	public int getOpPos() {
		int ret = -1;
		for (int pos : this.roundPosDict.keySet()) {
			ret = pos;
			break;
		}
		return ret;
	}

	/**
	 * 获取这回合的操作
	 * 
	 * @return
	 */
	public ZYPKRoundPos getOpPosData() {
		ZYPKRoundPos ret = null;
		for (ZYPKRoundPos pos : this.roundPosDict.values()) {
			ret = pos;
			break;
		}
		return ret;
	}

	/**
	 * 获得前一轮
	 * 
	 * @return
	 */
	public ZYPKSetSound getPreRound() {
		if (this.roundID - 2 < 0)
			return null;
		return this.set.getHistoryRound(this.roundID - 2);
	}
	/**
	 * 结束回合
	 * @param isHu
	 */
	public void tryEndRound(boolean isHu) {
		boolean allOp = true;

		// 遍历检查是否每个人都执行完毕了
		for (ZYPKRoundPos pos : this.roundPosDict.values()) {
			if (pos.getOpType() == null) {
				allOp = false;
				break;
			}
		}
		if (allOp) {
			this.endTime = CommTime.nowSecond();
		}
	}

	/**
	 * 获取本轮信息
	 * 
	 * @param pos
	 *            位置
	 * @param isT
	 *            托管状态下判断
	 * @return
	 */

	public ZYPKRoom_SetRound getNotify_RoundInfo(int pos) {
		ret = new ZYPKRoom_SetRound();
		ret.setWaitID(this.roundID);
		ret.setStartWaitSec(this.startTime);
		for (ZYPKRoundPos roundPos : this.roundPosDict.values()) {
			// 自己 或 公开
			if (pos == roundPos.getOpPos() || roundPos.isPublicWait()) {
				ZYPKRoom_RoundPos data = new ZYPKRoom_RoundPos();
				data.setOpList(roundPos.getRecieveOpTypes());
				data.setWaitOpPos(roundPos.getOpPos());
				this.waitOpPos = roundPos.getOpPos();
				ret.addOpPosList(data);
			}
		}
		return ret;
	}

	public ZYPKSetSound(ZYPKRoomSet set, int roundID) {
		this.roundID = roundID;
		this.set = set;
		this.room = set.getRoom();
		this.startTime = CommTime.nowSecond();
	}

	/**
	 * 通知下一个操作者
	 */
	@SuppressWarnings("rawtypes")
	public void notifyStart() {
		if (!this.room.isLunLiu()) 
			return;
		SZYPK_StartRound other = SZYPK_StartRound.make(
				this.room.getRoomID(), getNotify_RoundInfo(-1));
		for (int posID = 0; posID < this.room.getPlayerNum(); posID++) {
			if (!this.set.getPlayerList(false).get(posID))
				continue;
			if (this.roundPosDict.containsKey(posID)) {
				SZYPK_StartRound joinner = SZYPK_StartRound.make(
						this.room.getRoomID(), getNotify_RoundInfo(posID));
				this.room.notify2Pos(posID, joinner);
			} else {
				this.room.notify2Pos(posID, other);
			}
		}
	}
	
	/**
	 * 操作回合的牌
	 * @param request
	 * @param opPos
	 * @param opType
	 * @param onAnNiu
	 * @param comporePos
	 */
	public void opCard(WebSocketRequest request,Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		
		if (Op_Player.Pass.equals(opType)) {
			ZYPKRoundPos pos = this.roundPosDict.get(onPlayerOp.pos);
			if (null == pos) {
				request.error(ErrorCode.NotAllow, "opPos has no round power");
				return;
			}
			pos.op(request, opType);
		} else if (Op_Player.Op.equals(opType)) {
			switch (onAnNiu) {
			case BuPai://补牌		
			case BuMingPai://补明牌
			case OutCard://出牌
				notifyCardPai(opType,onAnNiu,onPlayerOp);
				break;
			case MingPai://明牌
				notifyCardMing(opType,onAnNiu,onPlayerOp);
				break;
			case BiPai://比牌
				notifyCardBiPai(opType,onAnNiu,onPlayerOp);
				break;
			case GenZhu://跟注
			case YaZhu://压注
			case QiPai://弃牌
			case JiaBei://加倍
				notifyCard(opType,onAnNiu,onPlayerOp);
				break;
			case KanPai:// 看牌
				notifyCardKanPai(opType,onAnNiu,onPlayerOp);
				break;
			default:
				break;
			}
		} else if (Op_Player.Back.equals(opType)) {
			notifyCardBack(onPlayerOp.pos,opType);
		}
	}
	
	
	/**
	 * 通知所有人牌
	 * 撤回操作
	 * @param opPos 
	 * @param opType
	 */
	private void notifyCardBack(int opPos,Op_Player opType) {
		ZYPKRoomPos<?> zPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(opPos);
		ZYPK_Backups zypkBackups = this.set.getBackups(zPos.pid);
		if (null == zypkBackups)
			return;
		ZYPKSet_Pos posInfoSelf = zPos.getNotifyCard(zPos.pid,zPos.posID);
		SZYPK_PosOpCard<?> posOpCard = null;
		posOpCard = BaseMake(opPos, opType,zypkBackups.getAnNiu());
		posOpCard.set_Pos = posInfoSelf;
		posOpCard.comporePos = zypkBackups.getComporePos();
		posOpCard.number = zypkBackups.getAddBet();
		
		this.room.notify2Pos(opPos, posOpCard);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!this.set.getPlayerList(true).get(i))
				continue;
			if (i == opPos)
				continue;
			ZYPKSet_Pos posInfoOther = zPos.getNotifyCard(0L,i);
			posOpCard = BaseMake(opPos, opType,zypkBackups.getAnNiu());
			posOpCard.set_Pos = posInfoOther;
			posOpCard.comporePos =-1;
			posOpCard.number = zypkBackups.getAddBet();
			this.room.notify2Pos(i, posOpCard);
		}
	}

	
	
	/**
	 * 明牌
	 * 明牌操作通知
	 * @param opPos 
	 * @param opType
	 */
	private void notifyCardMing(Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		ZYPKRoomPos<?> zPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.pos);
		SZYPK_PosOpCard<?> posOpCard = null;
		// 如果进行理牌数量 > 0，证明有进行理牌
		if (zPos.getLiPais().size() > 0 ) {
			posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
			posOpCard.liPais = zPos.getLiPais();
			// 清空玩家当前手牌
			zPos.cleanPrivateCard();
			// 通知所有人，当前玩家已经明牌，理牌
			this.room.notify2All(posOpCard);
		} else {
			// 否则进制普通的明牌操作
			this.notifyCardPai(opType,onAnNiu,onPlayerOp);
		}
	}

	/**
	 * 通知所有人牌
	 *  补牌		
	 *  补明牌
	 *	出牌
	 *  明牌
	 * @param opPos 
	 * @param opType
	 */
	private void notifyCardPai(Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		ZYPKRoomPos<?> zPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.pos);
		ZYPKSet_Pos posInfoSelf = zPos.getNotifyCard(zPos.pid,zPos.posID);
		SZYPK_PosOpCard<?> posOpCard = null;
		posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
		posOpCard.set_Pos = posInfoSelf;
		this.room.notify2Pos(onPlayerOp.pos, posOpCard);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!this.set.getPlayerList(true).get(i))
				continue;
			if (i == onPlayerOp.pos)
				continue;
			ZYPKSet_Pos posInfoOther = zPos.getNotifyCard(0L,i);
			posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
			posOpCard.set_Pos = posInfoOther;
			this.room.notify2Pos(i, posOpCard);
		}
	}

	
	/**
	 * 比牌
	 * 比牌操作通知
	 * @param opPos 
	 * @param opType
	 */
	private void notifyCardBiPai(Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		//获取 当前操作者信息
		ZYPKRoomPos<?> zPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.pos);
		//获取 对方操作者信息
		ZYPKRoomPos<?> comporeRoomPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.comporePos);
		ZYPKSet_Pos posInfoSelf = zPos.getNotifyCard(zPos.pid,zPos.posID);
		SZYPK_PosOpCard<?> posOpCard = null;
		posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
		posOpCard.set_Pos = posInfoSelf;
		posOpCard.comporePos = onPlayerOp.comporePos;
		posOpCard.comporeCardList = comporeRoomPos.getPrivateCards();
		this.room.notify2Pos(onPlayerOp.pos, posOpCard);		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!this.set.getPlayerList(true).get(i))
				continue;
			if (i == onPlayerOp.pos)
				continue;
			ZYPKSet_Pos posInfoOther = zPos.getNotifyCard(0L,i);
			posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
			posOpCard.set_Pos = posInfoOther;
			posOpCard.comporePos = onPlayerOp.comporePos;
			this.room.notify2Pos(i, posOpCard);
		}
	}

	

	
	

	/**
	 * 通知所有人牌
	 * 跟注,压注,弃牌,加倍,看牌
	 * @param opPos 位置
	 * @param opType 操作动作
	 * @param onAnNiu 按钮动作
	 * @param comporePos 比较位置
	 */
	private void notifyCard (Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		SZYPK_PosOpCard<?> posOpCard = null;
		int number = -1;
		switch (onAnNiu) {
		case GenZhu:
			number = this.set.getYaChouMa();
			break;
		case YaZhu:
		case JiaBei:
			number = onPlayerOp.addBet;
			break;
		default:
			break;
		}		
		posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
		posOpCard.number = number;
		this.room.notify2All(posOpCard);
	}
	
	/**
	 * 看牌通知操作
	 * @param opType
	 * @param onAnNiu
	 * @param onPlayerOp
	 */
	private void notifyCardKanPai (Op_Player opType,ZYPK_AnNiu onAnNiu,CZYPK_PlayerOp onPlayerOp) {
		ZYPKRoomPos<?> zPos = (ZYPKRoomPos<?>) this.room.getPosMgr().getPos(onPlayerOp.pos);
		ZYPKSet_Pos posInfoSelf = zPos.getNotifyCard(zPos.pid,-1);
		SZYPK_PosOpCard<?> posOpCard = null;
		posOpCard = BaseMake(onPlayerOp.pos, opType,onAnNiu);
		posOpCard.set_Pos = posInfoSelf;		
		this.room.notify2Pos(onPlayerOp.pos, posOpCard);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!this.set.getPlayerList(true).get(i))
				continue;
			if (i == onPlayerOp.pos)
				continue;
			this.room.notify2Pos(i, BaseMake(onPlayerOp.pos, opType,onAnNiu));
		}			
	}
	
	
	
	private SZYPK_PosOpCard<?> BaseMake (int pos,Op_Player opType,ZYPK_AnNiu onAnNiu) {
		return SZYPK_PosOpCard.BaseMake(this.room.getRoomID(), pos,this.set.getCardSize(), opType, onAnNiu);
	}
	
	
	
	
	
	/**
	 * 自由扑克回合位置
	 * 
	 * @param pos
	 * @return
	 */
	private boolean ZYPKRoundPos(int pos) {
		ZYPKRoundPos tmPos = new ZYPKRoundPos(this, pos);
		List<Op_Player> recieveOpTypes = new ArrayList<Op_Player>();
		recieveOpTypes.add(Op_Player.Op);
		recieveOpTypes.add(Op_Player.Pass);
		recieveOpTypes.add(Op_Player.Back);
		tmPos.addOpType(recieveOpTypes);
		this.roundPosDict.put(tmPos.getOpPos(), tmPos);
		return true;
	}

	/**
	 * 尝试开始回合, 如果失败，则set结束
	 * 
	 * @return
	 */
	public boolean tryStartRound() {
		ZYPKSetSound preRound = getPreRound(); // 前一个可参考的操作round
		// 第一次，庄家作为操作者，抓牌，等待出牌
		if (null == preRound) {
			int opPos = this.set.dPos;
			if (!ZYPKRoundPos(opPos))
				return false;
			this.notifyStart();
			return true;
		}

		// 上一轮放弃接牌
		if (preRound.getOpType() == Op_Player.Pass) {
			return tryStartRoundPass(preRound);
		}
		return false;
	}

	/**
	 * 过
	 * 
	 * @param preRound
	 * @return
	 */
	private boolean tryStartRoundPass(ZYPKSetSound preRound) {
		int opPos = preRound.getOpPos();
		// 只能顺序的抓牌，打牌
		opPos = this.set.nextOpPos(opPos, true);
		if (!ZYPKRoundPos(opPos))
			return false;
		notifyStart();
		return true;
	}

}
