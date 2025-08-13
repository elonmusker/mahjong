package com.ddm.server.business.global.lymj;

import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.common.cenum.mj.MJCEnum.SSYSeeState;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayBackList;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_Set;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.lymj.LYMJSet_Pos;
import com.ddm.common.proto.c2s.iclass.lymj.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.lymj.entity.FenBingEntity;
import com.ddm.server.business.global.lymj.entity.LYMJPlayerFlowerEn;
import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.room.base.PlayBackMgr;
import com.ddm.server.business.global.room.base.RoomPos;
import com.ddm.server.core.database.game.bo.GameSetBO;
import com.ddm.server.core.database.game.bo.PlayerPlayBackBO;
import com.google.gson.Gson;

import java.util.*;

/**
 *  龙岩麻将
 *  一局游戏逻辑
 * @author Huaxing
 *
 */
public class LYMJRoomSet {

	public Hashtable<Integer, LYMJSetPos> posDict = new Hashtable<>(); // 每个位置信息
	public LYMJRoom<?> room = null;
	public int setID = 0;
	public int dPos = 0;
	public long startMS = 0;//开局时间
	public int InitTime = 4000;//延迟发牌的时间
	public SetState state = SetState.Init;
	public LYMJSetCard setCard = null;
	public int lastOutCard = 0; // 最后一个被打出的牌
	private int lastGangCard = 0;// 最后一个被杠的牌
	private int lastOpPos = -1;
	private int curOpCard = -1; //当前操作者
	private int ssyOpPos = -1;
	private int ssySeePos = -1;
	public List<LYMJSetRound> historyRound = new ArrayList<>();
	public LYMJSetRound curRound = null;
	public LYMJRoom_SetEnd setEnd = new LYMJRoom_SetEnd();
	public int beQghPos = -1;
	public int huPos = -1;  // 自摸pos
	public int huangPos = -1; // 荒庄最后摸牌pos
	public int teShuPos = -1; //特殊牌pos
	
	
	 
	public GameSetBO bo = null;
	private PlayerPlayBackBO playBackBO = null;
	//记录补花
	private List<LYMJPlayerFlowerEn> buHuaList = new ArrayList<LYMJPlayerFlowerEn>();
		
	//是否可以分饼
	public boolean isFenBing = true;
	
	//庄家打出的牌记录
	public int dPosCard = 0;
	//记录分饼中回合的次数
	public int fenBinNum = 0;
	//记录分饼的类型和次数
	public List<FenBingEntity> fenBins = new LinkedList<FenBingEntity>();
	//记录抢金的玩家
	public int qiangJinPos = -1;
	//记录三金倒的玩家
	public int sanJinPos = -1;
	//双游位置
	public int shuangYouPos = 0;
	//记录连续分饼
	public int fenBinContinuity = 1;
	
	
	private List<Integer> seePosList = new ArrayList<Integer>();
	private List<Integer> anSeePosList = new ArrayList<Integer>();
	
	private List<Integer> cards1;
	private List<Integer> cards2;
	private List<Integer> cards3;
	private List<Integer> cards4;
	public boolean isSanJin = false;
	public boolean isQiangJin = false;

