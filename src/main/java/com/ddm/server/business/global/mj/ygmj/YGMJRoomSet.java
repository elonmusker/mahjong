package com.ddm.server.business.global.mj.ygmj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.mj.MJCEnum.YGMJCfg;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.cclass.ygmj.YGMJSetRoonCfg;
import com.ddm.common.proto.c2s.iclass.ygmj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.MJActMrg;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.HashMap;

/**
 * 余干麻将 一局游戏逻辑
 * 
 * @author Huaxing
 *
 */
public class YGMJRoomSet extends AbsMJSetRoom {
	private YGMJSetRoonCfg qSetRoonCfg = new YGMJSetRoonCfg();
	private HashMap<Integer, Long> posPidMap = new HashMap<>();
	private HashMap<Integer, Long> tingCardMap = new HashMap<>();
	public YGMJRoomSet(int setID, MJRoom room, int dPos) {
		super(room);
		this.setID = setID;
		this.room = room;
		this.dPos = dPos;
		this.startMS = CommTime.nowMS();
		this.startSet();
	}

	/**
	 * 摸牌
	 * 
	 * @param opPos
	 * @param isNormalMo
	 * @return
	 */
	public MJCard getCard(int opPos, boolean isNormalMo) {
		AbsMJSetPos setPos = this.posDict.get(opPos);
		MJCard card = godHandCard(setPos);
		if (card == null) {
			card = this.setCard.pop(isNormalMo);
			if (null == card) {
				this.huangPos = opPos;
				return null;
			}	
		}
		
		setPos.getmSetPos().getCard(card);

		BaseMJSet_Pos posInfoOther = setPos.getNotify(false);
		BaseMJSet_Pos posInfoTingCard = null;
		BaseMJSet_Pos posInfoSelf = setPos.getNotify(true);
		this.getRoomPlayBack().playBack2Pos(opPos, SYGMJ_PosGetCard.make(this.room
				.getRoomID(), opPos, this.setCard.getRandomCard()
				.getNormalMoCnt(), this.setCard.getRandomCard().getGangMoCnt(),
				posInfoSelf), this.setPosMgr.getAllPlayBackNotify());
		// 广播抓牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			posInfoTingCard = setPos.getNotify(i);
			if (null == posInfoTingCard) {
				posInfoTingCard = posInfoOther;
			}
			this.room.notify2Pos(i, SYGMJ_PosGetCard.make(
					this.room.getRoomID(), opPos, this.setCard.getRandomCard()
							.getNormalMoCnt(), this.setCard.getRandomCard()
							.getGangMoCnt(), posInfoTingCard));
		}
		if (card.type >= this.setCard.getHuaType()) {
			MJActMrg.getBuHua(MJActMrg.NORMAL).handCardApplique(
					setPos.getmSetPos());
		}

