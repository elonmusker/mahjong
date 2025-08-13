package com.ddm.server.business.player.feature;

import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.CEnum.RechargeType;
import com.ddm.common.cenum.ConstEnum.ResOpType;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.LuckDrawEnum.LuckDrawState;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.LuckDraw;
import com.ddm.common.proto.c2s.iclass.SPlayer_LuckDraw;
import com.ddm.common.proto.c2s.iclass.SPlayer_LuckDrawReceive;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.TypeUtils;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.common.server.websocket.handler.requset.WebSocketRequest;
import com.ddm.server.business.global.mjbase.ChanceSelect;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefSignIn;
import com.ddm.server.core.database.zle.bo.LuckDrawBO;
import com.ddm.server.core.database.zle.bo.LuckDrawRecordBO;

import java.text.ParseException;
import java.util.*;

public class PlayerLuckDraw extends Feature {
	private static final int LoginIn = 2000;
//	private final static int LuckDrawCard = 2;
	// private final static int Selected = 1;
	private List<Long> recordIdList = new ArrayList<Long>();
	private CountReward countReward = null;
	private final BaseMutexObject _lock = new BaseMutexObject();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public PlayerLuckDraw(Player player) {
		super(player);
	}

	@Override
	public void loadDB() {

	}

	/**
	 * 免费抽奖
	 * 
	 * @param request
	 * @throws ParseException 
	 */
	public void freeLuckDraw(WebSocketRequest request){
		int missDays = CommTime.daysBetween(this.player.getPlayerBO()
				.getCheatTimes(),CommTime.nowSecond());
		if (0 == missDays) {
			request.error(ErrorCode.NotAllow, "freeLuckDraw");
		} else {
			request.response(true);
		}
	}

	// 奖品列表接口 /连续登录天数接口
	// 抽奖接口
	public void loginIn() {
		int missDays = 0;
		missDays = CommTime.daysBetween(this.player.getPlayerBO().getBannedTimes(),CommTime.nowSecond());
		
		if (missDays == 0)
			return;
		RefSignIn signIn = RefDataMgr.get(RefSignIn.class, LoginIn
				+ this.player.getLv());
		if (null == signIn) {
			return;
		}
		int signIdSize = signIn.UniformitemId.size();
		int countSize = signIn.Count.size();
		if (signIdSize != countSize) {
			return;
		}
		for (int signId = 0; signId < signIdSize; signId++) {
			if (PrizeType.Gold.value() == signIn.UniformitemId.get(signId)) {
				this.player.getFeature(PlayerCurrency.class).signReward(
						PrizeType.Gold, RechargeType.Login_In,
						signIn.Count.get(signId));
			} else if (PrizeType.RoomCard.value() == signIn.UniformitemId
					.get(signId)) {
				this.player.getFeature(PlayerCurrency.class).signReward(
						PrizeType.RoomCard, RechargeType.Login_In,
						signIn.Count.get(signId));
			}
		}
		this.player.getPlayerBO().saveBannedTimes(CommTime.nowSecond());
	}

	/**
	 * 查询所有的抽奖记录
	 * 4条
	 * @param request
	 */
	public void queryAllLuckDrawRecord(WebSocketRequest request) {
		List<LuckDrawRecordBO> luckDrawRecordBOs = ZleBM.getBM(
				LuckDrawRecordBO.class).findAllBySort("prizeType","prizeTime", false, 4);
		if (null == luckDrawRecordBOs) {
			request.error(ErrorCode.NotAllow,
					"queryAllLuckDrawRecord luckDrawRecordBOs not null");
			return;
		}
		List<LuckDraw> luckDraws = new ArrayList<LuckDraw>();
		LuckDraw luckDraw = null;
		for (LuckDrawRecordBO lDrawRecordBO : luckDrawRecordBOs) {
			if (null == lDrawRecordBO)
				continue;

			luckDraw = new LuckDraw();
			luckDraw.setpName(lDrawRecordBO.getpName());
			luckDraw.setPrizeName(lDrawRecordBO.getPrizeName());
			luckDraw.setLuckDrawTime(lDrawRecordBO.getPrizeTime());
			luckDraw.setPrizeType(lDrawRecordBO.getPrizeType());
			luckDraw.setRewardNum(lDrawRecordBO.getRewardNum());
			luckDraws.add(luckDraw);
		}
		request.response(SPlayer_LuckDraw.make(luckDraws));
	}

