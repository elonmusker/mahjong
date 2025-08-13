package com.ddm.server.business.global.pk.sss;

import com.ddm.common.cenum.CEnum.ClassType;
import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.RoomState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PKCEnum.SSSDaQiang;
import com.ddm.common.cenum.PKCEnum.SSSDiFen;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.cclass.common.pocker.PKRoom_RecordPosInfo;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoomSet_End;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Cfg;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Record;
import com.ddm.common.proto.c2s.cclass.sss.SSSRoom_Set;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.cclass.sss.newsss.CardRankEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.CardSuitEnum;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.common.proto.c2s.iclass.SPlayer_XiPai;
import com.ddm.common.proto.c2s.iclass.pk.SPK_RoomEndResult;
import com.ddm.common.proto.c2s.iclass.sss.CSSS_Ranked;
import com.ddm.common.proto.c2s.iclass.sss.SSSS_GetRoomInfo;
import com.ddm.common.proto.c2s.iclass.sss.SSSS_RoomEnd;
import com.ddm.common.proto.c2s.iclass.sss.SSSS_RoomRecord;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.entity.GameJson;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.delegate.PockerRoom;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameRoomPlayerBO;
import com.google.gson.Gson;

import java.util.*;

/**
 * 十三水 房间
 * 
 * @author Huaxing
 * @param <T>
 *
 */

public class SSSRoom<T> extends PockerRoom<T> {
	public SSSRoom_Cfg cfg = null;// 开房配置
	public List<SSSRoomSet> historySet = new ArrayList<>(); // 历史局
	public SSSRoomSet curSet = null; // 当前局
	public List<List<PlayerResult>> playerResult = new ArrayList<List<PlayerResult>>();
	public List<PKRoom_RecordPosInfo> countRecords = new ArrayList<PKRoom_RecordPosInfo>();
	public PockerCard mapai;
	private long zhuanjia = -1;// 庄家ID
	private int beishu = 1;
	private int xiPaiNum = 0;

	private Map<Long, Integer> xiPaiList = new HashMap<Long, Integer>();
	/**
	 * 记录第一个用户的牌
	 */
	private List<String> playerCard = new ArrayList<String>();

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Override
	public void createInit(long ownerID, String key) {
		this.cfg = (SSSRoom_Cfg) this.bRoomConfigure.getRoomCfg();
		this.m_createSec = CommTime.nowSecond();
		
		this.m_posMgr = new SSSRoomPosMgr(this);
		if (this.getRoomConfigure().getCreateType() == CreateType.NORMAL.value()) {
			this.m_posMgr.getPos(0).setReady(true);
		}
		if (getPrizeType() == PrizeType.RoomCard && (this.isMapai() || this.isMapaiHei())) {
			this.initMapai();
		}

		// 将配置转成JSON
		GameJson<SSSRoom_Cfg> gameJson = new GameJson<SSSRoom_Cfg>(this.cfg);
		String dataJsonCfg = gameJson.toJson(SSSRoom_Cfg.class);

		m_GameRoomBO.setCreateTime(this.m_createSec);
		m_GameRoomBO.setSetCount(this.cfg.setCount);
		m_GameRoomBO.setPlayerNum(ShareDefine.MAXPLAYERNUM_NN);
		m_GameRoomBO.setDataJsonCfg(dataJsonCfg);
		m_GameRoomBO.setType(ClassType.PK.value());
		m_GameRoomBO.insert_sync();

//		setContinueTime(this.getPlayerNum()*7000);
	}

	public boolean isMapai() {
		return this.cfg.kexuanwanfa.contains(0);
	}
	
	public boolean isMapaiHei() {
		return this.cfg.kexuanwanfa.contains(1);
	}
	
	public boolean isGuipai() {
		return this.cfg.kexuanwanfa.contains(2);
	}

	public long getZJ() {
		return this.zhuanjia;
	}

	public void setZJ(long zjid) {
		this.zhuanjia = zjid;
	}

	public void setBS(int beishu) {
		this.beishu = beishu;
	}

	public int getBS() {
		return this.beishu;
	}
	
	public int getBaseScore() {
		return SSSDiFen.valueOf(this.cfg.difen).value();
	}

	public int getGunBS() {
		return SSSDaQiang.valueOf(this.cfg.daqiang).value();
	}
	public void setBeishu(WebSocketRequest request, long pid, int pos, int beishu) {
		this.curSet.setBeiShu(pid, pos, beishu);
		request.response();
	}
	
	
	public int getXiPaiNum () {
		return this.xiPaiNum;
	}
	
	public void addXiPaiNum (boolean isClean) {
		if (isClean) {
			this.xiPaiNum = 0;
			return;
		}
		this.xiPaiNum++;
	}
	