		return card;
	}

	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		this.posPidMap.clear();
		// 洗底牌
		this.setCard = new YGMJSetCard(this);
		this.setCard.setCardSize(13);
		// 建立4个位置，每人发16张牌
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx)
					% room.getPlayerNum();

			AbsMJSetPos setPos = new YGMJSetPos(i, (RoomPos) this.room
					.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			posPidMap.put(i, setPos.getmSetPos().getPid());
			
			// 如果有强制手牌，优先读取内存强制手牌
			if (!isGodCard(setPos,i)) {
				setPos.getmSetPos().init(this.setCard.popList(this.setCard.getCardSize(), i));
			}
		}
		godCardPrivate();		
		// 广播
		this.setPosMgr = new YGMJSetPosMgr(this);

		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg baseSendMsg = SYGMJ_SetStart.make(
					this.room.getRoomID(), this.getNotify_set(pid));
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(i, baseSendMsg,
						setPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, baseSendMsg);
			}
		}
		this.room.setTrusteeshipState(TrusteeshipState.Normal);
	}

	// 开启新的回合
	public boolean startNewRound() {
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}
		this.curRound = new YGMJSetRound(this, this.sizeHistoryRound());
		return this.curRound.tryStartRound();
	}

	@Override
	public int calcNextDPos() {
		// 庄家胡牌、流局，庄家坐庄
		if (this.huPos != -1) {
			if (this.huPos == this.dPos) {
				this.room.setEvenDpos(this.room.getEvenDpos() + 1);
				return this.dPos;
			} else {
				this.room.setEvenDpos(0);
				return this.huPos;
			}
		} else {
			this.room.setEvenDpos(this.room.getEvenDpos() + 1);
			return this.dPos;
		}
	}

	// 一局结束，是否流局
	public void endSet() {
		CommLogD.info("endSet id:{}", setID);
		if (this.state == SetState.End)
			return;
		this.state = SetState.End;
		this.calcPoint();

		// 广播
		BaseSendMsg setEndMsg = SYGMJ_SetEnd.make(room.getRoomID(),
				this.getNotify_setEnd());
		getRoomPlayBack().playBack2All(setEndMsg);
		roomPlayBack();

	}

	public BaseMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	/**
	 * 发送设置位置的牌
	 */
	public void sendSetPosCard() {
		for (int i = 0; i < room.getPlayerNum(); i++) {
			AbsMJSetPos setPos = posDict.get(i);
			setPos.getmSetPos().sortCards();
		}
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(
						i,
						SYGMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)), null);
			} else {
				this.room.notify2Pos(
						i,
						SYGMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)));
			}
		}
	}

	public void MJApplique(int pos) {

	}

	/**
	 * 开金通知
	 */
	@Override
	public void kaiJinNotify(MJCard jinCard, MJCard jinCard2) {
		setJinJin(jinCard2.getCardID());
		getRoomPlayBack().playBack2All(
				SYGMJ_Jin.make(getRoom().getRoomID(), jinCard.getCardID(), 0,jinCard2.getCardID(),
						getMJSetCard().getRandomCard().getNormalMoCnt(),
						getMJSetCard().getRandomCard().getGangMoCnt()));
	}

	/**
	 * 设置进金
	 * @param jin
	 */
	public void setJinJin(int jin) {
		if(this.qSetRoonCfg.getJinJin() == jin)
			return;
		this.qSetRoonCfg.setJinJin(jin);
	}


	public int lianZhuang() {
		return getRoom().getEvenDpos();
	}


	
	public int getXian() {
		return 0;

	}

	public int getZhuang () {
		return 0;
	}


	
	
	

	@SuppressWarnings("unchecked")
	@Override
	public <T> T getRoomSetCfg(long pid) {
		if (this.tingCardMap.containsValue(pid)) {
			this.qSetRoonCfg.setTingKan(true);
		} else {
			this.qSetRoonCfg.setTingKan(false);
		}
		return (T) this.qSetRoonCfg;
	}
	
	/**
	 * 听牌自动打牌
	 * @param request
	 * @param pos
	 * @param jinNum
	 */
	public void opTingCard (WebSocketRequest request,Integer pos,int jinNum) {
		if (!SetState.Playing.equals(this.state)) {
			return;
		}
		if (!this.room.RoomCfg(YGMJCfg.TPKP)) {
			request.error(ErrorCode.NotAllow, "opTingCard not YGMJCfg.TPKP");
			return;
		}
		YGMJSetPos yPos = (YGMJSetPos) this.posDict.get(pos);
		if (null == yPos) {
			request.error(ErrorCode.NotAllow, "opTingCard null == yPos");
			return;
		}
		if (!this.tingCardMap.containsKey(pos)) {
			this.tingCardMap.put(pos, this.posPidMap.get(pos));
			tingCardNotify(pos);
			yPos.setTingJinCardNum(jinNum);
			
		} 
		request.response();
	}

	/**
	 * 听牌看牌
	 * @param tingCardPos
	 * @return
	 */
	public boolean tingCardPutMap (Integer tingCardPos) {
		if (!this.tingCardMap.containsKey(tingCardPos)) {
			this.tingCardMap.put(tingCardPos, this.posPidMap.get(tingCardPos));
			return true;
		} else {
			return false;
		}
	}
	
	/**
	 * 获取听操作的玩家列表
	 * @return
	 */
	public HashMap<Integer, Long> getTingCardMap() {
		return tingCardMap;
	}

	/**
	 * 设置听操作的玩家列表
	 * @param tingCardMap
	 */
	public void setTingCardMap(HashMap<Integer, Long> tingCardMap) {
		this.tingCardMap = tingCardMap;
	}
	
	
	/**
	 * 摸牌
	 * 
	 * @param opPos
	 * @param isNormalMo
	 * @return
	 */
	public void tingCardNotify(int opPos) {
		YGMJSetPos ygSetPos = null;
		BaseMJSet_Pos posInfoTingCard = null;
		// 房间回放。
		if (this.roomPlayBack == null)
			return;
		for (int i = 0; i < this.getPlayerNum(); i++) {
			// 是否当前操作者
			if (i == opPos)
				continue;
			ygSetPos = (YGMJSetPos) getMJSetPos(i);
			if (null == ygSetPos)
				continue;
			posInfoTingCard = ygSetPos.getNotify(opPos);
			if (null == posInfoTingCard) {
				continue;
			}
			this.getRoomPlayBack().playBack2Pos(opPos, SYGMJ_PosGetCard.make(this.room
					.getRoomID(), i, this.setCard.getRandomCard()
					.getNormalMoCnt(), this.setCard.getRandomCard().getGangMoCnt(),
					posInfoTingCard), this.setPosMgr.getAllPlayBackNotify());
		}
	}

	
	
}
