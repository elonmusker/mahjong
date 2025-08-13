package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.PlayBackData;
import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerColorType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker.PockerListType;
import com.ddm.common.proto.c2s.cclass.common.pocker.BasePockerLogic;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoomSet_Pos;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_PosEnd;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_Set;
import com.ddm.common.proto.c2s.cclass.pdk.PDKRoom_SetEnd;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_GameStatus;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_ROBCLOSE_STATUS;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;
import com.ddm.common.proto.c2s.iclass.pdk.*;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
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
 * 跑得快一局游戏逻辑
 * 
 * @author zaf
 *
 */

public  class PDKRoomSet {

	public PDKRoom<?> room = null;
	public long startMS = 0;
	protected PDK_GameStatus status = PDK_GameStatus.PDK_GAME_STATUS_SENDCARD;
	public PDKSetCard setCard = null;
	public PDKRoom_SetEnd setEnd = new PDKRoom_SetEnd();
	public GameSetBO bo = null;
	protected int  m_OpPos = 0 ; 				//当前操作位置
	protected Victory  m_FirstOpVic = new Victory(-1,-1); 		//首出操作位置
	protected byte 		m_Razz  = -1;				//赖子
	protected byte 		m_FirstOpCard = 0;			//先出的牌
	protected boolean 	m_bFirstOp = true;			//是否是一轮的首出
	protected Victory  	m_RobCloseVic = new Victory(-1,PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_NOMAL.value());		//关门位置
	protected Victory  	m_ReverseRobCloseVic = new Victory(-1,PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_NOMAL.value());	//反关门位置
	protected int  		m_RoomDouble = 1;			//房间倍数
	protected ArrayList<Integer>  m_RoomDoubleList = new ArrayList<Integer>();			//房间倍数
	protected boolean  	m_bRobCloseCalc = false;	//抢关门是否结算 
	protected int  		m_AddRoomDoubleCount = 0;	//房间炸弹了加了几次
	public ArrayList<Victory> addDouble ;		//是否加倍 victory：pos:加倍位置 num 加倍陪数  
	public ArrayList<Integer> pointList; 		//得分
	public ArrayList<Boolean> resultCalcList; 	//是否结算过
	public ArrayList<Integer> surplusCardList; 	//剩余牌数
	public ArrayList<ArrayList<Integer>> surplusCardRecordList; 	//剩余牌数
	public ArrayList<Boolean> beShutDowList; 	//是否被关门
	public ArrayList<Victory> openCardList ;	//是否明牌 victory：pos:加倍位置 num 加倍陪数  
	public ArrayList<Victory> robCloseList ;	//是否抢关门 victory：pos:加倍位置 num 加倍陪数  
	protected RoomPlayBack 	roomPlayBack;		//回放
	
	HashMap<Integer,List<Byte>> hMap = new HashMap<Integer, List<Byte>>();

	public static final int WAITTRUSTEESHIPTIME = 3000;	//托管延迟2s
	public static final int ROBCLOSEFIAL = 2;			//抢关门翻倍
	public static final byte HONGTAO10FANBEI = 0x2A;	//红桃十
	public static final int HONGTAO10FANBEIADDDOUBLE = 2;//红桃十翻倍
	public static final int OPENCARDDOUBLE = 2;			//明牌翻倍
	public static final int DEFAULTDAINUM = 2;			//默认带两张
	public static final int DEFAULT4DAINUM = 3;			//默认带三张
	public static final int BOMBDOUBLE = 2;				//炸弹翻倍
	public static final int FOURDAIFANDOUBLE = 2;		//四带翻倍
	public PDKRoomSetSound curRound = null;
	public List<PDKRoomSetSound> historyRound = new ArrayList<>();
	
	@SuppressWarnings("rawtypes")
	public PDKRoomSet( PDKRoom room) {
		this.room = room;
		
		this.addDouble 				= new ArrayList<Victory>();
		this.openCardList 			= new ArrayList<Victory>();
		this.robCloseList 			= new ArrayList<Victory>();
		this.pointList 				= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.resultCalcList 		= new ArrayList<Boolean>(Collections.nCopies(this.room.getPlayerNum(), false));
		this.beShutDowList	 		= new ArrayList<Boolean>(Collections.nCopies(this.room.getPlayerNum(), false));
		this.surplusCardList 		= new ArrayList<Integer>(Collections.nCopies(this.room.getPlayerNum(), 0));
		this.surplusCardRecordList 	= new ArrayList<ArrayList<Integer>>();
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}
	

