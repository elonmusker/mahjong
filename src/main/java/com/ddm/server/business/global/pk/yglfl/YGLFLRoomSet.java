package com.ddm.server.business.global.pk.yglfl;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.PlayBackData;
import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_Set;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFLRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.yglfl.YGLFL_define.YGLFL_GameStatus;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_SetEnd;
import com.ddm.common.proto.c2s.iclass.yglfl.SYGLFL_SetStart;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.room.delegate.RoomPlayBack;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.database.game.bo.GameSetBO;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * 余干六副里一局游戏逻辑
 * 
 * @author zaf
 *
 */

public  class YGLFLRoomSet {

	public YGLFLRoom<?> room = null;
	public long startMS = 0;
	protected YGLFL_GameStatus status = YGLFL_GameStatus.YGLFL_GAME_STATUS_COMPAER;
	public YGLFLSetCard setCard = null;
	public YGLFLRoom_SetEnd setEnd = new YGLFLRoom_SetEnd();
	public GameSetBO bo = null;
	protected int  m_OpPos = 0 ; 				//当前操作位置
	protected boolean 	m_bFirstOp = true;			//是否是一轮的首出
	protected ArrayList<Integer>  m_rootNumberList;			//根数
	public ArrayList<Integer> m_opPosList ;		//出牌顺序
	public ArrayList<Integer> m_redPosList;		//记录红方
	public ArrayList<Integer> m_scoreList;		//记录各方捉的分数
	public ArrayList<Integer> m_basePointList;	//输赢基础分
	public ArrayList<Integer> m_rewardPointList;//奖励分
	public ArrayList<Integer> m_trumpPosList;	//大小王位置  给客户端
	public ArrayList<Integer> pointList; 		//得分
	public ArrayList<Boolean> resultCalcList; 	//是否结算过
	protected RoomPlayBack 		roomPlayBack;	//回放
	protected boolean		  m_isRedWin = false;//是否是红方赢
	protected HashMap<Integer,List<Byte>> hMap = new HashMap<Integer, List<Byte>>();
	protected int 			  m_firstOutPos = -1;
	protected ArrayList<Integer> finishOrder = new ArrayList<Integer>(); 		//出完牌的顺序
	public static final int WAITTRUSTEESHIPTIME = 3000;	//托管延迟2s	
	public static final int FIRSTWINSCORE = 300;				//头游方
	public static final int SECONDWINSCORE = 305;				//二游方
	public static final int BASESCORE = 10;				//基础分
	public static final int CHONGGUAN = 10;				//冲关根数
	public YGLFLRoomSetSound curRound = null;
	public List<YGLFLRoomSetSound> historyRound = new ArrayList<>();
	
