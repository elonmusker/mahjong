package com.ddm.server.business.global.pk.zypk;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPKSet_Pos;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Deductions_RoomCard;
import com.ddm.common.proto.c2s.cclass.zypk.ZYPK_define.Op_KanPai;
import com.ddm.common.proto.c2s.iclass.zypk.SZYPK_RoomCard;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.gameconfig.GameConfigMgr;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;

import java.util.ArrayList;
import java.util.List;

public class ZYPKRoomPos<T> extends RoomPosDelegateAbstract<T>{
	
	private static final int MIN_TIME = GameConfigMgr.getInstance().getGameConfig().getRoomTime();
	private static final int ROOM_CARD = GameConfigMgr.getInstance().getGameConfig().getRoomCard();
	private static final int TEN_MIN_TIME = 10;
	private ArrayList<Byte> privateCards = new ArrayList<>(); // 私有牌
	private ArrayList<Byte> outCards = new ArrayList<Byte>(); // 打出牌
	private ArrayList<Byte> mingBuCards = new ArrayList<Byte>(); //明牌补牌
	private int beiShu = 0;	 //加倍
	private int yaZhu = 0;	 //加注
	private Op_KanPai oPpai = Op_KanPai.Kan;
	private boolean isQiPai = false;//是否弃牌
	private ArrayList<Integer> kanPaiList = new ArrayList<Integer>();
    private ArrayList<ArrayList<Byte>> liPais = new ArrayList<ArrayList<Byte>>(); //理牌列表

	private int posGameTime;
	private int thirtyMinTime;
	private Player player = null;
	public ZYPKRoomPos(int posID, RoomDelegateAbstract<?> room){ 
		super(posID, room);
		
		
	}
	

	
	/**
	 * 设置玩家游戏时间
	 */
	public void setPosGameTime () {
		this.posGameTime = CommTime.nowSecond();
	}
	
	public void cleanPosGameTime () {
		this.posGameTime = 0;
	}
	
	
	/**
	 * 检查是否足够的房卡
	 * @return
	 */
	public boolean checkEnoughRoomCard () {
		if (null == this.player) {
			this.player = PlayerMgr.getInstance().getPlayer(this.pid);
			if (null == this.player)
				return false;
		}
		int roomCard = this.player.getRoomCard();
		//检查玩家房卡
		if (roomCard < ROOM_CARD) {
			this.player.pushProto(SZYPK_RoomCard.make(this.room.getRoomID(), Deductions_RoomCard.LACK_ROOM_CARD));
			return false;
		} else {
			return true;
		}

	}
	

	/**
	 * 检查并扣除房卡
	 * @return
	 */
	public Deductions_RoomCard roomCard () {
		if (null == this.player) {
			this.player = PlayerMgr.getInstance().getPlayer(this.pid);
			if (null == this.player) {
				return Deductions_RoomCard.Not;
			}
		}
		
		int roomCard = this.player.getRoomCard();
		//检查玩家房卡
		if (roomCard < ROOM_CARD) {
			this.player.pushProto(SZYPK_RoomCard.make(this.room.getRoomID(), Deductions_RoomCard.LACK_ROOM_CARD));
			return Deductions_RoomCard.LACK_ROOM_CARD;
		}
		
		// 检查时间间隔 
		// 间隔多少秒
		int secondTime = CommTime.secondTimeDifference(this.posGameTime,CommTime.nowSecond());	
		// 分钟（单位：秒）
		int minSecondTime = MIN_TIME * CommTime.MinSec;
		
		// 检查 是否 大于 20 
		// 如果时间间隔大于等于 指定时间 ，则扣除房卡
		if (secondTime >= minSecondTime) {
			// 计算时间倍数
			int timesInt = secondTime / minSecondTime;
			// 计算可扣除的时间
			int deductionTime = timesInt * minSecondTime;
			// 计算还剩余多少时间
			int differenceTime = secondTime - deductionTime;			
			this.posGameTime = CommTime.nowSecond() + differenceTime;			
			this.player.getFeature(PlayerCurrency.class).checkConsumeConsume(ROOM_CARD*timesInt,ItemFlow.RefreshStore,GameType.ZYPK.value(),ResOpType.Lose);
			
			//计算 玩家身上的房卡是否足够 使用 30分钟
			int thirtyMin = 30 * CommTime.MinSec;
			int minSec = thirtyMin / MIN_TIME;
			int countRoomCard = minSec * ROOM_CARD;
			if (this.player.getRoomCard() < countRoomCard) {
				//如果不足并且第一次判断，则通知玩家房卡不足30分
				if (this.thirtyMinTime <= 0) {
					this.thirtyMinTime = CommTime.nowSecond();
					this.player.pushProto(SZYPK_RoomCard.make(this.room.getRoomID(), Deductions_RoomCard.THIRTY_MIN_TIME));
				}
			} else {
				this.thirtyMinTime = 0;
			}
			return Deductions_RoomCard.SUCCESS;
		}
		// 检查玩家房卡是否不足30分钟，并且10分钟通知一下玩家。
		if (this.thirtyMinTime > 0 && CommTime.minTimeDifference(this.thirtyMinTime,CommTime.nowSecond()) >= TEN_MIN_TIME) {
			this.thirtyMinTime = CommTime.nowSecond();
			this.player.pushProto(SZYPK_RoomCard.make(this.room.getRoomID(), Deductions_RoomCard.TEN_MIN_TIME));
		}
		
		return Deductions_RoomCard.TIME_NOT_ARRIVED;
	}
	
	
	
	
	