	/**
	 * 每200ms更新1次   秒
	 * @param sec 
	 * @return T 是 F 否
	 * PDK_GAME_STATUS_SENDCARD(0), //发牌
		PDK_GAME_STATUS_COMPAER_ONE(1), //比牌
		PDK_GAME_STATUS_COMPAER_SECOND(2), //比牌
		PDK_GAME_STATUS_RESULT(3), //结算
	 */
	public boolean update(int sec) {
		boolean isClose = false;
		switch(this.getStatus()){
			case PDK_GAME_STATUS_SENDCARD:
				if( CommTime.nowMS() - this.startMS >=  this.getWaitTimeByStatus()){
					this.onSendCardEnd(sec);
				}
				
				break;
			case PDK_GAME_STATUS_COMPAER_SECOND:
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
			case PDK_GAME_STATUS_RESULT:
				isClose = true;
				cleanEndSetRoom();
				break;
			default:
				break;
		}
		
		return isClose;
	}
	
	/**
	 * 清空结束房间当前局
	 */
	public void cleanEndSetRoom () {
		// 清空回合记录
		this.historyRound.clear();
		// 清空当前回合
		this.curRound = null;
		// 房间回放
		this.roomPlayBack = null;
	}
		
	/*
	 * 发牌
	 * */
	public void onSendCardEnd(int sec){
		this.setStatus(PDK_GameStatus.PDK_GAME_STATUS_COMPAER_SECOND);
		
		boolean isRobCloseSuccess = false;
		
		//红桃十翻倍
		if (this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_HONGTAO10FANBEI)) {
			PDKRoomPosMgr<?> roomPosMgr = (PDKRoomPosMgr<?>) this.room.getPosMgr();
			for (int i = 0 ; i < this.room.getPlayerNum() ; i++) {
				PDKRoomPos<?> roomPos = (PDKRoomPos<?>) roomPosMgr.getPos(i);
				int count = BasePockerLogic.getCardCount(roomPos.privateCards, HONGTAO10FANBEI, false);
				for (int j = 0; j < count; j++) {
					this.addDoubleNum(i, HONGTAO10FANBEIADDDOUBLE);
				}
			}
		}
		
