package com.ddm.server.business.global.pk.sss;

import BaseCommon.CommLog;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.SetState;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.sss.*;
import com.ddm.common.proto.c2s.cclass.sss.entity.PlayerResult;
import com.ddm.common.proto.c2s.cclass.sss.newsss.PockerCard;
import com.ddm.common.proto.c2s.iclass.sss.*;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequestDelegate;
import com.ddm.server.business.global.club.ClubMgr;
import com.ddm.server.business.global.pk.sss.newsss.Dealer;
import com.ddm.server.business.global.pk.sss.newsss.PlayerData;
import com.ddm.server.business.global.pk.sss.newsss.PlayerDun;
import com.ddm.server.business.global.pk.sss.newsss.ranking.RankingFacade;
import com.ddm.server.business.global.room.delegate.RoomPosDelegateAbstract;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerCurrency;
import com.ddm.server.core.database.game.bo.GameSetBO;
import com.google.gson.Gson;

import java.util.*;

/**
 * 十三水一局游戏逻辑
 */
public class SSSRoomSet extends TimerTask {
	public Hashtable<Integer, SSSSetPos> posDict = new Hashtable<>(); // 每个位置信息
	public SSSRoom<?> room = null;
	public int setID = 0;
	public long startMS = 0;
	public final int InitTime = 4500;
	public SetState state = SetState.Waiting;// 牌局状态
	public Dealer dealer = new Dealer();
	public SSSRoomSet_End setEnd = new SSSRoomSet_End();
	public SSSS_RankingResult sRankingResult;
	public PlayerResult fourbagger;// 全垒打
	public GameSetBO bo = null;
	Map<Long, Integer> beishulist = new HashMap<Long, Integer>();
	Timer timer = new Timer();// 倍率计时

	// 参与的玩家人数
	public int playerNum;
	HashMap<Integer, List<PockerCard>> hMap = new HashMap<Integer, List<PockerCard>>();
	private ArrayList<String> first = null;
	private ArrayList<String> second = null;
	private ArrayList<String> third = null;
	private ArrayList<PockerCard> seconds = null;
	private ArrayList<PockerCard> thirds = null;
	private long setStartTime = 0;
	private int playerMaxNum = 8;
	@SuppressWarnings("rawtypes")
	public SSSRoomSet(int setID, SSSRoom room) {
		this.startMS = CommTime.nowMS();
		this.room = room;
		this.playerNum = room.getSSSPlayerNum();
		this.playerMaxNum = room.getPlayerNum();
		this.setID = setID;
		this.startSet();
		
		ClubMgr.getInstance().roomSetIDChange(room.getClubID(), room.getRoomID(), room.getRoomKey(), room.getCurSetID());
	}

	/**
	 * 开始设置
	 */
	public void startSet() {
		// 庄家处理
		if (this.room.isZJModel()) {
			zjDeal();
		}
		if (this.room.cfg.zhuangjiaguize == 4) {
			this.room.notify2All(SSSS_BeiShuSelect.make(this.room.getRoomID()));
			timer.schedule(this, 10 * 1000);
		} else {
			startGame();
		}

	}

	public void setBeiShu(long pid, int pos, int beishu) {
		if (!SetState.Waiting.equals(this.state)) {
			return;
		}
		if (!this.beishulist.containsKey(pid)) {
			this.beishulist.put(pid, beishu);
			if (beishulist.size() == this.playerNum) {
				timer.cancel();
				timer = null;
				// 确认庄家，广播
				beishuD();
				startGame();
			}
		}
	}