	public boolean xiPai(long pid)
	{
		if (!xiPaiList.containsKey(pid)) {
			xiPaiList.put(pid, 1);
			notify2All(SPlayer_XiPai.make(getRoomID(), pid,ClassType.PK));
			addXiPaiNum(false);
			return true;
		} else {
			int curcnt = xiPaiList.get(pid);
			int totalcnt =this.cfg.setCount;
			if(curcnt < totalcnt)
			{
				xiPaiList.put(pid, curcnt + 1);
				if (null != this.curSet) {
					this.curSet.setXiPai(pid);
				}
				notify2All(SPlayer_XiPai.make(getRoomID(), pid,ClassType.PK));
				addXiPaiNum(false);
				return true;
			}
			else
			{
				return false;
			}
		}
	}

	public boolean isZJModel() {
		if (this.cfg.zhuangjiaguize == -1) {
			return false;
		} else {
			return true;
		}
	}

	public void initMapai() {
		if (isMapaiHei()) {
			this.mapai = new PockerCard(CardSuitEnum.SPADES, CardRankEnum.CARD_FIVE);
		} else {
			Random random = new Random();
			int randNum = random.nextInt(4);
			int randNum2 = random.nextInt(13);
			this.mapai = new PockerCard(CardSuitEnum.values()[randNum], CardRankEnum.values()[randNum2]);
		}
		

	}

	/**
	 * 房间内玩家的牌已经准备好了
	 * 
	 * @param request
	 * @param isReady
	 * @param pid
	 * @param posIndex
	 */
	public void playerCardReady(WebSocketRequest request, boolean isReady, long pid, int posIndex, CSSS_Ranked req,
			boolean isSpecial) {
		lock();
		do {
			if (!cardReady(request, isReady, pid, posIndex, req, isSpecial))
				return;
		} while (false);
		unlock();
	}