		//抢关门可以改变首出的玩家
		if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_QIANGGUANMEN)) {
			this.room.notify2All(SPDK_ChangeStatus.make(this.room.getRoomID(), this.status.value(), this.m_OpPos, isRobCloseSuccess));
			return;
		}
		
		
		if (this.getRobClosePlayerNum() > 0) {
			Victory vic = new Victory(-1, -1);
			int index = (int) (Math.random()* this.room.getPlayerNum());
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				index = (index + 1)%this.room.getPlayerNum();
				if(this.getRobCloseByPos(i) <= 0) continue;
				if (-1 == vic.getPos() ) {
					vic.setPos(i);
					vic.setNum(this.getAddDoubleNum(i)+ this.getOpenCard(i));
				} else if(vic.getNum() < this.getAddDoubleNum(i)+ this.getOpenCard(i)){
					vic.setPos(i);
					vic.setNum(this.getAddDoubleNum(i)+ this.getOpenCard(i));
				}
			}
			this.m_OpPos = vic.getPos();
			m_FirstOpVic.setPos(m_OpPos);
			isRobCloseSuccess = true;
			
			this.m_RobCloseVic.setPos(this.m_OpPos);
			this.m_RobCloseVic.setNum(PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value());
		} 
		
		
		this.room.notify2All(SPDK_ChangeStatus.make(this.room.getRoomID(), this.status.value(), this.m_OpPos, isRobCloseSuccess));
	}

	
	/**
	 * 结算
	 * */
	public void resultCalc(){
		
		if(!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_XUEZHANDAODI))
			this.resultCalcEx();
		
		
		
		
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			if(PrizeType.Gold == this.room.getPrizeType())
				this.pointList.set(i, this.pointList.get(i) * this.room.getBaseMark());
		}
		
		int winPos = this.getWinPos();
		
		this.room.setLastWinPos(winPos);
		
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (i == winPos) {
				roomPos.addWin(1);
			} else {
				roomPos.addLose(1);
			}
		}
	}

	
	/**
	 * 血战到底 先算部分
	 * **/
	public void resultCalcEx(){
		this.calcSurplusCardList();
		PDKGameResult result = new PDKGameResult(this.room);
		result.resultCalc();
		this.m_RoomDoubleList.add(this.getRoomDouble(this.getWinPos()));

		CommLogD.info("resultCalcEx 00000 pointList="+this.pointList.toString());
		
		if ( !m_bRobCloseCalc  ) {
			
			int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				if (i == this.getFirstOpPos() && this.surplusCardList.get(i) == this.getFirstOpNum()) {
					this.beShutDowList.set(i, true);
				} else 	if(this.surplusCardList.get(i) == cardNum){
					this.beShutDowList.set(i, true);
				}
			}
			
			int robClosePoint = 0;
			if (this.room.getConfigMgr().getGuDingFen() == this.room.cfg.resultCalc) {
				robClosePoint = this.room.getConfigMgr().getRobClosePointByGuDingFen() * this.room.getPlayerNum();
			} else {
				robClosePoint = this.room.getConfigMgr().getRobClosePointByNotGuDingFen();
			}
//			int robCloseAddDouble = this.room.getConfigMgr().getRobCloseAddDouble();
			

			//抢关门失败  没有被反关门
			if(m_RobCloseVic.getPos() >= 0 &&  m_RobCloseVic.getNum() != PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value() && m_ReverseRobCloseVic.getPos() >= 0 &&  m_ReverseRobCloseVic.getNum()  != PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value()){
				for (int i = 0; i < this.room.getPlayerNum(); i++) {
					if(i == m_RobCloseVic.getPos()) continue;
					this.pointList.set(i, this.pointList.get(i)  + robClosePoint);
					this.pointList.set(m_RobCloseVic.getPos(), this.pointList.get(m_RobCloseVic.getPos())  - robClosePoint);
				}
			//抢关门失败  被反关门
			}else if(m_RobCloseVic.getPos() >= 0 &&  m_RobCloseVic.getNum() != PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value() && m_ReverseRobCloseVic.getPos() >= 0 &&  m_ReverseRobCloseVic.getNum()  == PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value()){
				for (int i = 0; i < this.room.getPlayerNum(); i++) {
					if(i == m_RobCloseVic.getPos()) continue;
					if (i == m_ReverseRobCloseVic.getPos()) {
						int point =this.pointList.get(m_RobCloseVic.getPos()) ;
						this.pointList.set(i, this.pointList.get(i)  + robClosePoint /*+ Math.abs( point )*(robCloseAddDouble -1)*/  );
						this.pointList.set(m_RobCloseVic.getPos(), point/**robCloseAddDouble*/  - robClosePoint);
					} else {
						int point =this.pointList.get(i) ;
						this.pointList.set(i, point  + robClosePoint);
						this.pointList.set(m_RobCloseVic.getPos(), this.pointList.get(m_RobCloseVic.getPos())  - robClosePoint);
					}
				}
			//被反关门  
			}else if(m_RobCloseVic.getPos() < 0 && m_ReverseRobCloseVic.getPos() >= 0 &&  m_ReverseRobCloseVic.getNum()  == PDK_ROBCLOSE_STATUS.PDK_ROBCLOSE_STATUS_SUCCESS.value()){
//					int point =this.pointList.get(m_FirstOpVic.getPos()) ;
//					this.pointList.set(m_ReverseRobCloseVic.getPos(), this.pointList.get(m_ReverseRobCloseVic.getPos())  +  Math.abs( point ) *(robCloseAddDouble - 1));
//					this.pointList.set(m_FirstOpVic.getPos(), point*robCloseAddDouble  );
			}
			m_bRobCloseCalc = true;
		}
		CommLogD.info("resultCalcEx 11111 pointList="+this.pointList.toString());
	}
		
	/**
	 * 设置状态
	 * */
	public void setStatus(PDK_GameStatus state){
		if(this.status == state) return;
		this.status = state;
		this.startMS = CommTime.nowMS();
	}
	
	/**
	 * 获取状态
	 * */
	public PDK_GameStatus getStatus(){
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

		this.curRound = new PDKRoomSetSound(this); // 开启第一轮
		return this.curRound.tryStartRound();
	}
	
	/**
	 * 开始设置
	 */
	public void startSet() {
		//是否开启神牌模式
		if (Config.DE_DEBUG())
			godCard();
		
		//设置参与游戏的玩家
		for(RoomPosDelegateAbstract<?> pos : this.room.getPosMgr().posList){
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) pos;
			if((pos.isReady && this.room.getCurSetID() == 1) || (this.room.getCurSetID() > 1 && pos.pid != 0)){
				roomPos.setPlayTheGame(true);
			}
		}
		
		// 洗底牌
		this.setCard = new PDKSetCard(this.room);
		for (int i = 0; i < this.room.geXiPaiPidList().size(); i++) {
			this.setCard.onXiPai();
		}
		this.room.clearXiPaiPidList();
		
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_LAIZI)){
			this.m_Razz = BasePockerLogic.getRandomRazz(PockerListType.POCKERLISTTYPE_TWOEND);
		}
		
		
		int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
				
		for (int j = 0; j < this.room.getPlayerNum(); j++) {
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos((m_OpPos+j)%this.room.getPlayerNum());
			//如果是DEBUG模式发送神牌
			if (Config.DE_DEBUG()) {
				roomPos.init(hMap.get(j));
			} else {
				roomPos.init(this.setCard.popList(cardNum)); 
			}
		}

		
		this.setDefeault();
		m_FirstOpVic.setPos(m_OpPos);
		this.startMS = CommTime.nowMS();
		
		PDKRoomPosMgr<?> roomPosMgr = (PDKRoomPosMgr<?>) this.room.getPosMgr();
		//开始发牌
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			long pid = this.room.getPosMgr().getPos(i).pid;
			if (0 == i) {
				this.getRoomPlayBack().playBack2Pos(i, SPDK_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)), roomPosMgr.getAllPlayBackNotify());
			} else {
				this.room.notify2Pos(i, SPDK_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
			}
		}
		this.room.getPosMgr().setAllLatelyOutCardTime();
		this.room.getTrusteeship().setTrusteeshipState(TrusteeshipState.Normal);
	}


	/**
	 * 局结束
	 */
	public void endSet() {
		
		if (this.status == PDK_GameStatus.PDK_GAME_STATUS_RESULT)
			return;
		
		this.setStatus(PDK_GameStatus.PDK_GAME_STATUS_RESULT);
		
		this.calcPoint();
		
		// 广播
		getRoomPlayBack().playBack2All(SPDK_SetEnd.make(this.room.getRoomID(), this.status.value(), this.startMS, this.m_RoomDoubleList,this.getFirstOpPos(),this.m_RobCloseVic, this.m_ReverseRobCloseVic, this.pointList, this.surplusCardRecordList, this.addDouble, this.beShutDowList));
		roomPlayBack();
		
		if (this.room.getPrizeType() == PrizeType.Gold) {
			for (int i = 0; i < this.room.getPlayerNum(); i++) {
				this.onOpenCard(null, CPDK_OpenCard.make(this.room.getRoomID(), i, 1));
			}
		}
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
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			
			PDKRoom_PosEnd posEnd = roomPos.calcPosEnd();
			goldEnd(i, this.pointList.get(i));
			
			this.setEnd.posResultList.add(posEnd);
		}
		
		room.getPosMgr().setAllLatelyOutCardTime();
		
		this.setEnd.roomDoubleList = this.m_RoomDoubleList;
		this.setEnd.endTime = CommTime.nowSecond();
		
		PDKRoom_SetEnd lSetEnd = this.getNotify_setEnd();
		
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
			PDKRoomPos<?> pos =   (PDKRoomPos<?>) this.room.getPosMgr().getPos(posID);
			if (!RobotMgr.getInstance().isRobot((int) pos.pid)) {
				Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
				player.getFeature(PlayerCurrency.class).goldRoomEnd(shui,room.getBaseMark(),ItemFlow.CreateRoom_PDK,GameType.PDK.value());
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
	public PDKRoom_Set getNotify_set(long pid) {
		PDKRoom_Set ret = new PDKRoom_Set();
		ret.roomID = this.room.getRoomID();
		ret.setID = this.room.getCurSetID();
		ret.startTime = this.startMS;
		ret.state = this.status.value(); 
		ret.opPos = m_OpPos;
		ret.razz = m_Razz;
		ret.firstOpCard = m_FirstOpCard;
		ret.firstOpPos = m_FirstOpVic.getPos();
		ret.isFirstOp = m_bFirstOp;
		ret.roomDoubleList = m_RoomDoubleList;
		ret.robCloseVic = m_RobCloseVic;
		ret.reverseRobCloseVic = m_ReverseRobCloseVic;
		if(null != this.curRound){
			ret.lastOpPos = this.curRound.getLastOpPos();
			ret.opType 	  = this.curRound.getOpCardType();
			ret.cardList  = this.curRound.getCardList();
			ret.opPos 	  = this.curRound.getOpPos();
			ret.isSetEnd    = this.curRound.isSetEnd();
		}
		
		// 每个玩家的牌面
		ret.posInfo = new ArrayList<>();
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			BaseRoom_Pos room_Pos = this.room.getPosMgr().getNotify_PosList().get(i);
						
			PDKRoomSet_Pos roomSet_Pos = new PDKRoomSet_Pos();
			roomSet_Pos.posID = room_Pos.pos;
			roomSet_Pos.pid = room_Pos.pid;
			roomSet_Pos.cards = roomPos.getNotifyCard(pid, this.getOpenCard(i) == 1);
			roomSet_Pos.addDouble = this.getAddDoubleNum(i);
			roomSet_Pos.openCard = this.getOpenCard(i);
			roomSet_Pos.robClose = this.getRobCloseByPos(i);
			roomSet_Pos.point = this.pointList.get(i);
			roomSet_Pos.beShutDow = this.beShutDowList.get(room_Pos.pos);
			for (ArrayList<Integer> sizeList : surplusCardRecordList) {
				roomSet_Pos.surplusCardList.add(sizeList.get(room_Pos.pos));
			}
			ret.posInfo.add(roomSet_Pos);
		}
		
		return ret;
	}
	
	/**
	 * 获取通知设置结束
	 * @return
	 */
	public PDKRoom_SetEnd getNotify_setEnd() {
		return setEnd;
	}

	/***
	 * 托管
	 * @param pos
	 */
	public void roomTrusteeship(int pos) {
		if(this.room.getPrizeType() != PrizeType.Gold)
			return;
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(pos);
		if (this.getStatus() == PDK_GameStatus.PDK_GAME_STATUS_SENDCARD && roomPos.isRobot()) {
			this.checkAiOpenCard(pos);
//			this.checkAiAddDouble(pos);
			return;
		}
		if(null != this.curRound)  this.curRound.roomTrusteeship(pos);
	}
	
	public void onAddDouble(WebSocketRequest request, CPDK_AddDouble addDouble){
		if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_KEJIABEI)) {
			if(null != request) request.error(ErrorCode.NotAllow, "onAddDouble error:do not add double");
			return;
		}
		
		if(this.status != PDK_GameStatus.PDK_GAME_STATUS_SENDCARD){
			if(null != request) request.error(ErrorCode.NotAllow, "onAddDouble error:state is not  PDK_GameStatus.PDK_GAME_STATUS_SENDCARD  state:"+this.status);
			return;
		}
		
		if(this.getAddDoubleNum(addDouble.pos) >= 0){
			if(null != request) request.error(ErrorCode.NotAllow, "onAddDouble error:you already add double");
			return;
		}
		if(null != request) request.response();
		if(PDK_GameStatus.PDK_GAME_STATUS_RESULT != this.status) this.addDoubleNum(addDouble.pos, addDouble.addDouble +1);
		this.getRoomPlayBack().playBack2All(SPDK_AddDouble.make(addDouble.roomID, addDouble.pos, addDouble.addDouble));
	}
	
	
	public void onOpenCard(WebSocketRequest request, CPDK_OpenCard openCard){
		
		if (this.status == PDK_GameStatus.PDK_GAME_STATUS_SENDCARD) {
			if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_KEMINGPAI)) {
				if(null != request) request.error(ErrorCode.NotAllow, "onOpenCard error:do not open card");
				return;
			}
			
			if(this.status != PDK_GameStatus.PDK_GAME_STATUS_SENDCARD){
				if(null != request) request.error(ErrorCode.NotAllow, "onOpenCard error:state is not  PDK_GameStatus.PDK_GAME_STATUS_SENDCARD  state:"+this.status);
				return;
			}
		}else if(PDK_GameStatus.PDK_GAME_STATUS_RESULT == this.status){
			
		}else{
			if(null != request) request.error(ErrorCode.NotAllow, "onOpenCard error:state is not  can open card  state:"+this.status);
			return;
		}
		
		
		
		if(this.getOpenCard(openCard.pos) >= 0){
			if(null != request) request.error(ErrorCode.NotAllow, "onOpenCard error:you already opened");
			return;
		}
		
		if(null != request) request.response();
		PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(openCard.pos);
		this.addOpenCard(openCard.pos, openCard.OpenCard);
		if(openCard.OpenCard == 1){ 
			if(PDK_GameStatus.PDK_GAME_STATUS_RESULT != this.status) this.addDoubleNum(openCard.pos, OPENCARDDOUBLE);
		}
		this.getRoomPlayBack().playBack2All(SPDK_OpenCard.make(openCard.roomID, openCard.pos, openCard.OpenCard, roomPos.privateCards));
	}
	
	
	public void onRobClose(WebSocketRequest request, CPDK_RobClose robClose){
		if (!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_QIANGGUANMEN)) {
			request.error(ErrorCode.NotAllow, "onRobClose error:do not PDK_WANFA_QIANGGUANMEN");
			return;
		}
		
		if(this.status != PDK_GameStatus.PDK_GAME_STATUS_SENDCARD){
			request.error(ErrorCode.NotAllow, "onRobClose error:state is not  PDK_GameStatus.PDK_GAME_STATUS_SENDCARD  state:"+this.status);
			return;
		}
		
		if(this.getRobCloseByPos(robClose.pos) >= 0){
			request.error(ErrorCode.NotAllow, "onRobClose error:you already rob close pos");
			return;
		}
		
		request.response();
		this.addRobCloseByPos(robClose.pos, robClose.robClose);
		this.getRoomPlayBack().playBack2All(SPDK_RobClose.make(robClose.roomID, robClose.pos, robClose.robClose));
	}
		
	/**
	 * 加倍倍数
	 * */
	public int getAddDoubleNum(int pos){
		return this.getNumByList(this.addDouble, pos);
	}
	
	/**
	 * 加倍倍数
	 * */
	public void addDoubleNum(int pos, int Num){
		this.addNumByList(this.addDouble, pos, Num);
	}
	
	
	/**
	 * 翻牌
	 * */
	public int  getOpenCard(int pos){
		return this.getNumByList(this.openCardList, pos);
	}
	
	/**
	 * 翻牌倍数
	 * */
	public void addOpenCard(int pos, int Num){
		this.addNumByList(this.openCardList, pos, Num);
	}
	
	
	/**
	 * 抢关门
	 * */
	public int  getRobCloseByPos(int pos){
		return this.getNumByList(this.robCloseList, pos);
	}
	
	/**
	 * 抢关门倍数
	 * */
	public void addRobCloseByPos(int pos, int Num){
		this.addNumByList(this.robCloseList, pos, Num);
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
//			CommLogD.info("getNumByList num:%s ,pos:%s", flag, pos);
//			if(this.openCardList.size() > 0) {
//				CommLogD.info("this.getNumByList.toString():%s", list.toString());
//			}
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
	 * 获取抢关门玩家个数
	 * **/
	public int getRobClosePlayerNum(){
		int count = 0;
		for (Victory victory : this.robCloseList) {
			if (null != victory && victory.getNum() > 0) {
				count++;
			}
		}
		return count;
	}
	
	/**
	 * 获取阶段时间
	 * @return
	 */
	public int getWaitTimeByStatus() {
		int waitTime  = 0;
		switch (this.status) {
		case PDK_GAME_STATUS_SENDCARD:
			int cardNum = this.room.getConfigMgr().getHandleCard().get(this.room.cfg.cardNum);
			waitTime = 100 * cardNum * this.room.getPlayerNum() + 1000;
			if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_KEJIABEI) || this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_QIANGGUANMEN)){
				waitTime += 15000;
			}
			break;