	@SuppressWarnings("rawtypes")
	private void beishuD() {
		int max = 1;
		if (beishulist.size() != 0) {

			for (Integer value : beishulist.values()) {
				if (max < value) {
					max = value;
				}
			}
			if (max == 1) {
				// 随机
				Random random = new Random();
				int ran = random.nextInt(playerNum);
				this.room.setZJ(getPid(ran));
				this.room.setBS(max);
				this.room.notify2All(SSSS_ZJBeiShu.make(this.room.getRoomID(), ran, max));
			} else {
				List<Long> list = new ArrayList<Long>();
				Iterator iter = beishulist.entrySet().iterator();
				while (iter.hasNext()) {
					Map.Entry entry = (Map.Entry) iter.next();
					long key = (long) entry.getKey();
					int val = (int) entry.getValue();
					if (max == val) {
						list.add(key);
					}
				}
				if (list.size() > 0) {
					Random random = new Random();
//					int ran = random.nextInt(playerNum);
					Long pid = list.get(random.nextInt(list.size()));
					this.room.setZJ(pid);
					this.room.setBS(max);
					this.room.notify2All(SSSS_ZJBeiShu.make(this.room.getRoomID(),
							this.room.getPosMgr().getPosByPid(this.room.getZJ()).posID, max));
				}
			}
		} else {
			// 随机
			Random random = new Random();
			int ran = random.nextInt(playerNum);
			this.room.setZJ(getPid(ran));
			this.room.setBS(max);
			this.room.notify2All(SSSS_ZJBeiShu.make(this.room.getRoomID(), ran, max));
		}

	}