	/**
	 * 清除位置
	 */
	public void cleanRoomPos () {
		this.privateCards.clear();
		this.outCards.clear();
		this.mingBuCards.clear();
		this.beiShu = 0;
		this.yaZhu = 0;
		this.oPpai =  Op_KanPai.Kan;
		this.isQiPai = false;
		this.kanPaiList.clear();
		this.liPais.clear();
	}
	
	
	/**
	 * 清除位置
	 */
	public void shouRoomPos (boolean isKan) {
		this.privateCards.clear();
		this.outCards.clear();
		this.mingBuCards.clear();
		this.liPais.clear();
		this.beiShu = 0;
		this.yaZhu = 0;
		
		//按钮选择看牌
		this.isKan(isKan);
		this.isQiPai = false;
		this.kanPaiList.clear();
	}

	/**
	 * 是否看牌
	 * @param isKan
	 */
	public void isKan (boolean isKan) {
		//按钮选择看牌
		if (isKan) {
			//都不看
			this.oPpai = Op_KanPai.Not_Kan;
		} else {
			//正常
			this.oPpai = Op_KanPai.Kan;
		}
	}
	
	
	/**
	 * 加倍
	 * 倍数叠加
	 * 洗牌，收牌-清空
	 * @return
	 */
	public int addJiaBei (int jiaBei) {
		this.beiShu += jiaBei;
		return this.beiShu;
	}
	
	/**
	 * 加注
	 * 加注叠加
	 * 洗牌，收牌-清空
	 * @return
	 */
	public void addJiaZhu (int jiaZhu) {
		this.yaZhu += jiaZhu;
	}
	
	
	
	/**
	 * 增加筹码
	 * @param chouMa
	 */
	public void addchouMa (int chouMa) {
		this.point += chouMa;
	}
	
	/**
	 * 设置筹码
	 * @param chouMa
	 */
	public void setChouMa (int chouMa) {
		this.point = chouMa;
	}
	
	/**
	 * 添加明牌的私有牌
	 * @param cardByte
	 */
	public void addMingPrivateCard (Byte cardByte) {
		this.privateCards.add(cardByte);
		this.mingBuCards.add(cardByte);
	}
	
	/**
	 * 弃牌
	 */
	public void qiPai() {
		this.isQiPai = true;
	}
	
	/**
	 * 获取弃牌状态
	 * @return
	 */
	public boolean getQiPai () {
		return this.isQiPai;
	}
	
	/**
	 * 获取倍数
	 * @return
	 */
	public int getBeiShu() {
		return beiShu;
	}

	/**
	 * 获取看牌状态
	 * @return
	 */
	public Op_KanPai getoPpai() {
		return oPpai;
	}

	/**
	 * 获取押注
	 * @return
	 */
	public int getYaZhu() {
		return yaZhu;
	}

	/**
	 * 添加看牌成员
	 * @param pid
	 */
	public void addKanPai (Integer posId) {
		if (!this.kanPaiList.contains(posId)) {
			this.kanPaiList.add(posId);
		}
	}

	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void init(List<Byte> cards) {
		this.privateCards = new ArrayList<>(cards);
	}
	
	/**
	 * 初始化手牌
	 * @param cards
	 */
	public void addCard(Byte card) {
		this.privateCards.add(card);
	}
	