//		case PDK_GAME_STATUS_COMPAER_ONE:
//			waitTime = 5000;
//			break;
		case PDK_GAME_STATUS_COMPAER_SECOND:
			waitTime = 15000;
			break;
		case PDK_GAME_STATUS_RESULT:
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
		if (this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_SHOUJUHEITAO3) && this.room.getCurSetID() > 1) {
			this.m_OpPos = this.room.getLastWinPos();
			this.m_FirstOpCard = 0;
			return;
		}
		
		PDKRoomPosMgr<?> roomPosMgr = (PDKRoomPosMgr<?>) this.room.getPosMgr();
		for (int i = PockerColorType.POCKER_COLOR_TYPE_HEART.value(); i >= 0; i--) {
			for (Byte j = 0; j < BasePocker.ONE_COLOR_POCKER_COUNT; j++) {
				byte card = BasePocker.PockerList_TWOEnd[j + i * BasePocker.ONE_COLOR_POCKER_COUNT];
				int pos = roomPosMgr.checkCard(card);
				if(pos >= 0){
					this.m_OpPos = pos;
					m_FirstOpCard = card;
					return;
				}
			}
		}
	}
	
	/**
	 * @return curRound
	 */
	public PDKRoomSetSound getCurRound() {
		return curRound;
	}
	
	
	/**
	 * 获取房间回放记录
	 * @return
	 */
	public RoomPlayBack getRoomPlayBack() {
		if (null == this.roomPlayBack)
			this.roomPlayBack = new PDKRoomPlayBackImpl(this.room.getPosMgr());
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
	 * 设置神牌
	 */
	private void godCard () {
		List<Byte> cards1 = new ArrayList<Byte>(this.room.cfg.cardNum);
		cards1.add(new Byte((byte) 3));
		cards1.add(new Byte((byte) 63));
		cards1.add(new Byte((byte) 38));
		cards1.add(new Byte((byte) 44));
		cards1.add(new Byte((byte) 46));
		cards1.add(new Byte((byte) 45));
		cards1.add(new Byte((byte) 30));
		cards1.add(new Byte((byte) 12));
		cards1.add(new Byte((byte) 58));
		cards1.add(new Byte((byte) 54));
		cards1.add(new Byte((byte) 41));
		cards1.add(new Byte((byte) 23));
		cards1.add(new Byte((byte) 26));
		cards1.add(new Byte((byte) 56));
		cards1.add(new Byte((byte) 51));
		cards1.add(new Byte((byte) 19));
//		cards1.add(new Byte((byte) 21));
//		cards1.add(new Byte((byte) 4));
//		cards1.add(new Byte((byte) 0x03));
//		cards1.add(new Byte((byte) 13));
//		cards1.add(new Byte((byte) 55));
//		cards1.add(new Byte((byte) 43));
//		cards1.add(new Byte((byte) 29));
//		cards1.add(new Byte((byte) 39));
		
		List<Byte> cards2 = new ArrayList<Byte>(this.room.cfg.cardNum);
		cards2.add(new Byte((byte) 11));
		cards2.add(new Byte((byte) 27));
		cards2.add(new Byte((byte) 43));
		cards2.add(new Byte((byte) 35));
		cards2.add(new Byte((byte) 5));
		cards2.add(new Byte((byte) 62));
		cards2.add(new Byte((byte) 24));
		cards2.add(new Byte((byte) 40));
		cards2.add(new Byte((byte) 6));
		cards2.add(new Byte((byte) 42));
		cards2.add(new Byte((byte) 29));
		cards2.add(new Byte((byte) 25));
		cards2.add(new Byte((byte) 57));
		cards2.add(new Byte((byte) 28));
		cards2.add(new Byte((byte) 60));
		cards2.add(new Byte((byte) 7));
//		cards2.add(new Byte((byte) 0x23));
//		cards2.add(new Byte((byte) 0x19));
//		cards2.add(new Byte((byte) 0x29));
//		cards2.add(new Byte((byte) 0x39));
//		cards2.add(new Byte((byte) 0x2A));
//		cards2.add(new Byte((byte) 0x17));
//		cards2.add(new Byte((byte) 0x3A));
//		cards2.add(new Byte((byte) 0x18));
		
		List<Byte> card3 = new ArrayList<Byte>(this.room.cfg.cardNum);
		card3.add(new Byte((byte) 13));
		card3.add(new Byte((byte) 61));
		card3.add(new Byte((byte) 21));
		card3.add(new Byte((byte) 37));
		card3.add(new Byte((byte) 53));
		card3.add(new Byte((byte) 52));
		card3.add(new Byte((byte) 22));
		card3.add(new Byte((byte) 4));
		card3.add(new Byte((byte) 20));
		card3.add(new Byte((byte) 36));
		card3.add(new Byte((byte) 55));
		card3.add(new Byte((byte) 8));
		card3.add(new Byte((byte) 39));
		card3.add(new Byte((byte) 9));
		card3.add(new Byte((byte) 59));
		card3.add(new Byte((byte) 0x0c));
//		card3.add(new Byte((byte) 0x0b));
//		card3.add(new Byte((byte) 0x09));
//		card3.add(new Byte((byte) 0x1c));
//		card3.add(new Byte((byte) 0x2c));
//		card3.add(new Byte((byte) 0x2e));
//		card3.add(new Byte((byte) 0x07));
//		card3.add(new Byte((byte) 0x0e));
//		card3.add(new Byte((byte) 0x0c));
		
		
		
		List<Byte> card4 = new ArrayList<Byte>(this.room.cfg.cardNum);
		card4.add(new Byte((byte) 0x26));
		card4.add(new Byte((byte) 0x15));
		card4.add(new Byte((byte) 0x24));
		card4.add(new Byte((byte) 0x03));
		card4.add(new Byte((byte) 0x04));
		card4.add(new Byte((byte) 0x26));
		card4.add(new Byte((byte) 0x15));
		card4.add(new Byte((byte) 0x24));
		card4.add(new Byte((byte) 0x03));
		card4.add(new Byte((byte) 0x04));
		card4.add(new Byte((byte) 0x26));
		card4.add(new Byte((byte) 0x15));
		card4.add(new Byte((byte) 0x24));
		card4.add(new Byte((byte) 0x03));
		card4.add(new Byte((byte) 0x04));
		card4.add(new Byte((byte) 0x26));
		card4.add(new Byte((byte) 0x03));
		card4.add(new Byte((byte) 0x04));
		card4.add(new Byte((byte) 0x26));
		card4.add(new Byte((byte) 0x15));
		card4.add(new Byte((byte) 0x24));
		card4.add(new Byte((byte) 0x03));
		card4.add(new Byte((byte) 0x04));
		card4.add(new Byte((byte) 0x26));


		
		hMap.put(0, cards1);
		hMap.put(1, cards2);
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
	 * @return m_Razz
	 */
	public byte getRazz() {
		if(m_Razz == -1){
			CommLogD.error("getRazz error: m_Razz == -1");
		}
		return m_Razz;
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
	 * @return m_RobClosePos
	 */
	public int getRobClosePos() {
		return m_RobCloseVic.getPos();
	}


	/**
	 * @param m_RobClosePos 要设置的 m_RobClosePos
	 */
	public void setRobCloseNum(int num) {
		this.m_RobCloseVic.setNum(num);
	}
	
	/**
	 * @return m_RobClosePos 
	 */
	public int getRobCloseNum() {
		return this.m_RobCloseVic.getNum();
	}


	/**
	 * @return m_ReverseRobClosePos
	 */
	public int getReverseRobClosePos() {
		return m_ReverseRobCloseVic.getPos();
	}


	/**
	 * @param m_ReverseRobClosePos 要设置的 m_ReverseRobClosePos
	 */
	public void setReverseRobCloseNum(int num) {
		this.m_ReverseRobCloseVic.setNum(num); 
	}

	/**
	 * @param m_ReverseRobClosePos 要设置的 m_ReverseRobClosePos
	 */
	public void setReverseRobClosePos(int pos) {
		this.m_ReverseRobCloseVic.setPos(pos);
	}

	/**
	 * @return m_RoomDouble
	 */
	public int getRoomDouble(int pos) {
		return Math.max(1,  this.m_RoomDouble);
	}


	/**
	 * @param m_RoomDouble 要设置的 m_RoomDouble
	 */
	public void addRoomDouble(int pos,int roomAddDouble) {
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_MAXZHADAN)  ){
			if (m_AddRoomDoubleCount >= this.room.getConfigMgr().getMaxRoomAddDouble()) {
				return;
			} else {
				m_AddRoomDoubleCount++;
			}
		}
		this.m_RoomDouble *= roomAddDouble;
	}

	/**
	 * 检查机器人是否明牌
	 * */
	public void checkAiOpenCard(int pos) {
		if(!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_KEMINGPAI)) return;
		if(this.getOpenCard(pos) >= 0) return;
		int aiOpenCard = this.room.getConfigMgr().getAiOpenCard();
		if (Math.random() * 100 > 100 -  aiOpenCard) {
			this.onOpenCard(null, CPDK_OpenCard.make(this.room.getRoomID(), pos, 1));
		}else{
			this.onOpenCard(null, CPDK_OpenCard.make(this.room.getRoomID(), pos, 0));
		}
	}
	
	/**
	 * 检查机器人是否加倍
	 * */
	public void checkAiAddDouble(int pos) {
		if(!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_KEJIABEI)) return;
		if(this.getAddDoubleNum(pos) >= 0) return;
		int aiAddDouble = this.room.getConfigMgr().getAiAddDouble();
		ArrayList<Integer> addDoubleList = this.room.getConfigMgr().getAddDoubleList();
		if (Math.random() * 100 >  aiAddDouble) {
			this.onAddDouble(null, CPDK_AddDouble.make(this.room.getRoomID(), pos, addDoubleList.get((int) (Math.random() * addDoubleList.size()))));
		}else{
			this.onAddDouble(null, CPDK_AddDouble.make(this.room.getRoomID(), pos, 0));
		}
	}


	/**
	 * @return m_FirstOpPos
	 */
	public int getFirstOpPos() {
		return m_FirstOpVic.getPos();
	}
	
	/**
	 * @return m_FirstOpPos
	 */
	public int getFirstOpNum() {
		return m_FirstOpVic.getNum();
	}
	
	/**
	 * @return m_FirstOpPos
	 */
	public void setFirstOpNum(int num) {
		 m_FirstOpVic.setNum(num);
	}

	
	/**
	 * 计算剩余牌数
	 * **/
	@SuppressWarnings("unchecked")
	public void calcSurplusCardList(){
		for (int i = 0; i < this.room.getPlayerNum(); i++) {
			PDKRoomPos<?> roomPos = (PDKRoomPos<?>) this.room.getPosMgr().getPos(i);
			if(roomPos.privateCards.size() > 0){ 
				this.surplusCardList.set(i, roomPos.privateCards.size());
			}else{
				this.surplusCardList.set(i, 0);
			}
		}
		ArrayList<Integer> temp = (ArrayList<Integer>) surplusCardList.clone();
		this.surplusCardRecordList.add(temp);
	}


	/**
	 * @return m_bRobCloseCalc
	 */
	public boolean isRobCloseCalc() {
		return m_bRobCloseCalc;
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
}