	@SuppressWarnings("rawtypes")
	public YGLFLRoomSet( YGLFLRoom room) {
		this.room = room;
		
		this.m_opPosList 			= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), -1));
		this.m_redPosList 			= new ArrayList<Integer>();
		this.m_trumpPosList 		= new ArrayList<Integer>();
		this.m_rootNumberList		= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.m_scoreList			= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.m_basePointList		= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.m_rewardPointList		= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.pointList 				= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.resultCalcList 		= new ArrayList<Boolean>(Collections.nCopies(this.room.getPlayerNum(), false));
		
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}
	

	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 * YGLFL_GAME_STATUS_SENDCARD(0), //发牌
		YGLFL_GAME_STATUS_COMPAER_ONE(1), //比牌
		YGLFL_GAME_STATUS_COMPAER(2), //比牌
		YGLFL_GAME_STATUS_RESULT(3), //结算
	 */
	public boolean update(int sec) {
		boolean isClose = false;
		switch(this.getStatus()){

			case YGLFL_GAME_STATUS_COMPAER:
				if(this.curRound == null){
					if(!this.startNewRound()){
						this.endSet();
					}
				}else if(this.curRound != null){
					boolean isRoundClosed = this.curRound.update(sec);
					if (isRoundClosed) {
						if(this.curRound.isSetEnd()){
							this.endSet();
						}else if (!this.startNewRound()) {
							this.endSet();
						}
					}
				}
				break;
			case YGLFL_GAME_STATUS_RESULT:
				isClose = true;
				break;
			default:
				break;
		}
		
		return isClose;
	}

	
	/**
	 * 校正赢方
	 * */
	public void checkWinPos(){
		if (this.finishOrder.size() >= 2 && this.finishOrder.size() <= 3  ) {
			for (int i = 1; i < this.finishOrder.size(); i++) {
				if(i >= this.finishOrder.size()) continue;
				int pos = this.finishOrder.get(i);
				if (m_scoreList.get(pos) >= YGLFLRoomSet.SECONDWINSCORE) {
					if (this.m_redPosList.contains(pos)) {
						this.setIsRedWin(true);
						return;
					} else {
						this.setIsRedWin(false);
						return;
					}
				}
			}
		}
		
		int redScore = 0;
		int blueScore = 0;
		
		int iFirstPos  = this.finishOrder.get(0);
		boolean isRedFirstFinishOrder = this.m_redPosList.contains(iFirstPos);
		int fourFinishOrder = -1;
		
		if (this.finishOrder.size() == this.room.getPlayerNum() - 1) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (!this.finishOrder.contains(i)) {
					fourFinishOrder = i;
				}
			}
		}
		boolean isRedFourFinishOrder = this.m_redPosList.contains(fourFinishOrder);
				
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (isRedFirstFinishOrder && !isRedFourFinishOrder && fourFinishOrder == i) {
				redScore += m_scoreList.get(i);
				continue;
			}else if(!isRedFirstFinishOrder && isRedFourFinishOrder && fourFinishOrder == i){
				blueScore += m_scoreList.get(i);
				continue;
			}
			if (this.m_redPosList.contains(i)) {
				redScore += m_scoreList.get(i);
			} else {
				blueScore += m_scoreList.get(i);
			}
		}
		
		if (this.finishOrder.size() == 1) {
			if (isRedFirstFinishOrder) {
				if (redScore >= YGLFLRoomSet.FIRSTWINSCORE ) {
					this.setIsRedWin(true);
					return;
				}
			} else {
				if (blueScore >= YGLFLRoomSet.FIRSTWINSCORE  ) {
					this.setIsRedWin(false);
					return;
				}
			}
		}else if (this.finishOrder.size() == 2) {
			boolean isRedSecondFinishOrder = this.m_redPosList.contains( this.finishOrder.get(1));
			if (isRedFirstFinishOrder && isRedSecondFinishOrder) {
				this.setIsRedWin(true);
				return;
			} else if(!isRedFirstFinishOrder && !isRedSecondFinishOrder){
				this.setIsRedWin(false);
				return;
			}
		}

		
		if (isRedFirstFinishOrder) {
			if (redScore >= YGLFLRoomSet.FIRSTWINSCORE ) {
				this.setIsRedWin(true);
				return;
			}else if (blueScore >= YGLFLRoomSet.SECONDWINSCORE  ) {
				this.setIsRedWin(false);
				return;
			}
		} else {
			if (redScore >= YGLFLRoomSet.SECONDWINSCORE ) {
				this.setIsRedWin(true);
				return;
			}
			else if (blueScore >= YGLFLRoomSet.FIRSTWINSCORE  ) {
				this.setIsRedWin(false);
				return;
			}
		}
		
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			boolean isred = this.m_redPosList.contains(i);
			for (Byte card : roomPos.privateCards) {
				Integer cardValue = (int) getCardValue(card);
				if (this.room.getConfigMgr().getScoreCardList().contains(cardValue)) {
					if (isred) {
						blueScore += this.GetCardLogicValue(card);
					} else {
						redScore += this.GetCardLogicValue(card);
					}
				}
			}
		}
		
		if (isRedFirstFinishOrder) {
			if (redScore >= YGLFLRoomSet.FIRSTWINSCORE ) {
				this.setIsRedWin(true);
				return;
			}else if (blueScore >= YGLFLRoomSet.SECONDWINSCORE  ) {
				this.setIsRedWin(false);
				return;
			}
		} else {
			if (redScore >= YGLFLRoomSet.SECONDWINSCORE ) {
				this.setIsRedWin(true);
				return;
			}
			else if (blueScore >= YGLFLRoomSet.FIRSTWINSCORE  ) {
				this.setIsRedWin(false);
				return;
			}
		}
		
	}

	
	/**
	 * 结算
	 * */
	public void resultCalc(){
		this.checkWinPos();
		this.calcRootNumberEnd();
		YGLFLGameResult result = new YGLFLGameResult(this.room);
		result.resultCalc();
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			int tempRoomtNumber = this.m_rootNumberList.get(i);
			if (tempRoomtNumber > YGLFLRoomSet.CHONGGUAN) {
				roomPos.addChongGuan(1);
			}
		}
	
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (m_isRedWin) {
				if (this.m_redPosList.contains(i)) {
					this.m_basePointList.set(i, BASESCORE);
					roomPos.addWin(1);
				} else {
					this.m_basePointList.set(i, -BASESCORE);
					roomPos.addLose(1);
				}
			} else {
				if (this.m_redPosList.contains(i)) {
					this.m_basePointList.set(i, -BASESCORE);
					roomPos.addLose(1);
				} else {
					this.m_basePointList.set(i, BASESCORE);
					roomPos.addWin(1);
				}
			}
			this.pointList.set(i,  this.m_basePointList.get(i)+this.m_rewardPointList.get(i));
			if(PrizeType.Gold == this.room.getPrizeType() && CreateType.ARENA != this.room.getCreateType())
				this.pointList.set(i, this.pointList.get(i) * this.room.getBaseMark());
		}
				
		int winPos = this.getWinPos();
		
		this.room.setLastWinPos(winPos);
	}
		
	/**
	 * 设置状态
	 * */
	public void setStatus(YGLFL_GameStatus state){
		if(this.status == state) return;
		this.status = state;
		this.startMS = CommTime.nowMS();
	}
	
	/**
	 * 获取状态
	 * */
	public YGLFL_GameStatus getStatus(){
		return this.status;
	}
	
	
	/***
	 *  开启新的回合
	 * @return
	 */
	public boolean startNewRound() {
		if (this.curRound != null) {
			this.historyRound.add(this.curRound);
		}

		this.curRound = new YGLFLRoomSetSound(this); // 开启第一轮
		return this.curRound.tryStartRound();
	}
	
	/**
	 * 开始设置
	 */
	public void startSet() {
		//设置参与游戏的玩家
		for(RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList){
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) pos;
			if((pos.isReady && this.room.getCurSetID() == 1) || (this.room.getCurSetID() > 1 && pos.pid != 0)){
				roomPos.setPlayTheGame(true);
			}
		}
		
		// 洗底牌
		this.setCard = new YGLFLSetCard(this.room);
		for (int i = 0; i < this.room.geXiPaiPidList().size(); i++) {
			this.setCard.onXiPai();
		}
		
		this.room.clearXiPaiPidList();

		//是否开启神牌模式
		if (this.room.getConfigMgr().isGodCard())
			godCard();
				
		
		int cardNum = this.room.getConfigMgr().getHandleCard();
				
		for (int j = 0; j < this.room.getPlayerNum(); j++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos((m_OpPos+j)%this.room.getPlayerNum());
			//如果是DEBUG模式发送神牌
			if (this.room.getConfigMgr().isGodCard()) {
				roomPos.init(hMap.get(j));
			} else {
				roomPos.init(this.setCard.popList(cardNum)); 
			}
		}

		
		this.setDefeault();