	//判断是否是全自摸
	public boolean isQZM = false;//T 全自摸，F半自摸
	private HashMap<Integer, List<Integer>> mHashMap = new HashMap<Integer, List<Integer>>();
//	public final BaseMutexInstance _lock = new BaseMutexInstance();
//	private Lock _lock = new ReentrantLock();// 锁对象
	private List<Integer> buHuaCount = new ArrayList<Integer>();
	private int lastShotTime = 0;
	private long BuHuaTime = 0;
	public final int BuHuaInit = 2000;//延迟发牌的时间
	@SuppressWarnings("rawtypes")
	private LYMJSetPosMgr lSetPosMgr;
	public LYMJRoomSet(int setID, LYMJRoom<?> room, int dPos) {
		this.isQZM = room.getIsAutoZiMo(); 
		this.startMS = CommTime.nowMS();
		this.room = room;
		this.setID = setID;
		this.dPos = dPos;
		godCard();
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), setID);
	}
	
	
	
	public LYMJSetPosMgr<?> getlSetPosMgr() {
		return lSetPosMgr;
	}



	@SuppressWarnings("rawtypes")
	public void setlSetPosMgr(LYMJSetPosMgr lSetPosMgr) {
		this.lSetPosMgr = lSetPosMgr;
	}



	/**
	 * 添加明查-人
	 * @param posId 位置
	 * @param isSee T 明查，F 暗查
	 */
	public void addSeePos(int posId,boolean isSee) {
		if (isSee) {
			this.seePosList.add(posId);
		} else {
			this.anSeePosList.add(posId);
		}
	}
	
	/**
	 * 是否 明查，暗查
	 * @param posId 位置
	 * @param isSee T 明查，F 暗查
	 * @return
	 */
	public int isSeePos (int posId) {
		if (this.seePosList.contains(posId))
			return -1;
		if (this.anSeePosList.contains(posId))
			return -1;
		return posId;
	}
	
	/**
	 * 移除明查、暗查
	 * @param posId 位置
	 * @param isSee T 明查，F 暗查
	 */
	public void removeSeePos (int posId) {	
		List<Integer> seeList = null;
		if (seePosList.contains(posId)) {
			seeList = seePosList;
		} else if (anSeePosList.contains(posId)) {
			seeList = anSeePosList;
		}
	
		if (null != seeList && seeList.size() > 0) {
		    Iterator<Integer> it = seeList.iterator();  
		    while(it.hasNext()){
		    	Integer stu = (Integer)it.next(); 
		        if (stu == posId) {
		            it.remove(); //移除该对象
		        }
		    }
		}
	}
	
	
	/**
	 * 获取明查列表-人
	 * @return
	 */
	public List<Integer> getSeePosList() {
		return this.seePosList;
	}
	
	/**
	 * 获取暗查列表-人
	 * @return
	 */
	public List<Integer> getAnSeePosList() {
		return this.anSeePosList;

	}
	
	/**
	 * 获取设置pos
	 * @param opPos
	 * @return
	 */
	public LYMJSetPos getSetPos (int opPos) {
		if (opPos <0) {
			return null;
		}
		LYMJSetPos setPos = posDict.get(opPos);
		return setPos;
	}
	
	/**
	 * 设置十三幺 查牌状态
	 * @param opPos
	 * @param seeSSY
	 */
	public void setSsySeeState (int opPos,boolean seeSSY) {
		LYMJSetPos setPos = getSetPos(opPos);
		if (setPos == null)
			return;
		//T：明查，F：暗查
		if (seeSSY) {
			setPos.setSsySeeState(SSYSeeState.See);
		} else {
			setPos.setSsySeeState(SSYSeeState.AnSee);
		}
	}
	
	/**
	 * 获取用户位置的OpList
	 * @param opPos
	 * @return
	 */
	public List<OpType> getPosOpList (int opPos) {
		if (opPos <0) {
			return null;
		}
		List<OpType> setPos = posDict.get(opPos).getOpList();
		return setPos;
	}
	
	/**
	 * 设置用户位置的OpList
	 * @param opPos
	 * @return
	 */
	public void setPosOpList (int opPos,List<OpType> opList) {
		if(opList != null && opPos >= 0) {
			posDict.get(opPos).setOpList(opList);
		}
	}
	
	/**
	 * 清空用户位置的OpList
	 * @param opPos
	 * @return
	 */
	public void cleanPosOpList (int opPos) {
		if (opPos <0) 
			return;
		posDict.get(opPos).cleanOpList();
	}
	
	
	
	




	public int getLastShotTime() {
		return lastShotTime;
	}


	public void setLastShotTime(int lastShotTime) {
		this.lastShotTime = lastShotTime;
	}


	/**
	 * 摸牌
	 * @param opPos
	 * @param isNormalMo
	 * @return
	 */
	public MJCard getCard(int opPos, boolean isNormalMo) {
		MJCard card = this.setCard.pop(isNormalMo);
		if (null == card) {
			huangPos = opPos;
			return null;
		}
		
		LYMJSetPos setPos = posDict.get(opPos);
		setPos.getCard(card);
		
		LYMJSet_Pos posInfoOther = setPos.getNotify(false);
		LYMJSet_Pos posInfoSelf = setPos.getNotify(true);
				
		this.room.notify2Pos(opPos, SLYMJ_PosGetCard.make(room.getRoomID(), opPos, setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt(), posInfoSelf),true);
		// 广播抓牌
		for (int i = 0; i < room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i, SLYMJ_PosGetCard.make(room.getRoomID(), opPos, setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt(), posInfoOther),false);
		}
		if (card.type >=LYMJSetCard.HUA) {
			outToHandCard(card,opPos);
		}
		
		return card;
	}
		

	@SuppressWarnings("rawtypes")
	public void startSet() {
		CommLogD.info("startSet id:{}", setID);
		// 洗底牌
		this.setCard = new LYMJSetCard(this, 0);
		// 建立4个位置，每人发13张牌
		
		
		
		for (int idx = 0; idx < room.getPlayerNum(); idx++) {
			int i = (setCard.getRandomCard().getStartPaiPos() + idx) % room.getPlayerNum();
			LYMJSetPos setPos = new LYMJSetPos(i, (RoomPos) this.room.getPosMgr().getPos(i), this);
			posDict.put(i, setPos);
			// 如果有强制手牌，优先读取内存强制手牌
			List<Integer> forceInitCard =  room.forceCardTypeList.get(i);
			if (forceInitCard.size() > 0){
				setPos.init(this.setCard.forcePopList(forceInitCard));
			} else {
				if (Config.DE_DEBUG()) {
					setPos.init(mHashMap.get(i),null,0);
				} else {
					setPos.init(this.setCard.popList(13,i));
				}
			}
		}
		// 广播
		this.lSetPosMgr = new LYMJSetPosMgr(this);
		
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg bSendMsg = SLYMJ_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid));
			if (i == 0) {
				this.room.notify2Pos(i, bSendMsg,true);
				getlSetPosMgr().addPlaybackList(bSendMsg);
			} else {
				this.room.notify2Pos(i, bSendMsg,false);
			}
			
		}
		this.room.cleanXiPai();
	}
	
	private boolean isCCC = false;
	// 每200ms更新1次   秒
	public boolean update(int sec) {
		boolean isClose = false;
		
		if (this.state == SetState.Init) {		
			if (CommTime.nowMS() > this.startMS + InitTime) {
				this.state = SetState.Playing;
				if (!this.startNewRound()) {
					this.endSet();
				}
			}
		}
		
		else if (this.state == SetState.Playing) {
			if (CommTime.nowMS() > this.BuHuaTime + BuHuaInit && !isCCC) {
				
				kaiJinOperation();
				isCCC = true;
			}
			
			
			boolean isRoundClosed = this.curRound.update(sec);
			if (isRoundClosed) {
				if (curRound.isSetHuEnd) {
					this.endSet();
				} else if (!this.startNewRound()) {
					this.endSet();
				}
			}
		}

		else if (this.state == SetState.End) {
			this.cleanEndSetRoom();
			isClose = true;
		}
		return isClose;
	}

	// 一局结束，是否流局
	public void endSet() {
		CommLogD.info("endSet id:{}", setID);
		if (this.state == SetState.End)
			return;

		this.state = SetState.End;
		this.calcPoint();
		
		// 广播
		BaseSendMsg setEndMsg = SLYMJ_SetEnd.make(this.room.getRoomID(), this.getNotify_setEnd());
		this.room.notify2All(setEndMsg,true);	
		//如果是房卡类型，才需要回放记录
		if (room.getPrizeType() == PrizeType.RoomCard) {
			addPlayBack();
		}
//		this.trigerFamily();
	}
	
	////玩家局数的回放记录
	private void addPlayBack() {
		int playBackCode = playBackCode();
		try {
			playBackBO = new PlayerPlayBackBO();
			playBackBO.setEndTime(CommTime.nowSecond());
			Gson gson = new Gson();
			PlayBackList pBackList = new PlayBackList(getlSetPosMgr().getPlaybackList()); 
			playBackBO.setPlayBackRes(new StringBuilder(gson.toJson(pBackList)));
			playBackBO.setPlayerList(gson.toJson(room.getPosMgr().getRoomPlayerPosList()));
			playBackBO.setRoomID(room.getRoomID());
			playBackBO.setRoomKey(room.getRoomKey());
			playBackBO.setSetCount(room.getCount());
			playBackBO.setSetID(setID);
			playBackBO.setdPos(this.dPos);
			playBackBO.setPlayBackCode(playBackCode);
			playBackBO.setGameType(this.room.getGameType().value());
			playBackBO.insert();
			bo.savePlayBackCode(playBackCode);
			pBackList = null;
			gson = null;
		} catch (Exception e) {
			addPlayBack();
			CommLogD.error("数据库中PlayerPlayBackBO表 中的playBackCode {} 出现重复", playBackCode);
		} 
		
	}
	
	private int playBackCode() {		
		return PlayBackMgr.getInstance().getNewKey();
	}
	


	// 结算积分
	public void calcPoint(){
		this.bo = new GameSetBO();
		bo.setRoomID(room.getRoomID());
		bo.setSetID(setID);
		for (int index = 0; index < room.getPlayerNum(); index++){
			bo.setPos2pid(index, posDict.get(index).roomPos.pid);
		}
		
		
		for (int index = 0; index < room.getPlayerNum(); index++){
			LYMJSetPos pos = posDict.get(index);
//			// 每个位置计算杠的分
//			pos.calcGangPoint();
//			// 计算胡积分 = 胡牌基础分+中码分
//			pos.calcHuPoint();
//			//每个位置补花的计算分
			pos.calcPoint();

		}
		//每个位置分饼的积分结算
		fenBingPoint();
		// 总结每个人积分
		for (int index = 0; index < room.getPlayerNum(); index++){
			LYMJRoom_PosEnd posEnd = posDict.get(index).calcPosEnd();
			setEnd.posHuList.add(posEnd);
			bo.setPointChg(index, posEnd.point);			
		}
		this.lastShotTime = CommTime.nowSecond();
		room.getPosMgr().setAllLatelyOutCardTime();
		setEnd.endTime = CommTime.nowSecond();
		setEnd.setId = setID;
		LYMJRoom_SetEnd lSetEnd = this.getNotify_setEnd();
		if (null != lSetEnd) {
			lSetEnd.dPos = this.dPos;
			lSetEnd.jin = this.setCard.LYMJ_Card; // 金
			lSetEnd.jin2 = this.setCard.LYMJ_Card2;
			String gsonSetEnd = new Gson().toJson(lSetEnd);
			bo.setDataJsonRes(gsonSetEnd);
		}
		bo.setEndTime(setEnd.endTime);
		if (PrizeType.Gold.equals(room.getPrizeType()))
			return;
		bo.insert_sync();
	}
	
	// 开启新的回合
	public boolean startNewRound() {
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}

		this.curRound = new LYMJSetRound(this, this.historyRound.size() + 1); // 开启第一轮
		return this.curRound.tryStartRound();
	}

	// 本局结算， 计算下一局的坐庄信息
	public int calcNextDPos() {
//		//特殊牌，坐庄
//		if (teShuPos>=0) 
//			if (teShuPos == dPos )
//				return teShuPos;
//		// 抢杠胡，被强者做庄
//		if (beQghPos >= 0)
//			if (teShuPos == dPos )
//				return beQghPos;
//		// 自摸胡，坐庄
//		if (huPos >= 0)
//			if (room.getPlayerNum() == 2)
//				return huPos;
//			if (teShuPos == dPos )
//				return huPos;
//		// 荒庄，最后摸牌玩家
//		if (huangPos >= 0)
//			return dPos;
//		// 下家坐庄
//		return (this.dPos + 1) % room.getPlayerNum();
		
		//庄家胡牌、流局，庄家坐庄
		if(huPos != -1){
			if(huPos == this.dPos)
				return this.dPos;
			else
				return (this.dPos + 1) % room.getPlayerNum();
		}
		else{
			return this.dPos;
		}
		
	}

	// 设置最后一张被打出，待接手的牌
	public void setLastOutCard(int cardID) {
		this.lastOutCard = cardID;
	}

	// 接手并清除上次打出的牌
	public void clearLastOutCard() {
		// 原出牌人公牌要清除此牌
		if (Config.DE_DEBUG())
			System.out.println("原出牌人公牌要清除此牌  lastOutCard  :  "+lastOutCard);
		int ownnerPos = setCard.getCardByID(lastOutCard).ownnerPos;
		if (Config.DE_DEBUG())
			System.out.println("接手并清除上次打出的牌  ownnerPos  :  "+ownnerPos);
		posDict.get(ownnerPos).removePubCard(this.lastOutCard);
		this.lastOutCard = 0;
		setSsyOpPos(-1);
	}

	public LYMJRoom_Set getNotify_set(long pid) {
		LYMJRoom_Set ret = new LYMJRoom_Set();

		ret.setID = this.setID;
		ret.dPos = this.dPos; // 庄家位置
		ret.saizi = this.setCard.getRandomCard().Saizi;
		ret.startPaiPos = this.setCard.getRandomCard().getStartPaiPos(); // 开始拿牌的位置
		ret.startPaiDun = this.setCard.getRandomCard().getStartPaiDun(); // 开始拿牌的蹲位
		ret.jin = this.setCard.LYMJ_Card; // 金
		ret.jin2 = this.setCard.LYMJ_Card2;
		ret.lastShotTime = this.lastShotTime;
		ret.setCurrentTime = CommTime.nowSecond();
		ret.seePosList = this.seePosList;
		// =================
		ret.normalMoCnt = this.setCard.getRandomCard().getNormalMoCnt(); // 普通摸牌数量
		ret.gangMoCnt = this.setCard.getRandomCard().getGangMoCnt(); // 杠后摸牌数量
		ret.waitReciveCard = this.lastOutCard; // 最近一个出牌，等待被人操作接手的CardID， 用于箭头标识

		
		// 每个玩家的牌面
		ret.setPosList = new ArrayList<>();
		for (int i = 0; i < room.getPlayerNum(); i++) {
			ret.setPosList.add(posDict.get(i).getNotify(pid));
		}
		ret.state = this.state; // 当前局状态 Init；End； Playing不需要信息

		// 如果是等待状态： waiting；
		if (this.state == SetState.Playing && null != curRound) {
			int pos = this.room.getPosMgr().getPosByPid(pid).posID;
			ret.setRound = curRound.getNotify_RoundInfo(pos); // 当前等待信息 Wait
		}
		if (this.state == SetState.End)
			ret.setEnd = this.getNotify_setEnd(); // 结束状态

		return ret;
	}

	public LYMJRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}
	
	/**
	 * 分饼积分结算
	 */
	public void fenBingPoint () {	
		for (int i = 0; i<fenBins.size();i++) {
			if (fenBins.get(i).getCardType() >= 41 && fenBins.get(i).getCardType()<=47) {
				fenBingPos(1*fenBins.get(i).getNum());			
			} else if (fenBins.get(i).getCardType() >= 10 && fenBins.get(i).getCardType()<=39) {
				fenBingPos(2*fenBins.get(i).getNum());
			}
		}
	}
	
	/**
	 * 分饼的位置
	 */
	public void fenBingPos(int fen) {
		for (int i = 0;i<room.getPlayerNum();i++) {
			if (dPos == i) {
				posDict.get(i).bingPoint -= fen *3;
			} else {
				posDict.get(i).bingPoint += fen;
			}
		}
	}
	
	
	/**
	 * 检查补花
	 * 记录花
	 * 记录和广播
	 * @return T 开局补花结束 
	 */
	public void checkBuHua() {
		buHuaCount.clear();
		//从庄家开始
		List<MJCard> mjCards = posDict.get(dPos).privateCards;	
		getBuHuaList(mjCards,dPos);
		for (int i = 0; i< room.getPlayerNum();i++) {
			if (i == dPos) {
				continue;
			}
			List<MJCard> mjCards2 = posDict.get(i).privateCards;
			getBuHuaList(mjCards2,i);
		}
		if (buHuaList.size() <= 0) {
			return ;
		}
		checkHuaCard();
		this.lSetPosMgr.checkPrivateCards();
//		buHuaList.clear();
	}
	
	/**
	 * 获取补花的信息
	 * 从牌中找到花
	 */
	private void getBuHuaList(List<MJCard> mjCards,int posIndex) {
		List<MJCard> mjCardList = new ArrayList<MJCard>(mjCards);
		for (int i = 0, size = mjCardList.size();i<size;i++){
			if (i > size)
				break;
			if (mjCardList.get(i).type >= LYMJSetCard.HUA) {
				if (!buHuaCount.contains(posIndex)) {
					buHuaCount.add(posIndex);
				}
				LYMJPlayerFlowerEn buHuaCard = outToShouCard(mjCardList.get(i),posIndex);	
				if (null != buHuaCard) {
					buHuaList.add(buHuaCard);
				}
			}
		}
	}
	
	/**
	 * 检查是否还存在花牌的情况
	 */
	public void checkHuaCard () {
		for (int i = 0,size = buHuaList.size();i<size;i++) {
			LYMJPlayerFlowerEn buHuaCard = outToShouCard(buHuaList.get(i).getMjCard(),buHuaList.get(i).getPosIdx());
			if (buHuaCard != null) {
				outToShouCard(buHuaCard.getMjCard(),buHuaCard.getPosIdx());
			}
		}
	}
	
	/**
	 * 扔出和摸进手牌
	 */
	public LYMJPlayerFlowerEn outToShouCard (MJCard mCard,int pos) {
		//将手牌的花，移除手牌,放进outCard中
		posDict.get(pos).outShouCardBuhua(mCard);
		//获取新的牌
		MJCard card = this.setCard.pop(false);
		if (null == card) {
			huangPos = pos;
			this.endSet();
			return null;
		}
		//如果card类型 小于51 证明不是花牌
		if (card.type <LYMJSetCard.HUA) {
			posDict.get(pos).toShouCardBuhua(card);
			return null;
		}
		return new LYMJPlayerFlowerEn(pos, card);
	}
	
	/**
	 * handCard 扔出和摸进
	 */
	public void outToHandCard (MJCard mCard,int pos) {
		LYMJSetPos setPos = posDict.get(pos);
		setPos.outHandCardBuhua(mCard);
		//获取新的牌
		MJCard card = this.setCard.pop(false);
		if (null == card) {
			huangPos = pos;
			this.endSet();
			return ;
		}
		//换掉handCard
		setPos.toHandCardBuhua(card);
		LYMJSet_Pos posInfoOther = setPos.getNotify(false);
		LYMJSet_Pos posInfoSelf = setPos.getNotify(true);
//		delayTime(700);
		this.room.notify2Pos(pos,SLYMJ_Applique.make(room.getRoomID(),pos,OpType.Out,0,false,posInfoSelf),true);
		for (int i = 0; i < room.getPlayerNum(); i++) {
			if (i == pos)
				continue;
			this.room.notify2Pos(i,SLYMJ_Applique.make(room.getRoomID(),pos,OpType.Out,0,false,posInfoOther),false);			
		}
		//如果card类型 小于51 证明不是花牌
		if (card.type <LYMJSetCard.HUA) {
			return ;
		}
		outToHandCard(card,pos);
		
	}
	
	/**
	 * 庄家首摸handCard的方法
	 * @param opPos
	 * @param isNormalMo
	 * @return
	 */
	public void getHandCard (int opPos) {
		MJCard card = this.setCard.pop(true);
		if (null == card) {
			huangPos = opPos;
			this.endSet();
			return ;
		}

		LYMJSetPos setPos = posDict.get(opPos);
		setPos.getCard(card);
		
		if (card.type <LYMJSetCard.HUA) {
			return ;
		}
		outToHandCard(card,opPos);
	}
	
	
	/**
	 * 开金
	 * @param isNormalMo
	 * @return
	 */
	public void getKaiJinCard (int opPos) {
		//测试模式
		if(Config.DE_DEBUG()) {
			this.setCard.LYMJ = 45;
			this.setCard.LYMJ_Card = 4501;
			this.room.notify2All(SLYMJ_Jin.make(this.room.getRoomID(),this.setCard.LYMJ_Card,0,setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt()),true);
			return ;
		}

		MJCard card = this.setCard.pop(false);
		if (card.type <LYMJSetCard.HUA) {
			this.setCard.LYMJ = card.type;
			this.setCard.LYMJ_Card = card.cardID;
			this.room.notify2All(SLYMJ_Jin.make(this.room.getRoomID(),card.cardID,0,setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt()),true);
			return ;
		} 
		
		
		
		kaiJinHua(opPos,card);
		getKaiJinCard(opPos);
	}
	
	/**
	 * 开第一金
	 * @param isNormalMo
	 * @return
	 */
	public boolean kaiJinCard1 (int opPos) {
		//测试模式
		MJCard card = this.setCard.pop(false);
		if (card.type <LYMJSetCard.HUA) {
			this.setCard.LYMJ = card.type;
			this.setCard.LYMJ_Card = card.cardID;
			return true;
		} 
	
		kaiJinHua(opPos,card);
		return kaiJinCard1(opPos);
	}

	/**
	 * 开第二金
	 * @param isNormalMo
	 * @return
	 */
	public boolean kaiJinCard2 (int opPos) {
		
		MJCard card = this.setCard.pop(false);
		if (card.type <LYMJSetCard.HUA) {
			this.setCard.LYMJ2 = card.type;
			this.setCard.LYMJ_Card2 = card.cardID;
			return true;
		} 
		kaiJinHua(opPos,card);
		return kaiJinCard2(opPos);
	}

	/**
	 * 开金开到花后的处理
	 * @param opPos
	 */
	public void kaiJinHua (int opPos,MJCard card) {
		LYMJSetPos setPos = posDict.get(opPos);
		setPos.setHua(card);
		LYMJSet_Pos posInfoOther = setPos.getNotify(false);
		LYMJSet_Pos posInfoSelf = setPos.getNotify(true);
		this.room.notify2Pos(opPos, SLYMJ_Applique.make(room.getRoomID(),opPos,OpType.Out,0,false, posInfoSelf),true);
		for (int i = 0; i < room.getPlayerNum(); i++) {
			if (i == opPos)
				continue;
			this.room.notify2Pos(i,SLYMJ_Applique.make(room.getRoomID(),opPos,OpType.Out,0,false,posInfoOther),false);
		}
	}
	
	/**
	 * 开双金
	 * @param isNormalMo
	 * @return
	 */
	public void getKaiJinCard2 (int opPos) {
		if (Config.DE_DEBUG()){
			this.setCard.LYMJ_Card = 4501;
			this.setCard.LYMJ_Card2 = 2201;
			this.setCard.LYMJ = 45;
			this.setCard.LYMJ2 = 22;
			this.room.notify2All(SLYMJ_Jin.make(this.room.getRoomID(),this.setCard.LYMJ_Card,this.setCard.LYMJ_Card2,setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt()),true);
			return;
		}		
		if (kaiJinCard1(opPos) && kaiJinCard2(opPos)){		
			if (isKaiJinRepeat(opPos)){
				this.room.notify2All(SLYMJ_Jin.make(this.room.getRoomID(),this.setCard.LYMJ_Card,this.setCard.LYMJ_Card2,setCard.getRandomCard().getNormalMoCnt(), setCard.getRandomCard().getGangMoCnt()),true);
			}	
		}
	}
	
	/**
	 * 判断开金是否出现重复
	 * @param opPos
	 * @return
	 */
	public boolean isKaiJinRepeat(int opPos) {
		if (this.setCard.LYMJ == this.setCard.LYMJ2) {
			kaiJinCard2(opPos);
		} else {
			return true;
		}
		return isKaiJinRepeat(opPos);
	}

	
	/**
	 * 补花开金操作
	 */
	public void buhuaAndKaijin() {
		getHandCard(this.dPos);
		checkBuHua();
		for (int i = 0; i < room.getPlayerNum(); i++) {		
			if (!buHuaCount.contains(i)) {
				continue;
			}
			
			LYMJSetPos setPos = posDict.get(i);
			LYMJSet_Pos posInfoOther = setPos.getNotify(false);
			LYMJSet_Pos posInfoSelf = setPos.getNotify(true);
			this.room.notify2Pos(i, SLYMJ_Applique.make(room.getRoomID(),i,OpType.Out,0,false, posInfoSelf),true);
			for (int j = 0; j < room.getPlayerNum(); j++) {
				if (j == i)
					continue;
				this.room.notify2Pos(j,SLYMJ_Applique.make(room.getRoomID(),i,OpType.Out,0,false,posInfoOther),false);
			}
//			delayTime(100);
		}
		BuHuaTime = CommTime.nowMS();
	}
	
	/**
	 * 开金操作
	 */
	public void kaiJinOperation ( ){
		if (isQZM) {
			getKaiJinCard2(dPos);
			sendSetPosCard();
			//几金倒
			isSanJin = curRound.numJinDao();
		} else {
			getKaiJinCard(dPos);
			sendSetPosCard();
			//三金倒
			isSanJin = curRound.sanJinDao();
		}

		//抢金
		if (!isSanJin) {
			curRound.qiangJin(this.dPos,false);
		}
		room.setTrusteeshipState(TrusteeshipState.Normal);
	}
	
	
	/**
	 * 三金倒和抢金
	 * @param request
	 * @param opPos
	 * @param opType
	 */
	public void opSQCard(WebSocketRequest request, int opPos, OpType opType){
		
		if (sanJinPos == opPos && opType == OpType.SQPass && isSanJin) {
			isSanJin = false;
			curRound.qiangJin(this.dPos,false);
			request.response();
		} else if (qiangJinPos == opPos && opType == OpType.SQPass && isQiangJin) {
			curRound.qiangJin(opPos,true);
			request.response();
		}
	}
	
	