	/**
	 * 牌准备
	 * 
	 * @param request
	 * @param isReady
	 * @param pid
	 * @param posIndex
	 * @param req
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	public boolean cardReady(WebSocketRequest request, boolean isReady, long pid, int posIndex, CSSS_Ranked req,
			boolean isSpecial) {
		SSSRoomPos pos = (SSSRoomPos) this.m_posMgr.getPos(posIndex);
		if (null == pos) {
			request.error(ErrorCode.NotAllow, "cardReady not find posIndex:" + (posIndex));
			return false;
		}

		if (null == curSet) {
			request.error(ErrorCode.NotExist_CurSet, "cardReady not curset null ");
			return false;
		}

		if (!isSpecial) {

			if (null == req) {
				request.error(ErrorCode.NotExist_Ranked, "cardReady not CSSS_Ranked null ");
				return false;
			}

			if (req.pid == 0L || pid == 0L) {
				request.error(ErrorCode.NotExist_Ranked, "cardReady not find pid " + pid);
				return false;
			}

			if (null != req.dunPos) {
				if (req.dunPos.first.size() <= 0) {
					request.error(ErrorCode.NotAllow, "cardReady req.dunPos.first.size 0");
					return false;
				}
			} else if (null == req.dunPos) {
				request.error(ErrorCode.NotAllow, "cardReady not req.dunPos null");
				return false;
			}
		}

		if(pos.isCardReady())
		{
			request.error(ErrorCode.NotAllow, "card alread Ready!");
			return false;
		}
		
		if (!curSet.setRankeds(req, posIndex, isSpecial)) {
			request.error(ErrorCode.Card_Error, "Card Error ");
			return false;
		}

		if (!curSet.checkRanked(pid)) {
			request.error(ErrorCode.Card_Error, "Card Error ");
			return false;
		}
	
		pos.playerCardReady(request, isReady, pid);
		return true;
	}

	// 获取每局记录
	@SuppressWarnings("unchecked")
	public T getRecord() {
		List<SSSRoomSet_End> records = new ArrayList<>();
		for (SSSRoomSet set : historySet) {
			records.add(set.getNotify_setEnd());
		}
		return (T) SSSS_RoomRecord.make(records);
	}

	@Override
	public GameType getGameType() {
		return GameType.SSS;
	}

	@Override
	public ItemFlow getItemFlow() {
		return ItemFlow.CreateRoom_SSS;
	}

	@Override
	public int getHistorySet() {
		return historySet.size();
	}

	@Override
	public int getPaymentRoomCardType() {
		return cfg.paymentRoomCardType ;
	}

	@Override
	public int getCount() {
		return cfg.setCount;
	}

	@Override
	public void setCurSet(T curSet) {
		if (curSet == null) {
			this.curSet = null;
		} else {
			this.curSet = (SSSRoomSet) curSet;
		}
	}

	@SuppressWarnings("unchecked")
	@Override
	public T getCurSet() {
		// TODO Auto-generated method stub
		return (T) this.curSet;
	}

	@Override
	public boolean getCurSetUpdate(int sec) {
		// TODO Auto-generated method stub
		return curSet.update(sec);
	}

	@Override
	public void addHistorySet() {
		if (!historySet.contains(curSet)){
			historySet.add(curSet);
			m_GameRoomBO.saveEndTime(CommTime.nowSecond());
		}
	}



	@Override
	public void roomTrusteeship(int pos) {
		
//		if (getPrizeType() == PrizeType.Gold ) {
			if (curSet != null ) {
				curSet.cardReadyTrusteeship11(-1);
			}
//		}

	}

	@Override
	public long getRoomID() {
		return m_GameRoomBO.getId();
	}



	@Override
	public void startNewSet() {
		this.curSetID++;
		// 每个位置，清空准备状态
		
		this.curSet = new SSSRoomSet(this.getCurSetID(), this);
	}

	@Override
	public void setEndRoom() {

		//如果没有玩过游戏的玩家退房卡
		this.giveBackOnMidWay();

		
		// 房间管理注销
		SSSRoomRecord record = null;
		if (historySet.size() > 0) {
			// 增加房局记录
			RoomRecordMgr.getInstance().add(this, this.getGameType());
			record = (SSSRoomRecord) RoomRecordMgr.getInstance().getRoom(this.getRoomID());
			SSSRoom_Record sRecord = record.getShortInfo();
			sRecord.recordPosInfosList = countRecords;
			sRecord.key = this.getRoomKey();
			notify2All(SSSS_RoomEnd.make(sRecord));
			// FamilyManager.getInstance().onSSSEndRoom(record);
			refererReceiveList();
		} else {
			m_GameRoomBO.del();
		}
	}

	@Override
	public void calcEnd() {

		GameRoomPlayerBO roomPlayerBO = null;
		for (RoomPosDelegateAbstract<?> pos : this.m_posMgr.posList) {
			SSSRoomPos<?> sssPos = (SSSRoomPos<?>) pos;
			if (null == sssPos)
				continue;
			if (!sssPos.isPlayTheGame())
				continue;
			roomPlayerBO = new GameRoomPlayerBO();
			// m_GameRoomBO.setFinalPoint(pos.posID, pos.point);
//			List<Integer> intList = getBigWinnerList();

			PKRoom_RecordPosInfo countRecord = (PKRoom_RecordPosInfo) pos.getResults();
			if (countRecord != null) {
//				for (int i = 0, size = intList.size(); i < size; i++) {
//					if (pos.posID == intList.get(i))
//						countRecord.setBigWinner(1);
//				}
				countRecords.add(countRecord);
			}
			if (PrizeType.Gold.equals(getPrizeType()))
				return;
			roomPlayerBO.setPid(pos.pid);
			roomPlayerBO.setRoomID(getRoomID());
			roomPlayerBO.setRoomType(getPrizeType().value());
			roomPlayerBO.setType(ClassType.PK.value());
			roomPlayerBO.insert();

		}
		if (null != m_GameRoomBO) {
			SPK_RoomEndResult sEndResult = getRoomEndResult();
			if (null != sEndResult) {
				String gsonEndResult = new Gson().toJson(sEndResult);
				m_GameRoomBO.setDataJsonRes(gsonEndResult);
			}
		}
		String playerPosList = new Gson().toJson(this.m_posMgr.getRoomPlayerPosList());
		m_GameRoomBO.setPlayerList(playerPosList);
		m_GameRoomBO.setEndTime(CommTime.nowSecond());
		m_GameRoomBO.saveAll();
		// 计算最佳牌型， 通知到公会排行榜
	}

	public int getMaxPoint() {
		int max = 0;
		for (RoomPosDelegateAbstract<?> pos : this.m_posMgr.posList) {
			if (pos.point > max) {
				max = pos.point;
			}
		}
		return max;
	}

//	public List<Integer> getBigWinnerList() {
//		List<Integer> intlist = new ArrayList<Integer>();
//		int max = getMaxPoint();
//		for (RoomPosDelegateAbstract<?> pos : this.m_posMgr.posList) {
//			SSSRoomPos<?> sssPos = (SSSRoomPos<?>) pos;
//			if (null == sssPos)
//				continue;
//			if (!sssPos.isPlayTheGame())
//				continue;
//			if (max == pos.point) {
//				intlist.add(pos.posID);
//			}
//		}
//		return intlist;
//	}
	
	//解散房间
	@Override
	public  boolean isAllAgree(){
		return this.m_posMgr.isAllAgreeEx(((SSSRoomPosMgr<?>) this.m_posMgr).getPlayerNum());
	}
	

	@SuppressWarnings("unchecked")
	@Override
	public T getAllDisplayInfo(long pid) {
		SSSS_GetRoomInfo ret = new SSSS_GetRoomInfo();
		this.getBaseRoomInfo(ret);
		
		ret.cfg = this.cfg; // 开房配置
		ret.mapai = this.mapai == null ? "" : this.mapai.toString();
		ret.zjid = this.getZJ();
//		ret.huase = this.cfg.huase;
		ret.playerResult = playerResult;
		
		ret.beishu =this.cfg.zhuangjiaguize == 4? this.beishu:0;
		if (PrizeType.RoomCard.equals(PrizeType.RoomCard) && this.isMapai()) {
			ret.mapai = this.mapai.toString();
		}
		if (null != this.curSet) {
			ret.rankeds = this.curSet.getAllRankeds();
			ret.set = this.curSet.getNotify_set(pid);
		} else {
			ret.set = new SSSRoom_Set(); // 当前局的信息
			ret.rankeds = new ArrayList<CSSS_Ranked>();
		}

		
		return (T) ret;
	}

	@Override
	public void cancelTrusteeship(RoomPosDelegateAbstract<?> pos) {
//		if (getPrizeType() == PrizeType.Gold ) {
			SSSRoomPos<?> roomPos = (SSSRoomPos<?>) pos;
			if (curSet != null && !roomPos.isCardReady()) {
				curSet.cardReadyTrusteeship11(pos.posID);
			}
//		}
	}

	/**
	 * 主线程执行时间
	 */
	@Override
	public int getTimerTime() {
		return 200;
	}