	/**
	 * 看牌
	 * @param oPpai
	 */
	public void setoPpai(Op_KanPai oPpai) {
		// 如果玩家本身已经明牌了，然后又操作了看牌，则不执行看牌
		if (Op_KanPai.Ming.equals(this.oPpai) && Op_KanPai.Kan.equals(oPpai))
			return;
		this.oPpai = oPpai;
	}

	
	public boolean removeGive (int point) {
		this.point -= point;
		return true;
	}
	
	public void getGive (int point ) {
		this.point += point;
	}

	public ZYPKSet_Pos getNotifyCard(long pid,int posId){
		ZYPKSet_Pos setPos = null;
		switch (this.oPpai) {
		case Ming:
			setPos = getNotifyCard(pid,Op_KanPai.Ming.equals(this.oPpai),posId);
			break;
		case Not_Kan:
			setPos = getNotifyCard(0,false,posId);
			break;
		case Kan:
			setPos = getNotifyCard(pid,false,posId);
			break;
		default:
			break;
		}
		return setPos;
	}

	/**
	 * 获取牌组信息
	 * @return
	 */
	public ZYPKSet_Pos getNotifyCard(long pid, boolean isOpenCard,int posId) {
		boolean isSelf = pid == this.pid;
		if (isOpenCard) {
			isSelf = true;
		} else if (this.kanPaiList.contains(posId)) {
			isSelf = true;
		}
		ZYPKSet_Pos zSetPos = new ZYPKSet_Pos();
		ArrayList<Byte> sArrayList = new ArrayList<Byte>();
		// 是自己
		int length = privateCards.size();
		for (int i = 0; i < length; i++) {
			Byte cardByte = this.privateCards.get(i);
			if (this.mingBuCards.contains(cardByte)) {
				sArrayList.add(cardByte);
			} else {
				sArrayList.add(isSelf ? cardByte : 0x00);
			}
		}
		zSetPos.privateCards = sArrayList;
		zSetPos.outCards = this.outCards;
		zSetPos.posID = posID;
		return zSetPos;
	}
	
	/**
	 * 清空所有牌
	 */
	public void cleanAllCard () {
		this.privateCards.clear();
		this.outCards.clear();
	}
	
	/**
	 * 删除牌组信息
	 * @return
	 */
	public boolean deleteCard(ArrayList<Byte> cradList) {
		if (this.outCards.size() > 0) {
			this.outCards.clear();
		}
		for (Byte byte1 : cradList) {
			boolean flag =  this.privateCards.remove((Byte)byte1);
			if (!flag) {
				return false;
			}
			this.outCards.add(byte1);
		}
		return true;
	}
	
	//获取牌的位置
	public boolean checkCard(Byte card){
		return BasePockerLogic.getCardCount(privateCards, card, false) > 0;
	}
	
	//获取牌的位置
	public boolean checkCardHasFocus(Byte card){
		return BasePockerLogic.getCardCount(privateCards, card, false) > 0;
	}
	
	/**
	 * 
	 * @return privateCards
	 */
	public ArrayList<Byte> getPrivateCards() {
		return privateCards;
	}

	public ArrayList<Byte> getOutCards() {
		return outCards;
	}

	public ArrayList<Byte> getMingBuCards() {
		return mingBuCards;
	}

	public boolean isQiPai() {
		return isQiPai;
	}

	public ArrayList<Integer> getKanPaiList() {
		return kanPaiList;
	}

	public void setPrivateCards(ArrayList<Byte> privateCards) {
		this.privateCards = privateCards;
	}

	public void setOutCards(ArrayList<Byte> outCards) {
		this.outCards = outCards;
	}

	public void setMingBuCards(ArrayList<Byte> mingBuCards) {
		this.mingBuCards = mingBuCards;
	}

	public void setBeiShu(int beiShu) {
		this.beiShu = beiShu;
	}

	public void setYaZhu(int yaZhu) {
		this.yaZhu = yaZhu;
	}

	public void setQiPai(boolean isQiPai) {
		this.isQiPai = isQiPai;
	}

	public void setKanPaiList(ArrayList<Integer> kanPaiList) {
		this.kanPaiList = kanPaiList;
	}
	
	public void addAllPrivateCards (ArrayList<Byte> adds) {
		this.privateCards.addAll(adds);
	}
	
	public ArrayList<ArrayList<Byte>> getLiPais() {
		return liPais;
	}
	
	public void setLiPais(ArrayList<ArrayList<Byte>> liPais) {
		this.liPais = liPais;
	}	
	
	public void cleanPrivateCard () {
		this.privateCards.clear();
	}
	
	
	
}
