package com.ddm.server.business.global.mj.hbyxmj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.basemj.BaseMJSet_Pos;
import com.ddm.common.proto.c2s.cclass.hbyxmj.HBYXMJSetRoonCfg;
import com.ddm.common.proto.c2s.iclass.hbyxmj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJRoom;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetPos;
import com.ddm.server.business.global.mjbase.abs.AbsMJSetRoom;
import com.ddm.server.business.global.room.base.RoomPos;

import java.util.HashMap;
import java.util.List;

/**
 * 湖北阳新麻将 一局游戏逻辑
 * 
 * @author Huaxing
 *
 */
public class HBYXMJRoomSet extends AbsMJSetRoom {
	private HBYXMJSetRoonCfg hSetRoonCfg = new HBYXMJSetRoonCfg();
	private boolean isHaiDi = false;
	private HashMap<Long, Integer> liangChiMap = new HashMap<Long, Integer>();

	public HBYXMJRoomSet(int setID, MJRoom room, int dPos) {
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
		BaseMJSet_Pos posInfoSelf = setPos.getNotify(true);
		this.roomPlayBack.playBack2Pos(opPos, SHBYXMJ_PosGetCard.make(this.room
				.getRoomID(), opPos, this.setCard.getRandomCard()
				.getNormalMoCnt(), this.setCard.getRandomCard().getGangMoCnt(),
				posInfoSelf), this.setPosMgr.getAllPlayBackNotify());
		// 广播抓牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i, SHBYXMJ_PosGetCard.make(this.room
					.getRoomID(), opPos, this.setCard.getRandomCard()
					.getNormalMoCnt(), this.setCard.getRandomCard()
					.getGangMoCnt(), posInfoOther));
		}
		return card;
	}

	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		// 洗底牌
		this.setCard = new HBYXMJSetCard(this);
		this.setCard.setCardSize(13);
		// 建立4个位置，每人发13张牌
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx)
					% room.getPlayerNum();

			AbsMJSetPos setPos = new HBYXMJSetPos(i, (RoomPos) this.room
					.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			// 如果有强制手牌，优先读取内存强制手牌
			if (!isGodCard(setPos,i)) {
				setPos.getmSetPos().init(this.setCard.popList(this.setCard.getCardSize(), i));
			}
		}
		godCardPrivate();		

		// 广播
		this.setPosMgr = new HBYXMJSetPosMgr(this);
		this.getMJSetPos(this.dPos).getmSetPos().setHandCard(this.setCard.pop(true));

		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg baseSendMsg = SHBYXMJ_SetStart.make(
					this.room.getRoomID(), this.getNotify_set(pid));
			if (i == 0) {
				this.getRoomPlayBack().playBack2Pos(i, baseSendMsg,
						setPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, baseSendMsg);
			}
		}

		HBYXMJSetPosMgr hPosMgr = (HBYXMJSetPosMgr) this.setPosMgr;
		hPosMgr.checkAllLiangChi();
		if (this.liangChiMap.size() > 0) {
			this.InitTime = 19000;
		}

		exeStartSet();
	}

	// 开启新的回合
	public boolean startNewRound() {
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}
		this.curRound = new HBYXMJSetRound(this, this.sizeHistoryRound());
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
		BaseSendMsg setEndMsg = SHBYXMJ_SetEnd.make(room.getRoomID(),
				this.getNotify_setEnd());
		getRoomPlayBack().playBack2All(setEndMsg);
		roomPlayBack();

	}

	public BaseMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	@Override
	public void kaiJinNotify(MJCard jinCard, MJCard jinCard2) {
		getRoomPlayBack().playBack2All(
				SHBYXMJ_Jin.make(getRoom().getRoomID(), jinCard.cardID,
						jinCard2.cardID, getMJSetCard().getRandomCard()
								.getNormalMoCnt(), getMJSetCard()
								.getRandomCard().getGangMoCnt()));

	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> T getRoomSetCfg(long pid) {
		if (this.liangChiMap.containsKey(pid)) {
			hSetRoonCfg.setLiangChi(1);
		} else {
			hSetRoonCfg.setLiangChi(0);
		}		
		return (T) this.hSetRoonCfg;
	}

	public int getZhuang() {
		return 0;

	}

	public int getGold() {
		return this.getPoint(0,getRoom().getBaseMark());
	}

	
	
	
	@Override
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
						SHBYXMJ_SetPosCard.make(this.room.getRoomID(),this.setPosCard(pid)), null);
			} else {
				this.room.notify2Pos(
						i,
						SHBYXMJ_SetPosCard.make(this.room.getRoomID(),
								this.setPosCard(pid)));
			}
		}

	}

	public boolean isHaiDi() {
		return isHaiDi;
	}

	public void setHaiDi(boolean isHaiDi) {
		this.isHaiDi = isHaiDi;
	}

	@Override
	public void MJApplique(int pos) {
	}


	public void addLiangMap(Long pid) {
		this.liangChiMap.put(pid, 1);
	}
	
	/**
	 * 玩家亮牌
	 * @param pid
	 * @param pos
	 * @param chiList
	 * @return
	 */
	public boolean doLiangCard (long pid,int pos,List<List<Integer>> chiList) {
		boolean isLiang = false;
		if (this.liangChiMap.containsKey(pid)) {
			this.liangChiMap.remove(pid);
			if (chiList.size() > 0 ) {
				HBYXMJSetPos hSetPos = (HBYXMJSetPos) getMJSetPos(pos);
				hSetPos.setChiList(chiList);
				isLiang = hSetPos.doOpType(0, OpType.ChiLiang);
				
			} 
		}
		if (this.liangChiMap.size() <= 0) {
			this.InitTime = 0;
		}
		
		return isLiang;
		
	}
	
	public void calcOtherPoint (){
		for (int index = 0; index < room.getPlayerNum(); index++) {
			HBYXMJSetPos pos = (HBYXMJSetPos) posDict.get(index);
			pos.calcEnd();
		}
	}

	@Override
	public int getXian() {
		return 0;
	}

	

}