//	* 龙岩麻将牌编号说明
//	 * 1101-1901 1万-9万  1101-1104 4张1万
//	 * 2101-2901 1条-9条
//	 * 3101-3901 1筒-9筒
//	 * 
//	 * ==========4000==========
//	 * 
//	 * 4101 东
//	 * 4201 西
//	 * 4301 南
//	 * 4401 北
//	 * 4501 中
//	 * 4601 发
//	 * 4701 白
//	 * ==========5000=========
//	 * 5101 梅
//	 * 5201 兰
//	 * 5301 竹
//	 * 5401 菊
//	 * 5501 春
//	 * 5601 夏
//	 * 5701 秋
//	 * 5801 冬
//	 */
	
	public void godCard() {
		cards1 = Arrays.asList(1201,
                                1404,
                                1502,
                                1503,
                                1803,
                                2101,
                                2104,
                                2201,
                                2701,
                                3502,
                                3803,
                                3804,
                                4202);
	
		
		cards2 = Arrays.asList(1204,
                2302,
                2401,
                2404,
                2503,
                2602,
                2702,
                3602,
                3603,
                4403,
                4703,
                5301,
                5801);
		
		cards3 = Arrays.asList(                                1302,
                                1304,
                                2601,
                                2704,
                                2901,
                                4201,
                                4302,
                                4402,
                                4502,
                                4601,
                                4701,
                                5501,
                                5601);
		cards4 = Arrays.asList(                                1101,
                                1103,
                                1504,
                                1702,
                                2202,
                                2501,
                                2703,
                                3204,
                                3704,
                                3802,
                                4304,
                                4501,
                                4704);
		
		

//		cards1 = new LinkedList<>();
//		cards1.add((1101));
//		cards1.add((1201));
//		
//		cards1.add((1301));
//		cards1.add((1401));
//		
//		cards1.add((1501));
//		cards1.add((1601));
//	
//		cards1.add((1801));
//		cards1.add((1802));
//
//		cards1.add((2401));
//		cards1.add((2404));
//		cards1.add((2703));
//		cards1.add((2702));
//		cards1.add((4504));
//		
//		cards2 = new LinkedList<>();
//		cards2.add((1102));
//		cards2.add((1202));
//		
//		cards2.add((1302));
//		cards2.add((1402));
//		
//		cards2.add((1502));
//		cards2.add((1602));
//		cards2.add((2702));
//		cards2.add((2802));
//		cards2.add((2902));
//		cards2.add((4503));
//		cards2.add((4501));
//		cards2.add((4102));
//		cards2.add((4103));
//
//		cards3 = new LinkedList<>();
//		cards3.add((1103));
//		cards3.add((1203));
//		
//		cards3.add((1303));
//		cards3.add((1403));
//		
//		cards3.add((1503));
//		cards3.add((1603));
//		cards3.add((2104));
//		cards3.add((2101));
//		cards3.add((2103));
//		cards3.add((3603));
//		cards3.add((3703));
//		cards3.add((3903));
//		cards3.add((1503));
//		cards4 = new LinkedList<>();
//		cards4.add((1104));
//		cards4.add((1204));
//		
//		cards4.add((1304));
//		cards4.add((1404));
//		
//		cards4.add((1504));
//		cards4.add((1604));
//		
//		cards4.add((4104));
//		cards4.add((4204));
//		cards4.add((4304));
//		cards4.add((4404));
//		cards4.add((4504));
//		cards4.add((4604));
//		cards4.add((4703));
		
		
		

		mHashMap.put(0, cards1);
		mHashMap.put(1, cards2);
		mHashMap.put(2, cards3);
		mHashMap.put(3, cards4);

	}
	
	public int getLastGangCard() {
		return lastGangCard;
	}



	public void setLastGangCard(int lastGangCard) {
		this.lastGangCard = lastGangCard;
	}






	public void cleanLastQGH () {
		getlSetPosMgr().cleanAllOpCard();
		this.lastGangCard = 0;
		this.lastOpPos = -1;
		this.curOpCard = -1;
	}

	/**
	 * 发送设置位置的牌
	 */
	private void sendSetPosCard() {
		for (int i = 0;i<room.getPlayerNum();i++) {
			LYMJSetPos setPos = posDict.get(i);
			setPos.sortCards();
		}
		for (int i = 0; i < room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			BaseSendMsg bSendMsg = SLYMJ_SetPosCard.make(this.room.getRoomID(), this.setPosCard(pid));
			if (i == 0) {
				this.room.notify2Pos(i, bSendMsg,true);
			} else {
				this.room.notify2Pos(i, bSendMsg,false);
			}
		}
	}
	
	/**
	 * 设置位置的牌
	 * @param pid
	 * @return
	 */
	public List<LYMJSet_Pos> setPosCard (long pid) {
		List<LYMJSet_Pos> setPosList = new ArrayList<>();
		for (int i = 0; i < room.getPlayerNum(); i++) {
			setPosList.add(posDict.get(i).getNotify(pid));
		}
		return setPosList;
	}



	public int getLastOpPos() {
		return lastOpPos;
	}



	public void setLastOpPos(int lastOpPos) {
		this.lastOpPos = lastOpPos;
	}



	public int getCurOpCard() {
		return curOpCard;
	}



	public void setCurOpCard(int curOpCard) {
		this.curOpCard = curOpCard;
	}



	public int getSsyOpPos() {
		return ssyOpPos;
	}



	public void setSsyOpPos(int ssyOpPos) {
		this.ssyOpPos = ssyOpPos;
	}



	public int getSsySeePos() {
		return ssySeePos;
	}



	public void setSsySeePos(int ssySeePos) {
		this.ssySeePos = ssySeePos;
	}
	
	
	/**
	 * 清空结束房间当前局
	 */
	public void cleanEndSetRoom () {
		// 清空回合记录
		this.historyRound.clear();
		// 清空当前回合
		this.curRound = null;
		this.getlSetPosMgr().cleanPlaybackList();
	}







	
	
}