//		m_FirstOpVic.setPos(m_OpPos);
		this.startMS = CommTime.nowMS();
		
		YGLFLRoomPosMgr<?> roomPosMgr = (YGLFLRoomPosMgr<?>) this.room.getPosMgr();
		//开始发牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			if (0 == i) {
				this.getRoomPlayBack().playBack2Pos(i, SYGLFL_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)), roomPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, SYGLFL_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
			}
		}
		this.room.getPosMgr().setAllLatelyOutCardTime();
		this.room.getTrusteeship().setTrusteeshipState(TrusteeshipState.Normal);
	}


	/**
	 * 局结束
	 */
	public void endSet() {
		
		if (this.status == YGLFL_GameStatus.YGLFL_GAME_STATUS_RESULT)
			return;
		
		this.setStatus(YGLFL_GameStatus.YGLFL_GAME_STATUS_RESULT);
		
		this.calcPoint();
		
		ArrayList< ArrayList<Byte>> cardList = new ArrayList< ArrayList<Byte>>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			cardList.add(roomPos.privateCards);
		}
		
		// 广播
		getRoomPlayBack().playBack2All(SYGLFL_SetEnd.make(this.room.getRoomID(), this.status.value(), this.startMS, this.pointList,this.m_basePointList,this.m_rootNumberList, this.m_rewardPointList, /*this.m_redPosList,*/ cardList));
		roomPlayBack();
	}
	

	
	/***
	 * 设置所有玩家都准备进行下一场游戏
	 * @param flag
	 */
	public void setAllGameReady(boolean flag) {
		if(this.room.getCurSetID() >= this.room.cfg.setCount) return;
		for (RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList) {
			if (pos.pid != 0) {
				pos.setGameReady(flag);
				if(flag) pos.clearLatelyOutCardTime();
			}
		}
	}
	
	
	/**
	 * 结算积分
	 */
	public void calcPoint(){
		HashMap<String, Object> map = new HashMap<String,  Object>();
		map.put("roomID", room.getRoomID());
		map.put("setID", this.room.getCurSetID());
		GameSetBO gameSetBO =  BM.getBM(GameSetBO.class).findOne(map);
		this.bo = gameSetBO == null ? new GameSetBO() : gameSetBO;
		if(gameSetBO == null){
			bo.setRoomID(room.getRoomID());
			bo.setSetID(this.room.getCurSetID());
		}
		
		this.resultCalc();
		
		
		for(int i = 0; i < this.room.getPlayerNum(); i++){
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			YGLFLRoom_PosEnd posEnd = roomPos.calcPosEnd();
			goldEnd(i, this.pointList.get(i));
			
			this.setEnd.posResultList.add(posEnd);
		}
		
		room.getPosMgr().setAllLatelyOutCardTime();
		
		this.setEnd.endTime = CommTime.nowSecond();
		
		YGLFLRoom_SetEnd lSetEnd = this.getNotify_setEnd();
		
		String gsonSetEnd = new Gson().toJson(lSetEnd);
		bo.setDataJsonRes(gsonSetEnd);
		bo.setEndTime(setEnd.endTime);
		if (gameSetBO != null) {
			bo.saveAll_sync();
		} else {
			bo.insert_sync();
		}
	}
	
	
	/**
	 * 练习场结算
	 */
	private void goldEnd (int posID,int shui) {
		if (room.getPrizeType() == PrizeType.Gold) {
			YGLFLRoomPos<?> pos =   (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(posID);
			if (!RobotMgr.getInstance().isRobot((int) pos.pid)) {
				Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
				player.getFeature(PlayerCurrency.class).goldRoomEnd(shui,room.getBaseMark(),ItemFlow.CreateRoom_YGLFL,GameType.YGLFL.value());
			} else {
				RobotMgr.getInstance().freeRobot((int) pos.pid);
			}
		}
	}
	


	/**
	 * 获取通知设置
	 * @param pid 用户ID
	 * @return
	 */
	public YGLFLRoom_Set getNotify_set(long pid) {
			
		YGLFLRoom_Set ret = new YGLFLRoom_Set();
		ret.roomID = this.room.getRoomID();
		ret.setID = this.room.getCurSetID();
		ret.startTime = this.startMS;
		ret.state = this.status.value(); 
		ret.opPos = m_OpPos;
//		ret.isFirstOp = m_bFirstOp;
//		ret.redPosList  = m_redPosList;
		ret.opPosList = m_opPosList;
		ret.trumpPosList = m_trumpPosList;
//		ret.scoreList = m_scoreList;
		
		if(null != this.curRound){
//			ret.lastOpPos = this.curRound.getLastOpPos();
//			ret.opType 	  = this.curRound.getOpCardType();
//			ret.cardList  = this.curRound.getCardList();
			ret.opPos 	  = this.curRound.getOpPos();
			ret.isSetEnd  = this.curRound.isSetEnd();
			ret.turnScore = this.curRound.getScore();
			ret.turnOpList = this.curRound.getTurnOpList();
		}
		
		// 每个玩家的牌面
		ret.posInfo = new ArrayList<>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
			BaseRoom_Pos room_Pos = this.room.getPosMgr().getNotify_PosList().get(i);
						
			YGLFLRoomSet_Pos roomSet_Pos = new YGLFLRoomSet_Pos();
			roomSet_Pos.posID = room_Pos.pos;
			roomSet_Pos.pid = room_Pos.pid;
			roomSet_Pos.cardList = roomPos.getNotifyCard(pid, this.status == YGLFL_GameStatus.YGLFL_GAME_STATUS_RESULT);
			roomSet_Pos.score = this.m_scoreList.get(room_Pos.pos);
			roomSet_Pos.baseScore = this.m_basePointList.get(room_Pos.pos);
			roomSet_Pos.rootNumber = this.m_rootNumberList.get(room_Pos.pos);
			roomSet_Pos.point = this.pointList.get(i);
			roomSet_Pos.isRed = this.m_redPosList.contains(room_Pos.pos);
			roomSet_Pos.rewardScore = this.m_rewardPointList.get(room_Pos.pos);
			
			ret.posInfo.add(roomSet_Pos);
		}
		
		return ret;
	}
	
	/**
	 * 获取通知设置结束
	 * @return
	 */
	public YGLFLRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	/***
	 * 托管
	 * @param pos
	 */
	public void roomTrusteeship(int pos) {
		if(this.room.getPrizeType() != PrizeType.Gold)
			return;
		if(null != this.curRound)  this.curRound.roomTrusteeship(pos);
	}

	
	/**
	 * 获取list上对应的值
	 * */
	@SuppressWarnings("finally")
	public int  getNumByList(ArrayList<Victory> list,  int pos){
		int flag = -1;
		try {
			for(Victory vic: list){
				if(null != vic && vic.getPos() == pos){
					flag = vic.getNum();
					break;
				}
			}
		} catch (Exception e) {
			CommLogD.error("getNumByList error:"+e);
		}finally {
			return flag;
		}
	}
	
	/**
	 * 设置list中对应的值
	 * */
	@SuppressWarnings("unused")
	public void addNumByList(ArrayList<Victory> list, int pos, int Num){
		boolean flag = false;
		try {
			if(list.size() > 0){
				for(Victory vic : list){
					if(null == vic) continue;
					if(pos == vic.getPos()){
						int count = 0;
						if(Num != 0) {
							count = vic.getNum() != 0 ? vic.getNum() : 1;
						}
						Num = Num != 0 ? Num : 1;
						vic.setNum(Num * count );
						flag = true;
					}
				}
			}
			if(!flag){
				if(list == null) list = new ArrayList<Victory>();
				Victory vic = new Victory(pos, Num);
				list.add(vic);
			}
		} catch(Exception e){
			CommLogD.error("addNumByList error:", e);
		}
		return ;
	}

	/**
	 * 获取阶段时间
	 * @return
	 */
	public int getWaitTimeByStatus() {
		int waitTime  = 0;
		switch (this.status) {
		case YGLFL_GAME_STATUS_COMPAER:
			waitTime = 15000;
			break;
		case YGLFL_GAME_STATUS_RESULT:
			waitTime = 10000;
			break;
		default:
			break;
		}
		return waitTime;
	}
	
	/**
	 * 默认位置
	 * **/
	public  void  setDefeault(){		
		YGLFLRoomPosMgr<?> roomPosMgr = (YGLFLRoomPosMgr<?>) this.room.getPosMgr();
		m_OpPos = roomPosMgr.checkCard(BasePocker.Trump_PockerList[0]);
		int xiaoWangPos = roomPosMgr.checkCard(BasePocker.Trump_PockerList[1]);
		this.m_trumpPosList.add(m_OpPos);
		this.m_trumpPosList.add(xiaoWangPos);
		if (xiaoWangPos == m_OpPos) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				int numPos = this.room.getLastOpPosList().get(i);
				if (numPos == m_OpPos) {
					xiaoWangPos = this.room.getLastOpPosList().get((i+2)%this.room.getPlayerNum());
					break;
				}
			}
		}
		m_redPosList.add(m_OpPos);
		m_redPosList.add(xiaoWangPos);
		m_opPosList.set(0, m_OpPos);
		m_opPosList.set(2, xiaoWangPos);
		int firstOpPos =  (m_OpPos + 1 )  % this.room.getPlayerNum();
		if (firstOpPos != xiaoWangPos) {
			m_opPosList.set(1, firstOpPos);
		} else {
			m_opPosList.set(1, (firstOpPos + 1 )  % this.room.getPlayerNum());
		}
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (!m_opPosList.contains(i)) {
				m_opPosList.set(3, i);
				return;
			}
		}
		
		this.room.setLastOpPosList(m_opPosList);
	}
	
	/**
	 * @return curRound
	 */
	public YGLFLRoomSetSound getCurRound() {
		return curRound;
	}
	
	
	/**
	 * 获取房间回放记录
	 * @return
	 */
	public RoomPlayBack getRoomPlayBack() {
		if (null == this.roomPlayBack)
			this.roomPlayBack = new YGLFLRoomPlayBackImpl(this.room.getPosMgr());
		return this.roomPlayBack;
	}
	
	/**
	 * 如果是房卡类型，才需要回放记录
	 */
	public void roomPlayBack() {
		if (this.room.getPrizeType() == PrizeType.RoomCard) {
			PlayBackData playBackData = new PlayBackData(this.room.getRoomID(),
					this.room.getCurSetID(), 0, this.room.getCount(),
					this.room.getRoomKey(), this.getRoomPlayBack().playBackCode(),
					this.room.getGameType().value());
			this.bo.savePlayBackCode(playBackData.getPlayBackCode());
			this.getRoomPlayBack().addPlayBack(playBackData);
		}
	}
	
	/**
	 * 插入牌 并在牌堆里面删除
	 * */
	public ArrayList<Byte> getGodCard(ArrayList<Integer> cardList) {
		ArrayList<Byte> tempCardList = new ArrayList<>();
		for (Integer integer : cardList) {
			byte card = (byte)integer.intValue();
			tempCardList.add(card);
		}
		return tempCardList;
	}
	
	/**
	 * 删除牌
	 * */
	public void  deleteCard(ArrayList<Byte> cardList) {
		for (Byte byte1 : cardList) {
			for (int i = 0; i < this.setCard.leftCards.size(); i++) {
				if (byte1 == this.setCard.leftCards.get(i)) {
					this.setCard.leftCards.remove(i);
					break;
				}
			}
		}
	}
	
	/**
	 * 设置神牌
	 */
	private void godCard () {
		int cardNum = this.room.getConfigMgr().getHandleCard();
		ArrayList<Byte> card1 = new ArrayList<Byte>(cardNum);
		card1.addAll(getGodCard(this.room.getConfigMgr().getPrivate_Card1()));
		this.deleteCard(card1);
		
		ArrayList<Byte> card2 = new ArrayList<Byte>(cardNum);
		card2.addAll(getGodCard(this.room.getConfigMgr().getPrivate_Card2()));
		this.deleteCard(card2);
		
		ArrayList<Byte> card3 = new ArrayList<Byte>(cardNum);
		card3.addAll(getGodCard(this.room.getConfigMgr().getPrivate_Card3()));
		this.deleteCard(card3);
		
		ArrayList<Byte> card4 = new ArrayList<Byte>(cardNum);
		card4.addAll(getGodCard( this.room.getConfigMgr().getPrivate_Card4()));
		this.deleteCard(card4);

		card1.addAll(this.setCard.popList(cardNum - card1.size()));
		card2.addAll(this.setCard.popList(cardNum - card2.size()));
		card3.addAll(this.setCard.popList(cardNum - card3.size()));
		card4.addAll(this.setCard.popList(cardNum - card4.size()));
		
		hMap.put(0, card1);
		hMap.put(1, card2);
		hMap.put(2, card3);
		hMap.put(3, card4);
	}

	/**
	 * @return m_OpPos
	 */
	public int getOpPos() {
		return m_OpPos;
	}

	/**
	 * @param m_OpPos 要设置的 m_OpPos
	 */
	public void setOpPos(int m_OpPos) {
		this.m_OpPos = m_OpPos;
	}


	/**
	 * @param m_bFirstOp 要设置的 m_bFirstOp
	 */
	public void setFirstOp(boolean m_bFirstOp) {
		this.m_bFirstOp = m_bFirstOp;
	}

	/**
	 * @return m_bFirstOp
	 */
	public boolean isFirstOp() {
		return m_bFirstOp;
	}

	
	/**
	 *获取赢家 
	 * */
	public int getWinPos() {
		Victory vic = new Victory(-1, -1);
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if (-1 == vic.getPos()) {
				vic.setPos(i);
				vic.setNum(this.pointList.get(i));
			} else if(vic.getNum() < this.pointList.get(i)){
				vic.setPos(i);
				vic.setNum(this.pointList.get(i));
			}
		}
		return vic.getPos();
	}





	/**
	 * @param m_RootNumberList 要设置的 m_RootNumberList
	 */
	public void setRootNumberList(int pos, ArrayList<Byte> cardList) {
		this.setRootNumberList(pos, cardList.size(), cardList.get(0));
	}
	
	public void setRootNumberList(int pos, int cardSize, byte card) {
		int rootNumber = 0;
		if (BasePocker.getCardValue(card) >= 0x0a) {
			rootNumber = cardSize - 7;
		} else {
			rootNumber = cardSize - 8;
		}
		if (rootNumber <= 0) {
			return;
		}
		m_rootNumberList.set(pos, rootNumber + m_rootNumberList.get(pos));
	}

	/**
	 * 算留在手上的根数
	 * */
	@SuppressWarnings("unchecked")
	public void  calcRootNumberEnd() {
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			YGLFLRoomPos<?> roomPos = (YGLFLRoomPos<?>) this.room.getPosMgr().getPos(i);
//			ArrayList<Byte> cardList = (ArrayList<Byte>) roomPos.getPrivateCards().clone();
			ArrayList<Byte> cardList = YGLFLRoomSetSound.cardSwap((ArrayList<Byte>) roomPos.privateCards.clone());
			while (cardList.size() > 0) {
				byte card = cardList.get(0);
				int count =  BasePockerLogic.deleteSameCard(cardList, card, true);
				this.setRootNumberList(i, count, card);	
			}
		}
	}

	/**
	 * @param m_scoreList 要设置的 m_scoreList
	 */
	public void setScoreList(int pos, int score) {
		m_scoreList.set(pos, m_scoreList.get(pos) + score);
	}
	
	/**
	 * 逻辑数值
	 * @param cbCardData
	 * @return
	 */
	public   byte GetCardLogicValue(byte cbCardData)
	{
		//扑克属性
		byte bCardValue=BasePocker.getCardValue(cbCardData);

		//转换数值
		return (bCardValue>10)?(10):bCardValue;
	}


	/**
	 * @return m_isRedWin
	 */
	public boolean isRedWin() {
		return m_isRedWin;
	}


	/**
	 * @param m_isRedWin 要设置的 m_isRedWin
	 */
	public void setIsRedWin(boolean isRedWin) {
		this.m_isRedWin = isRedWin;
	}


	/**
	 * @return m_firstOutPos
	 */
	public int getFirstOutPos() {
		return m_firstOutPos;
	}


	/**
	 * @param m_firstOutPos 要设置的 m_firstOutPos
	 */
	public void setFirstOutPos(int m_firstOutPos) {
		this.m_firstOutPos = m_firstOutPos;
	}
	
	
	/**
	 * 添加游位置
	 * */
	public void  addFinishOrder(int pos) {
		if (!finishOrder.contains(pos)) {
			finishOrder.add(pos);
		}
	}
	
	/**
	 * 获取牌值
	 * @param card
	 * @return
	 */
	public static byte getCardValue(byte card)
	{
		if (0x41 == card || 0x42 == card ) {
			return BasePocker.getCardValue((byte) 0x0F);
		} else {
			return BasePocker.getCardValue(card);
		}	
	}
}