	public SPK_RoomEndResult getRoomEndResult() {
		SPK_RoomEndResult sRoomEndResult = new SPK_RoomEndResult();
		sRoomEndResult.key = getRoomKey();
		sRoomEndResult.roomId = getRoomID();
		sRoomEndResult.setId = this.getHistorySet();
		sRoomEndResult.endTime = CommTime.nowSecond();
		sRoomEndResult.countRecords = countRecords;
		sRoomEndResult.ownerID = getOwnerID();
		return sRoomEndResult;
	}

	@Override
	public void RobotDeal(int pos) {
		// TODO Auto-generated method stub
	}


	public List<String> getPlayerCard() {
		return playerCard;
	}

	public void setPlayerCard(List<String> playerCard) {
		this.playerCard = playerCard;
	}

	@Override
	public boolean onXiPai(long pid) {
		// TODO 自动生成的方法存根
		return xiPai(pid);
	}

	@Override
	public void startGameBase(WebSocketRequest request, long pid,
			RoomPosMgrDelegateAbstract<?> m_posMgr2) {
	
	}
	
	public int getSSSPlayerNum () {
		return ((SSSRoomPosMgr<?>) this.m_posMgr).getAllPlayerNum();
	}
	
	@SuppressWarnings("rawtypes")
	public List<SSSRoomPos> getAllSSSRoomPosList() {
		return ((SSSRoomPosMgr<?>) this.m_posMgr).getAllSSSRoomPosList();

	}
	
	/*
	 * 开始游戏的其他条件 条件不满足不进入
	 * */
	public boolean startGameOtherCondition(WebSocketRequest request, long pid) {
		if (((SSSRoomPosMgr<?>) this.m_posMgr).isSSSAllReady()) {
			return true;
		} else {
			request.error(ErrorCode.NotAllow, "ready player is last two!");
			return false;
		}
	}

	/*
	 * 加入房间的其他条件 条件不满足不进入
	 * */
	@Override
	public boolean enterRoomOtherCondition(long pid){
		if(this.cfg.isKeptOutAfterStartGame && this.getState() != RoomState.Init) {
			return false;
		}
		return true;
	}
	
	
	/*
	 * 主动离开房间的其他条件 条件不满足不退出
	 * */
	@Override
	public boolean exitRoomOtherCondition(WebSocketRequest request, long pid, int posIndex){
		// 玩家玩过游戏就不能离开
		SSSRoomPos<?> pos = (SSSRoomPos<?>) this.m_posMgr.getPos(posIndex);
		if (pos != null && pos.isPlayTheGame()) {
			request.error(ErrorCode.ExitROOM_ERROR, "pos.isPlayTheGame():" + pos.isPlayTheGame());
			return false;
		}
		return true;
	}
	
	@Override
	public void cleanEndRoom() {
		// 清空历史局
		this.historySet.clear();
		// 当前局
		this.curSet = null;
	}

	
}