	/**
	 * 查询玩家奖品
	 * 
	 * @param request
	 */
	public void queryLuckDrawRecord(WebSocketRequest request) {
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("pid", this.player.getPid());
		List<LuckDrawRecordBO> luckDrawRecordBOs = ZleBM.getBM(
				LuckDrawRecordBO.class).findAllBySort(conditions, "prizeTime",
				false, 10);
		if (null == luckDrawRecordBOs) {
			request.error(ErrorCode.NotAllow,
					"queryLuckDrawRecord luckDrawRecordBOs not null");
			return;
		}
		List<LuckDraw> luckDraws = new ArrayList<LuckDraw>();
		LuckDraw luckDraw = null;
		for (LuckDrawRecordBO lDrawRecordBO : luckDrawRecordBOs) {
			if (null == lDrawRecordBO)
				continue;
			luckDraw = new LuckDraw();
			luckDraw.setId(lDrawRecordBO.getId());
			luckDraw.setPrizeName(lDrawRecordBO.getPrizeName());
			luckDraw.setLuckDrawTime(lDrawRecordBO.getPrizeTime());
			luckDraw.setPrizeType(lDrawRecordBO.getPrizeType());
			luckDraw.setRewardNum(lDrawRecordBO.getRewardNum());
			luckDraw.setState(lDrawRecordBO.getState());
			luckDraws.add(luckDraw);
		}

		request.response(SPlayer_LuckDraw.make(luckDraws));
	}

	/**
	 * 查询抽奖奖励
	 * 
	 * @param request
	 */
	public void queryLuckDraw(WebSocketRequest request) {
		// 查询数据库中所有奖品数据
		List<LuckDrawBO> luckDrawBOs = ZleBM.getBM(LuckDrawBO.class).findAll();
		// 验证数据是否存在
		if (null == luckDrawBOs) {
			request.error(ErrorCode.NotAllow,
					"exeLuckDraw luckDrawBOs not null");
			return;
		}
		// 遍历出所有奖品，概率除外
		List<LuckDraw> luckDraws = new ArrayList<LuckDraw>();
		for (LuckDrawBO lDrawBO : luckDrawBOs) {
			if (null == lDrawBO)
				continue;
			luckDraws.add(new LuckDraw(lDrawBO.getId(), lDrawBO.getPrizeName(),
					lDrawBO.getPrizeType(), lDrawBO.getRewardNum()));
		}
		loginIn();
		request.response(SPlayer_LuckDraw.make(luckDraws, this.player.getLv()));
	}