	private void startGame() {
		//设置参与游戏的玩家


		
		for (int i = 0; i < playerMaxNum; i++) {
			SSSRoomPos<?> sssRoomPos= (SSSRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (sssRoomPos == null || sssRoomPos.pid == 0)
				continue;
			
			if (sssRoomPos.isReady && this.room.getCurSetID() == 1 || (sssRoomPos.isGameReady() && this.room.getCurSetID() > 1 && sssRoomPos.pid != 0)) {
				sssRoomPos.setPlayTheGame(true);
			}
			
		}
		this.room.getPosMgr().clearReady();
		
		this.dealer.init(this.room);
		// 对每个位置的人设置牌
		int randomPos = SSSRandomPos.randomSaizi(playerNum);
		for (int idx = 0; idx < playerMaxNum; idx++) {
			int i = (randomPos + idx) % playerMaxNum;
			SSSRoomPos<?> sssRoomPos= (SSSRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (sssRoomPos == null || sssRoomPos.pid == 0 || !sssRoomPos.isPlayTheGame())
				continue;
			SSSSetPos setPos = new SSSSetPos(i, sssRoomPos, this);
			posDict.put(i, setPos);
			// 如果是DEBUG模式发送神牌
			if (Config.DE_DEBUG()) {
				List<PockerCard> cards = this.dealer
						.dispatch(new PlayerData(this.room.getRoomID(), setPos.roomPos.pid, setPos.posID), playerNum);
				setPos.init(cards);
			} else {
				List<PockerCard> cards = this.dealer
						.dispatch(new PlayerData(this.room.getRoomID(), setPos.roomPos.pid, setPos.posID), playerNum);
				setPos.init(cards);
			}
		}
		this.state = SetState.Init;// 牌局状态
		// 开始发牌
		this.setStartTime = CommTime.nowMS();
		for (int i = 0; i < playerMaxNum; i++) {
			SSSRoomPos<?> sssRoomPos= (SSSRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (sssRoomPos == null || sssRoomPos.pid == 0 || !sssRoomPos.isPlayTheGame())
				continue;
			long pid = sssRoomPos.pid;
			this.room.notify2Pos(i, SSSS_SetStart.make(this.room.getRoomID(), this.getNotify_set(pid)));
		}
		
		room.getPosMgr().setAllLatelyOutCardTime();
		this.room.getTrusteeship().setTrusteeshipState(TrusteeshipState.Normal);
	}

	/**
	 * 庄家设置
	 */
	private void zjDeal() {
		// 0:房主坐庄 1:随机坐庄 2轮流坐庄 3赢分坐庄 4倍率抢庄
		switch (this.room.cfg.zhuangjiaguize) {
		case 0:
			this.room.setZJ(this.room.getControllerID());
			break;
		case 1:
			Random random = new Random();
			int ran = random.nextInt(playerNum);
			this.room.setZJ(getPid(ran));
			break;
		case 2:
			if (this.room.getZJ() == -1) {
				this.room.setZJ(this.room.getControllerID());
			} else {
				long zhuanjia = this.room.getZJ();
				int pos = this.room.getPosMgr().getPosByPid(zhuanjia).posID;
				pos++;
				if (pos >= playerNum) {
					pos = 0;
				}
				this.room.setZJ(this.room.getPosMgr().getPos(pos).pid);
			}
			break;
		case 3:
			if (this.room.getZJ() == -1) {
				this.room.setZJ(this.room.getControllerID());
			}
			// else {
			// long zjid = this.dealer.getWinMaxPid();
			// if(zjid !=-1)
			// {
			// this.room.setZJ(zjid);
			// }
			// }
			break;
		case 4:
			break;
		}
	}

	/**
	 * 每200ms更新1次 秒
	 * 
	 * @param sec
	 * @return T 是 F 否
	 */
	public boolean update(int sec) {
		boolean isClose = false;
		if (this.state == SetState.Init) {
			// if (CommTime.nowMS() > this.startMS + InitTime) {
			this.state = SetState.Playing;
			if (!this.startNewRound()) {
				this.endSet();
			}
			// }
		} else if (this.state == SetState.Playing) {
			boolean isStartNewRound = !this.startNewRound();
			if (isStartNewRound) {
				this.endSet();
			}
		} else if (this.state == SetState.End) {
			isClose = true;
		}
		return isClose;
	}

	/**
	 * 局结束
	 */
	public void endSet() {
		if (this.state == SetState.End)
			return;
		this.state = SetState.End;
		this.calcPoint();
		// 赢分最多做庄处理
		if (this.room.cfg.zhuangjiaguize == 3) {
			if (this.dealer.winMaxPid != -1) {
				this.room.setZJ(this.dealer.winMaxPid);
			}
		}
		this.room.notify2All(SSSS_Result.make(this.room.getRoomID(), this.getSRankingResult()));
		this.room.notify2All(SSSS_SetEnd.make(this.room.getRoomID(), this.state));
	}

	/**
	 * 设置玩家的牌序
	 */
	public boolean setRankeds(CSSS_Ranked cRanked, int posIndex, boolean isSpecial) {
		if (isSpecial) {
			return this.dealer.getPlayer(this.posDict.get(posIndex).roomPos.pid).getSpecial();
		} else {
			return this.dealer.setRanked(cRanked);

		}
	}

	public boolean checkRanked(long pid) {
		return this.dealer.getPlayer(pid).checkCards();
	}

	/**
	 * 获取所有人的牌序列表
	 */
	@SuppressWarnings("rawtypes")
	public List<CSSS_Ranked> getAllRankeds() {
		List<CSSS_Ranked> rankeds = new ArrayList<CSSS_Ranked>();
		Iterator iter = this.dealer.PlayerList.entrySet().iterator();
		while (iter.hasNext()) {
			Map.Entry entry = (Map.Entry) iter.next();
			rankeds.add(((PlayerData) entry.getValue()).getRanked());
		}
		return rankeds;
	}

	/**
	 * 牌准备的托管
	 */
	public void cardReadyTrusteeship11(int posID) {
		// 判断玩家是否处于配牌阶段
		if (this.state != SetState.Playing) {
			return;
		}
		for (int num = 0; num < playerMaxNum; num++) {
			SSSRoomPos<?> sssRoomPos= (SSSRoomPos<?>) this.room.getPosMgr().getPos(num);
			if (sssRoomPos == null || sssRoomPos.pid == 0)
				continue;
			if (!posDict.containsKey(sssRoomPos.posID))
				continue;
			SSSSetPos sssSetPos = posDict.get(sssRoomPos.posID);
			if (posID > -1) {
				if (sssSetPos.posID != posID)
					continue;
			} else if (!sssSetPos.roomPos.isRobot() && !sssSetPos.roomPos.isTrusteeship()) {
				continue;
			}

//			if (sssSetPos.isGameCard())
//				continue;

			List<PockerCard> shouCard = sssSetPos.privateCards;
			sortCards(shouCard);
			CSSS_PlayerRanked dunPos = new CSSS_PlayerRanked();

			first = new ArrayList<String>();
			second = new ArrayList<String>();
			seconds = new ArrayList<PockerCard>();
			third = new ArrayList<String>();
			thirds = new ArrayList<PockerCard>();

			List<Integer> containsCardId = new ArrayList<Integer>();
			for (int i = 0, size = shouCard.size(); i < size; i++) {
				if (!containsCardId.contains(shouCard.get(i).cardID) && containsCardId.size() < 3) {
					containsCardId.add(shouCard.get(i).cardID);
					first.add(shouCard.get(i).toString());
				} else if (seconds.size() < 5) {
					second.add(shouCard.get(i).toString());
					seconds.add(new PockerCard(shouCard.get(i).toString()));
				} else if (thirds.size() < 5) {
					third.add(shouCard.get(i).toString());
					thirds.add(new PockerCard(shouCard.get(i).toString()));
				}
			}

			// 判断中墩和后墩的大小是否倒水。
			PlayerDun seconddun = new PlayerDun();
			seconddun.addData(seconds);
			RankingFacade.getInstance().resolve(seconddun);

			PlayerDun thirddun = new PlayerDun();
			thirddun.addData(thirds);
			RankingFacade.getInstance().resolve(thirddun);

			if (seconddun.compareTo(thirddun) == -1) {
				dunPos.first = first;
				dunPos.second = third;
				dunPos.third = second;
			} else {
				dunPos.first = first;
				dunPos.second = second;
				dunPos.third = third;
			}

			CSSS_Ranked cRanked = new CSSS_Ranked(room.getRoomID(), sssSetPos.roomPos.pid, sssSetPos.roomPos.posID,
					dunPos);
			WebSocketRequestDelegate request = new WebSocketRequestDelegate();
			room.cardReady(request, true, sssSetPos.roomPos.pid, sssSetPos.roomPos.posID, cRanked, false);
		}
	}

	/**
	 * 手牌排序
	 */
	private void sortCards(List<PockerCard> shouCard) {
		Collections.sort(shouCard, new Comparator<PockerCard>() {
			@Override
			public int compare(PockerCard o1, PockerCard o2) {
				return o1.cardID - o2.cardID;
			}
		});
	}

	
	@SuppressWarnings("rawtypes")
	public long getPid (int idx) {
		List<Long> list = new ArrayList<Long>();
		List<SSSRoomPos> rPos= this.room.getAllSSSRoomPosList();
		for (SSSRoomPos sRoomPos: rPos) {
			list.add(sRoomPos.pid);
		}
		if (list.size() == idx || idx < 0)
			return list.get(0);
		return list.get(idx);
		
	}
	


	/**
	 * 结算积分
	 */
	public void calcPoint() {
		this.bo = new GameSetBO();
		bo.setRoomID(room.getRoomID());
		bo.setSetID(setID);
		fourbagger = this.getFourbagger();
		sRankingResult = this.getSRankingResult();
		List<PlayerResult> allPlayerResults = sRankingResult.playerResults;
		SSSRoomPosMgr<?> roomPos = (SSSRoomPosMgr<?>) this.room.getPosMgr();
		roomPos.clearCardReady();
		room.playerResult.add(allPlayerResults);
		for (PlayerResult pResult : allPlayerResults) {
			posDict.get(pResult.getPosIdx()).calcPosEnd();
		}

		// 总结每个人积分
		for (PlayerResult pResult : allPlayerResults) {
			setEnd.pResults.add(pResult);
			goldEnd(pResult.getPosIdx(), pResult.getShui());
		}
		room.getPosMgr().setAllLatelyOutCardTime();

		setEnd.endTime = CommTime.nowSecond();

		SSSSetEndResult setEndResult = new SSSSetEndResult(sRankingResult.rankeds, sRankingResult.playerResults,
				this.room.getZJ(), this.room.cfg.zhuangjiaguize == 4?this.room.getBS():0);
		String dataJsonRes = new Gson().toJson(setEndResult);
		bo.setDataJsonRes(dataJsonRes);
		bo.setEndTime(setEnd.endTime);
		if (PrizeType.Gold.equals(room.getPrizeType()))
			return;
		bo.insert_sync();
	}

	/**
	 * 练习场结算
	 */
	private void goldEnd(int posID, int shui) {
		if (room.getPrizeType() == PrizeType.Gold) {
			SSSRoomPos<?> pos = (SSSRoomPos<?>) room.getPosMgr().getPos(posID);
			if (!RobotMgr.getInstance().isRobot((int) pos.pid)) {
				Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
				player.getFeature(PlayerCurrency.class).goldRoomEnd(shui, room.getBaseMark(), ItemFlow.CreateRoom_SSS,
						GameType.SSS.value());
			} else {
				RobotMgr.getInstance().freeRobot((int) pos.pid);
			}

		}
	}

	/**
	 * 开启新的回合
	 */
	public boolean startNewRound() {
		SSSRoomPosMgr<?> roomPosMgr = (SSSRoomPosMgr<?>) this.room.getPosMgr();
		if (roomPosMgr.isAllCardReady()) {
			// if(this.dealer.checkPlayerList())
			// {
			// this.room.curSet.dealer.Compare(this.room.getZJ());
			// return false;
			// }
			if (this.dealer.checkAllPlayerCard()) {
				this.dealer.Compare(this.room.getZJ());
			} else {
				CommLog.error("checkAllPlayerCard not false");
				return true;
			}
			return false;
		}
		return true;
	}

	/**
	 * 获取通知设置
	 * 
	 * @param pid
	 *            用户ID
	 * @return
	 */
	@SuppressWarnings("unused")
	public SSSRoom_Set getNotify_set(long pid) {
		SSSRoom_Set ret = new SSSRoom_Set();
		ret.setID = this.setID;
		ret.setStartTime = this.setStartTime;

		if (this.room.isZJModel()) {
			RoomPosDelegateAbstract<?> roomPosDelegateAbstract = this.room.getPosMgr().getPosByPid(this.room.getZJ());
			if (roomPosDelegateAbstract != null) {
				ret.backerPos = roomPosDelegateAbstract.posID;
			}
		} else {
			ret.backerPos = -1;
		}

		ret.setCurrentTime = CommTime.nowMS();
		// 每个玩家的牌面
//		ret.posInfo = new ArrayList<>();
		List<SSSRoomSet_Pos> posInfo = new ArrayList<SSSRoomSet_Pos>();
		for (int i = 0; i < playerMaxNum; i++) {
			SSSRoomPos<?> sssRoomPos= (SSSRoomPos<?>) this.room.getPosMgr().getPos(i);
			if (sssRoomPos == null || sssRoomPos.pid == 0)
				continue;
			if (pid == sssRoomPos.pid) {
				PlayerData player = this.dealer.getPlayer(sssRoomPos.pid);
				if (player == null)
					continue;
				ret.isXiPai = player.isXiPai();
				ret.setPosList.add(player.getSetPosInfo());
				ret.isPlaying = sssRoomPos.isPlayTheGame();
			}
			posInfo.add(new SSSRoomSet_Pos(sssRoomPos.posID, sssRoomPos.pid,sssRoomPos.isPlayTheGame()));
		}
		ret.posInfo = posInfo;
		ret.state = this.state == SetState.Waiting ? SetState.Init:this.state;// 牌局状态
//		ret.state = this.state; // 当前局状态 Init；End； Playing不需要信息
		// 如果是等待状态： waiting；
		if (this.state == SetState.Playing) {
			int pos = this.room.getPosMgr().getPosByPid(pid).posID;

		}
		return ret;
	}
	
	public void setXiPai(long pid) {
		if (this.dealer.PlayerList.containsKey(pid)) {
			this.dealer.getPlayer(pid).setXiPai(true);
		}
	}
	

	/**
	 * 获取通知设置结束
	 * 
	 * @return
	 */
	public SSSRoomSet_End getNotify_setEnd() {
		return setEnd;
	}

	@Override
	public void run() {
		beishuD();
		startGame();
	}

	// =================================================================
	// 对比最终结果
	private PlayerResult getFourbagger() {
		return room.curSet.dealer.getFourbagger();
	}

	// 对比所有结果
	private SSSS_RankingResult getSRankingResult() {
		SSSS_RankingResult ret = room.curSet.dealer.getSRankingResult();
		return ret;
	}
}