	/**
	 * 执行抽奖
	 * 
	 * @param request
	 * @throws ParseException 
	 */
	public void exeLuckDraw(WebSocketRequest request, int luckDrawNum) {
		// 如果抽奖次数 <= 0 次，无法抽奖
		if (luckDrawNum <= 0) {
			request.error(ErrorCode.NotAllow, "exeLuckDraw luckDrawNum <= 0");
			return;
		}
		// 查询数据库中所有奖品数据
		List<LuckDrawBO> luckDrawBOs = ZleBM.getBM(LuckDrawBO.class).findAll();
		// 验证数据是否存在
		if (null == luckDrawBOs) {
			request.error(ErrorCode.NotAllow,
					"exeLuckDraw luckDrawBOs not null");
			return;
		}
		// 数据按照概率从小到大排序
		sortLuckDraw(luckDrawBOs);
		HashMap<Long, Integer> chanceMap = new HashMap<Long, Integer>();
		HashMap<Long, LuckDraw> luckDrawMap = new HashMap<Long, LuckDraw>();

		// 遍历出所有数据获取 奖品的id 和 奖品的概率
		for (LuckDrawBO luckDraw : luckDrawBOs) {
			if (null == luckDraw)
				continue;
			chanceMap.put(luckDraw.getId(), luckDraw.getChance());
			luckDrawMap.put(luckDraw.getId(),
					new LuckDraw(luckDraw.getId(), luckDraw.getPrizeName(),
							luckDraw.getPrizeType(), luckDraw.getRewardNum()));
		}

		List<LuckDraw> luckDraws = new ArrayList<LuckDraw>();
		Object chanceName = null;
		// 抽奖次数
		for (int i = 0; i < luckDrawNum; i++) {
			// 进行概率抽奖
			chanceName = ChanceSelect.chanceSelect(chanceMap);
			if (null == chanceName)
				continue;
			long prizeId = TypeUtils.StringTypeLong(chanceName.toString());
			if (luckDrawMap.containsKey(prizeId)) {
				luckDraws.add(luckDrawMap.get(prizeId));
			}
		}
		// 已抽奖的次数和需要抽奖的次数是否符合。
		if (luckDraws.size() != luckDrawNum) {
			request.error(ErrorCode.NotAllow,
					"exeLuckDraw luckDraws.size() != luckDrawNum");
			return;
		}
		int missDays = CommTime.daysBetween(this.player.getPlayerBO()
				.getCheatTimes(),CommTime.nowSecond());
		if (0 == missDays || luckDrawNum > 1) {
			// 统计消耗房卡
			int roomCard = Config.luckDrawCard() * luckDrawNum;
			if (!player.getFeature(PlayerCurrency.class).checkConsumeConsume(
					roomCard, ItemFlow.RefererReward, -1, ResOpType.LuckDraw)) {
				request.error(ErrorCode.NotEnough_RoomCard,
						"exeLuckDraw need auto roomCard:" + roomCard);
				return;
			}
		} else {
			this.player.getPlayerBO().saveCheatTimes(CommTime.nowSecond());
		}

		LuckDrawRecordBO lDrawRecordBO = null;

		for (LuckDraw lDraw : luckDraws) {
			lDrawRecordBO = new LuckDrawRecordBO();
			lDrawRecordBO.setPid(this.player.getPid());
			lDrawRecordBO.setpName(this.player.getName());
			lDrawRecordBO.setPrizeName(lDraw.getPrizeName());
			lDrawRecordBO.setPrizeTime(CommTime.nowSecond());
			lDrawRecordBO.setPrizeType(lDraw.getPrizeType());
			lDrawRecordBO.setRewardNum(lDraw.getRewardNum());
			if (lDraw.getPrizeType() == 0) {
				lDrawRecordBO.setState(2);
			}
			lDrawRecordBO.insertZle();
		}
		request.response(SPlayer_LuckDraw.make(luckDraws));
	}

	/**
	 * 手牌牌序
	 */
	public void sortLuckDraw(List<LuckDrawBO> luckDrawBOs) {
		Collections.sort(luckDrawBOs, new Comparator<LuckDrawBO>() {
			@Override
			public int compare(LuckDrawBO o1, LuckDrawBO o2) {
				// 从小到大
				return o1.getChance() - o2.getChance();
			}
		});
	}
	
	private void countReward(LuckDrawRecordBO lRecordBO) {
		if (PrizeType.Gold.value() == lRecordBO.getPrizeType()) {
			this.countReward.addGoldCount(lRecordBO.getRewardNum());
			lRecordBO.setState(2);
			lRecordBO.setReceiveTime(CommTime.nowSecond());
			lRecordBO.saveAll();
		} else if (PrizeType.RoomCard.value() == lRecordBO.getPrizeType()) {
			this.countReward.addCardCount(lRecordBO.getRewardNum());
			lRecordBO.setState(2);
			lRecordBO.setReceiveTime(CommTime.nowSecond());
			lRecordBO.saveAll();
		}
	}

	/**
	 * 房卡奖励
	 * @param request
	 */
	public void reward(WebSocketRequest request) {
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("pid", this.player.getPid());
		conditions.put("state", 1);
		List<LuckDrawRecordBO> luckDrawRecordBOs = ZleBM.getBM(
				LuckDrawRecordBO.class).findAll(conditions);
		if (luckDrawRecordBOs == null) {
			request.error(ErrorCode.NotAllow," reward luckDrawRecordBOs == null");
			return;
		}
		this.countReward = new CountReward();
		for (LuckDrawRecordBO lRecordBO : luckDrawRecordBOs) {
			countReward(lRecordBO);
		}
		luckDrawReward();
		request.response();
	}

	/**
	 * 单奖励领取
	 * @param request
	 * @param recordId
	 */
	public void singleReward (WebSocketRequest request,int recordId) {
		HashMap<String, Object> conditions = new HashMap<String, Object>();
		conditions.put("pid", this.player.getPid());
		conditions.put("id", recordId);
		conditions.put("state", LuckDrawState.Unreceived.value());
		LuckDrawRecordBO luckDrawRecordBO = ZleBM.getBM(LuckDrawRecordBO.class).findOne(conditions);
		if (null == luckDrawRecordBO) {
			request.error(ErrorCode.NotAllow," singleReward luckDrawRecordBO == null");
			return;
		}
		this.recordIdList = new ArrayList<Long>();
		this.countReward = new CountReward();
		this.countReward(luckDrawRecordBO);
		this.luckDrawReward();
		this.player.pushProto(SPlayer_LuckDrawReceive.make(this.recordIdList,this.player.getLv()));
		request.response();
		
	}
	
	/**
	 * 抽奖领取
	 */
	private void luckDrawReward() {
		if (this.countReward.getGoldCount() > 0) {
			this.player.getFeature(PlayerCurrency.class).signReward(
					PrizeType.Gold, RechargeType.LuckDraw,
					this.countReward.getGoldCount());
		}
		if (this.countReward.getCardCount() > 0) {
			this.player.getFeature(PlayerCurrency.class).signReward(
					PrizeType.RoomCard, RechargeType.LuckDraw,
					this.countReward.getCardCount());
		}
		
		if (this.countReward.getCrystalCount() > 0) {
			this.player.getFeature(PlayerCurrency.class).signReward(
					PrizeType.Crystal, RechargeType.LuckDraw,
					this.countReward.getCrystalCount());
		}
		// 分享累计次数
		if (this.addLoginNum()) {
			loginIn();
		}

	}

	/**
	 * 分享累计次数
	 */
	public boolean addLoginNum (){
		int missDays = 0;
		missDays = CommTime.daysBetween(this.player.getPlayerBO().getBannedTimes(), CommTime.nowSecond());
		if (missDays <= 0) {
			return false;
		}
		int loginIn = this.player.getPlayerBO().getLv() + 1;
		if (loginIn > RefSignIn.LoginInMaxDay) {
			this.player.getPlayerBO().saveLv(1);
		} else {
			this.player.getPlayerBO().saveLv(loginIn);
		}
		this.player.getPlayerBO().saveBannedTimes(CommTime.nowSecond());
		
		return true;
	}
	
	
	public static void main(String args[]) {
		HashMap<Long, Integer> chanceMap = new HashMap<Long, Integer>();
		chanceMap.put(1L, 3200);
		chanceMap.put(2L, 6);
		chanceMap.put(3L, 2);
		chanceMap.put(4L, 200);
		chanceMap.put(5L, 1);
		chanceMap.put(6L, 50);
		chanceMap.put(7L, 5);
		

		
		
		
		
		
//		1	房卡1张	6	1	1000	0
//		2	1元红包	2	1	4	0
//		3	5元红包	3	5	2	0
//		4	房卡5张	6	5	50	0
//		5	10元红包	4	10	1	0
//		6	房卡10张	6	10	10	0
//		7	房卡20张	6	20	1	0
//		8	房卡88张	6	88	0	0
//		9	ipad pro	7	0	0
//		10	小米电视	8	1	0	0
//		11	Iphone8	9	1	0	0
//		12	IphoneX	10	1	0	0
		
		for (int j = 0;j<100;j++) {
			
		
		
			HashMap<Long, Integer> cccMap = new HashMap<>();
			for (int i = 0;i<50000;i++) {
				Object chanceName = ChanceSelect.chanceSelect(chanceMap);
				if (null == chanceName)
					continue;
				long chanceL = Long.parseLong(chanceName.toString());
				if (cccMap.containsKey(chanceL)) {
					cccMap.put(chanceL, cccMap.get(chanceL)+1);
				} else {
					cccMap.put(chanceL,1);
				}
			}
		}
	}

	
	
	
	
	class CountReward {
		private int goldCount = 0;
		private int cardCount = 0;
		private int crystalCount = 0;
		public int getGoldCount() {
			return goldCount;
		}

		public void addGoldCount(int goldCount) {
			this.goldCount += goldCount;
		}

		public int getCardCount() {
			return cardCount;
		}

		public void addCardCount(int cardCount) {
			this.cardCount += cardCount;
		}

		public int getCrystalCount() {
			return crystalCount;
		}

		public void addCrystalCount(int crystalCount) {
			this.crystalCount += crystalCount;
		}
		
		
		
	}

	
}
