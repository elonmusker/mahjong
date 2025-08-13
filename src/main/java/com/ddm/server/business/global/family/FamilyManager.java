package com.ddm.server.business.global.family;

import BaseCommon.CommLog;
import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.RankType;
import com.ddm.common.proto.c2s.cclass.RankPlayerInfo;
import com.ddm.common.proto.c2s.iclass.S2117_InitFamily;
import com.ddm.common.proto.c2s.iclass.S2227_InitRankInfo;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.common.utils.Maps;
import com.ddm.common.server.common.utils.Random;
import com.ddm.server.business.global.world.WorldInfoManager;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.feature.PlayerFamily;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefPlayerName;
import com.ddm.server.core.database.game.bo.FamilyBO;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.database.game.bo.PlayerFamilyBO;
import com.ddm.server.core.database.game.bo.WorldBO;
import com.ddm.server.core.network.http.proto.WebJava_Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FamilyManager {

	// 所有工会<familyID,family>
	public final Map<Long, Family> allFamilyMap = Maps.newConcurrentMap();
	// 所有工会名对应工会ID<name, familyID>
	public final Map<String, Long> allNameFamilyIDMap = Maps.newConcurrentMap();
	// 工会玩家ID列表字典
	public Map<Long, List<Long>> allFamilyPidListMap = Maps.newConcurrentMap();

	// 最大下发排行榜数据
	public int RandCount = 100;
//	private int MaxPoint = 0;

	// 锁标志
	private final BaseMutexObject _lock = new BaseMutexObject();

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	private static FamilyManager instance = new FamilyManager();

	public static FamilyManager getInstance() {
		return instance;
	}

	private FamilyManager() {
		_lock.reduceMutexLevel(1);
	}

	// 开服初始化
	public void init() {
		CommLogD.info("[FamilyManager.init] load family begin...]");

		List<FamilyBO> allFamilys = BM.getBM(FamilyBO.class).findAll();

		for (FamilyBO bo : allFamilys) {
			regFamily(new Family(bo));
		}

		WorldBO worldBO = WorldInfoManager.getInstance().getWorldBO();
		long defaultFamilyID = worldBO.getDefaultFamilyID();

		List<Long> robotFamilyIDList = new ArrayList<>();
		robotFamilyIDList.add(defaultFamilyID);

		for (long familyID : robotFamilyIDList) {
			if (!haveFamily(familyID)) {
				createFamily(familyID, "", 0);
			}
		}

		this.allFamilyPidListMap.clear();

		// 遍历所有的工会
		for (long familyID : this.allFamilyMap.keySet()) {

			// 获取工会的所有玩家工会数据
			List<PlayerFamilyBO> allPlayerFamilys = BM.getBM(PlayerFamilyBO.class).findAll("familyID", familyID);

			List<Long> pidList = new ArrayList<>();
			// 追加玩家工会ID到列表
			for (PlayerFamilyBO bo : allPlayerFamilys) {
				pidList.add(bo.getPid());
			}

			this.allFamilyPidListMap.put(familyID, pidList);
		}
	}

	/**
	 * 创建玩家对象
	 * 
	 * @param newBO
	 * @return
	 */
	public Family createFamily(FamilyBO newBO) {
		Family ret = null;
		lock();
		do {
			try {
				boolean suc = newBO.insert_sync();
				if (suc) {
					ret = new Family(newBO);
					regFamily(ret);
				}
			} catch (Exception e) {
				CommLogD.error("数据库中已经存在({},{})的工会", newBO.getFamilyID(), newBO.getName());
			}
		} while (false);
		unlock();

		return ret;
	}

	/**
	 * 随机玩家名字
	 * 
	 * @return
	 */
	public String getRandomName() {
		List<RefPlayerName> rolenameList = new ArrayList<>(RefDataMgr.getAll(RefPlayerName.class).values());
		int canSeek = 10000;
		do {
			int preIdx = Random.nextInt(rolenameList.size());
			int midIdx = Random.nextInt(rolenameList.size());
			int suffIdx = Random.nextInt(rolenameList.size());
			String str = rolenameList.get(preIdx).PrefixName + rolenameList.get(midIdx).MidName
					+ rolenameList.get(suffIdx).SuffixName;
			if (!this.allNameFamilyIDMap.containsKey(str)) {
				return str;
			}
			if (canSeek-- <= 0) {
				return str;
			}
		} while (true);
	}

	/**
	 * 创建机器人Player
	 * 
	 * @param init
	 * @return
	 */
	public Family createFamily(long familyID, String familyName, int proxyID) {
		this.lock();

		// 如果没有传名字,随机一个名字
		if (familyName.length() == 0) {
			familyName = "工会_" + familyID;
		}

		Family family = null;
		try {

			FamilyBO bo = new FamilyBO();
			bo.setName(familyName);
			bo.setFamilyID(familyID);
			bo.setProxyID(proxyID);
			bo.setSid(Config.ServerID());
			bo.setCreateTime(CommTime.nowMS());
			family = this.createFamily(bo);
			return family;
		} catch (Exception e) {
			CommLogD.error("创建工会失败出现异常", e);
			return family;
		} finally {
			this.unlock();
		}
	}

	// 创建多个工会
	public boolean createFamilyByList(List<Long> familyIDList, int proxyID) {

		int count = familyIDList.size();

		for (int index = 0; index < count; index++) {
			long familyID = familyIDList.get(index);
			if (this.haveFamily(familyID)) {
				CommLogD.error("createFamilyByList have find:{}", familyID);
				continue;
			}
			String familyName = "工会_" + familyID;
			this.createFamily(familyID, familyName, proxyID);
		}

		return true;
	}

	
	
	public boolean checkAddFamily(long familyID) {
		if (this.haveFamily(familyID)) {
			CommLog.error("checkAddFamily have find:{}", familyID);
			return false;
		}
		FamilyBO FamilyBOs = BM.getBM(FamilyBO.class).findOne("familyID", familyID);
		if (null == FamilyBOs) {
			CommLog.error("checkAddFamily not have find:{}", familyID);
			return false;
		}
		Family family = new Family(FamilyBOs);
		this.allFamilyMap.put(familyID, family);
		return true;	
	}
	
	
	// 新增工会对象
	private void regFamily(Family family) {

		FamilyBO familyBo = family.getFamilyBO();

		long familyID = familyBo.getFamilyID();
		String familyName = familyBo.getName();

		if (allFamilyMap.get(familyID) != null) {
			CommLogD.error("regFamily({}) allFamilyMap have find", familyID);
		}
		allFamilyMap.put(familyID, family);

		if (allNameFamilyIDMap.containsKey(familyName)) {
			CommLogD.error("regFamily({},{}) allNameFamilyIDMap have find ({})", familyName, familyID,
					allNameFamilyIDMap.get(familyName));
		}
		allNameFamilyIDMap.put(familyName, familyID);
	}

	/**
	 * 是否存在指定工会
	 * 
	 * @param pid
	 * @return
	 */
	public boolean haveFamily(long familyID) {
		Family family = allFamilyMap.get(familyID);
		if (family == null) {
			return false;
		}
		return true;
	}

	/**
	 * 获取工会信息
	 * 
	 * @param pid
	 * @return
	 */
	public Family getFamily(long familyID) {
		Family family = allFamilyMap.get(familyID);
		if (family == null) {
			CommLogD.warn("getFamily({}) not find family", familyID);
		}
		return family;
	}

	public Family getFamilyDB(long familyID) {
		FamilyBO familyBO = BM.getBM(FamilyBO.class).findOne("familyID", familyID);
		if (familyBO != null) {
			return new Family(familyBO);
		}
		return null;
	}

	/**
	 * 通过名字来检索
	 * 
	 * @param familyName
	 * @return
	 */
	public boolean haveFamily(String familyName) {
		return allNameFamilyIDMap.containsKey(familyName);
	}

	public Family getFamily(String familyName) {
		if (!allNameFamilyIDMap.containsKey(familyName)) {
			CommLogD.error("getFamily({}) not find", familyName);
			return null;
		}
		long familyID = allNameFamilyIDMap.get(familyName);
		Family family = allFamilyMap.get(familyID);
		if (family == null) {
			CommLogD.warn("getFamily({},{}) not find family", familyName, familyID);
		}
		return family;

	}

	/**
	 * 所有以存储工会
	 *
	 * @return
	 */
	public List<Family> getAllFamilys() {
		return Lists.newArrayList(allFamilyMap.values());
	}

	/**
	 * 所有以存储工会ID列表
	 *
	 * @return
	 */
	public List<Long> getAllFamilyIDList() {
		return Lists.newArrayList(allFamilyMap.keySet());
	}

//	// 天变化刷新
//	public void onDayRefresh() {
//
//		CommLogD.info("onDayRefresh");
//
//		PlayerMgr playerMgr = PlayerMgr.getInstance();
//
//		for (long familyID : this.allFamilyMap.keySet()) {
//
//			Family family = this.allFamilyMap.get(familyID);
//
//			boolean isRefresh = family.onYesterdayRefresh();
//
//			if (isRefresh) {
//				// //变化工会最佳数据,则广播给工会所有玩家
//
//				SFamily_Yesterday sYesterday = family.getYesterdayData();
//
//				// S2120_FamilyNewBest clientPack = family.getFamilyNewBest();
//				List<Long> pidList = this.getFamilyPidList(familyID);
//				int pidCount = pidList.size();
//				for (int index = 0; index < pidCount; index++) {
//					long pid = pidList.get(index);
//					Player player = playerMgr.getOnlinePlayerByPid(pid);
//					if (player != null) {
//						player.pushProto("SFamily_Yesterday", sYesterday);
//					}
//				}
//			}
//		}
//
//	}


	// 删除工会成员
	public void delFamilyPid(long familyID, long playerID) {
		List<Long> familyPidList = allFamilyPidListMap.getOrDefault(familyID, new ArrayList<>());
		if (!familyPidList.contains(playerID)) {
			CommLogD.error("familyID({}) delFamilyPid not find:{}", familyID, playerID);
			return;
		}
		familyPidList.remove(playerID);
	}

	// 增加工会成员
	public void addFamilyPid(long familyID, long playerID) {
		List<Long> familyPidList = allFamilyPidListMap.getOrDefault(familyID, new ArrayList<>());

		if (familyPidList.contains(playerID)) {
			CommLogD.error("familyID({}) addFamilyPid have find:{}", familyID, playerID);
			return;
		}
		familyPidList.add(playerID);
	}

	// 获取工会玩家列表ID
	public List<Long> getFamilyPidList(long familyID) {

		if (allFamilyPidListMap.containsKey(familyID)) {
			return allFamilyPidListMap.get(familyID);
		} else {
			return new ArrayList<>();
		}
	}

	// 获取所有工会玩家ID列表Map
	public Map<Long, List<Long>> GetAllFamilyPidListMap() {
		return this.allFamilyPidListMap;
	}

	// --------------操作方法------------------------
	// 修改工会名称
	public String changeFamilyName(long familyID, String name) {
		int code = 4;
		String msg = "";

		Family family = this.getFamily(familyID);
		if (family == null) {
			msg = "工会:" + familyID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		if (this.allNameFamilyIDMap.containsKey(name)) {
			msg = "名字已经存在";
			return WebJava_Result.make(code, msg);
		}

		String oldFamilyName = family.getFamilyBO().getName();
		// 更新名字字典
		this.allNameFamilyIDMap.remove(oldFamilyName);
		this.allNameFamilyIDMap.put(name, familyID);

		family.onChangeName(name);

		// TODO:广播工会名称

		return WebJava_Result.make(0, "设置工会名成功");
	}

	// 设置工会会长ID
	public String setOwnerPid(long familyID, long newOwnerID) {

		int code = 4;
		String msg = "";

		PlayerMgr playerMgr = PlayerMgr.getInstance();

		if (!playerMgr.havePlayer(newOwnerID)) {
			msg = "玩家pid:" + newOwnerID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		Family family = this.getFamily(familyID);
		if (family == null) {
			msg = "工会:" + familyID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		Player player = playerMgr.getPlayer(newOwnerID);
		PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);

		long oldFamilyID = playerFamily.getBo().getFamilyID();
		// 如果玩家之前有工会了
		if (oldFamilyID > 0 && oldFamilyID != familyID) {
			msg = "玩家:" + newOwnerID + "工会不在当前工会";
			return WebJava_Result.make(code, msg);
		}

		family.onChangeOwnerPid(newOwnerID);

		// 有可能玩家之前没有工会,需要添加玩家的工会ID
		if (oldFamilyID == 0) {
			playerFamily.onChangePlayerFamily(familyID);
			// 增加工会玩家ID
			this.addFamilyPid(familyID, newOwnerID);
		}

		// TODO:刷新通知工会所有成员会长更新?
		return WebJava_Result.make(0, "设置工会会长成功");
	}

	// 增加工会副会长
	public String addVicePid(long familyID, long newViceID) {
		int code = 4;
		String msg = "";

		PlayerMgr playerMgr = PlayerMgr.getInstance();

		if (!playerMgr.havePlayer(newViceID)) {
			msg = "玩家pid:" + newViceID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		Family family = this.getFamily(familyID);
		if (family == null) {
			msg = "工会:" + familyID + "不存在";
			return WebJava_Result.make(code, msg);
		}
		Player player = playerMgr.getPlayer(newViceID);
		PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);
		long oldFamilyID = playerFamily.getBo().getFamilyID();

		// 如果玩家之前有工会了
		if (oldFamilyID != familyID) {
			msg = "玩家:" + newViceID + "工会不是当前工会";
			return WebJava_Result.make(code, msg);
		}

		boolean isAdd = family.onAddVicePid(newViceID);

		if (isAdd) {
			// 如果玩家没有工会,则加入工会
			if (oldFamilyID == 0) {
				playerFamily.onChangePlayerFamily(familyID);
				this.addFamilyPid(familyID, newViceID);
			}

			// TODO:通知所有成员工会副会长增加?

			return WebJava_Result.make(0, "设置副会长成功");
		} else {
			return WebJava_Result.make(code, "副会长最多设置10个人");
		}

	}

	// 删除工会副会长
	public String delVicePid(long familyID, long newViceID) {
		int code = 4;
		String msg = "";

		PlayerMgr playerMgr = PlayerMgr.getInstance();

		if (!playerMgr.havePlayer(newViceID)) {
			msg = "玩家pid:" + newViceID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		Player player = playerMgr.getPlayer(newViceID);

		PlayerFamilyBO playerFamilyBO = player.getFeature(PlayerFamily.class).getBo();
		long playerFamilyID = playerFamilyBO.getFamilyID();

		// 如果玩家工会！=设置的工会
		if (playerFamilyID != familyID) {
			msg = "玩家:" + newViceID + "没有加入工会:" + familyID;
			return WebJava_Result.make(code, msg);
		}

		Family family = this.getFamily(familyID);
		if (family == null) {
			msg = "工会:" + familyID + "不存在";
			return WebJava_Result.make(code, msg);
		}

		boolean isDel = family.onDelVicePid(newViceID);

		// 不会副会长
		if (isDel) {

			// TODO:通知所有成员工会副会长删除?
			return WebJava_Result.make(0, "删除副会长成功");
		} else {
			msg = "玩家:" + newViceID + "不是副会长";
			return WebJava_Result.make(code, msg);
		}
	}

	// 玩家离开工会
	public boolean leaveFamily(long playerID) {

		Player player = PlayerMgr.getInstance().getPlayer(playerID);
		if (player == null) {
			CommLogD.error("leaveFamily({}) not find player", playerID);
			return false;
		}

		PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);
		long familyID = playerFamily.getBo().getFamilyID();
		if (familyID == 0) {
			CommLogD.error("leaveFamily({},{}) player not in family", playerID, familyID);
			return false;
		}

		Family family = this.getFamily(familyID);
		if (family == null) {
			CommLogD.error("leaveFamily({},{}) not find family", playerID, familyID);
			return false;
		}
		FamilyBO familyBO = family.getFamilyBO();

		long ownerPid = familyBO.getOwnerPid();
		List<Long> vicePidList = familyBO.getVicePidListAll();
		int index = vicePidList.indexOf(playerID);

		// 如果是会长
		if (ownerPid == playerID) {
			family.onChangeOwnerPid(0);
			// TODO:刷新通知工会所有成员会长更新?
		}
		// 如果是副会长
		if (index > -1) {
			family.onDelVicePid(playerID);
			// TODO:通知所有成员工会副会长删除?
		}

		playerFamily.onChangePlayerFamily(0);

		this.delFamilyPid(familyID, playerID);

		return true;
	}

	// 玩家加入工会
	public boolean joinFamily(long playerID, long familyID) {

		PlayerMgr playerMgr = PlayerMgr.getInstance();

		Player player = playerMgr.getPlayer(playerID);
		if (player == null) {
			CommLogD.error("joinFamily({},{}) not find player", playerID, familyID);
			return false;
		}
		PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);
		long oldFamilyID = playerFamily.getBo().getFamilyID();
		if (oldFamilyID > 0) {
			CommLogD.error("joinFamily({},{}) have find familyID:{}", playerID, familyID, oldFamilyID);
			return false;
		}

		Family family = this.getFamily(familyID);
		if (family == null) {
			family = this.getFamilyDB(familyID);
			if (family == null) {
				CommLogD.error("joinFamily({},{}) not find familyID", playerID, familyID);
				return false;
			} else {
				this.regFamily(family);
			}
		}

		playerFamily.onChangePlayerFamily(familyID);
		this.addFamilyPid(familyID, playerID);

		return true;
	}

	// --------------获取封包数据-----------------

	// 获取工会完整信息
	public S2117_InitFamily getFamilyInfo(long familyID) {

		Family family = this.getFamily(familyID);
		if (family == null) {
			CommLogD.error("getFamilyInfo not find:{}", familyID);
			return null;
		}

		return family.getFamilyInfo();
	}

	// 获取工会指定排行榜数据
	public S2227_InitRankInfo getFamilyRankInfo(RankType rankType, long familyID) {

//		RankManager rankManager = RankManager.getInstance();
//		PlayerMgr playerMgr = PlayerMgr.getInstance();
//
//		List<Record> listRecord = rankManager.getRankList(rankType, familyID, this.RandCount);
//		int count = listRecord.size();
//
		List<RankPlayerInfo> rankPlayerInfoList = new ArrayList<>();
//
//		for (int index = 0; index < count; index++) {
//			Record record = listRecord.get(index);
//			long pid = record.getPid();
//			int rankID = record.getRank();
//			int value = record.getValue();
//
//			Player player = playerMgr.getPlayer(pid);
//			if (player == null) {
//				CommLogD.error("getFamilyRankInfo not find pid:{}", pid);
//				continue;
//			}
//
//			String name = player.getName();
//			String headImageUrl = player.getHeadImageUrl();
//
//			RankPlayerInfo playerInfo = new RankPlayerInfo();
//			playerInfo.pid = pid;
//			playerInfo.name = name;
//			playerInfo.headImageUrl = headImageUrl;
//			playerInfo.rankID = rankID;
//			playerInfo.value = value;
//
//			rankPlayerInfoList.add(playerInfo);
//
//		}

		return S2227_InitRankInfo.make(rankType.ordinal(), rankPlayerInfoList);
	}

	/**
	 * 改变玩家工会
	 * 
	 * @param playerID
	 * @param familyID
	 * @return
	 */
	public boolean changePlayerFamily(long playerID, long familyID) {
		PlayerMgr playerMgr = PlayerMgr.getInstance();
		// 检查用户是否存在
		Player player = playerMgr.getPlayer(playerID);
		if (player == null) {
			CommLogD.error("ChangePlayerFamily({},{}) not find player", playerID, familyID);
			return false;
		}
		// 玩家工会
		PlayerFamily playerFamily = player.getFeature(PlayerFamily.class);
		long oldFamilyID = playerFamily.getBo().getFamilyID();
		// 玩家已在该工会
		if (oldFamilyID == familyID) {
			CommLogD.error("ChangePlayerFamily({},{}) not find player", playerID, familyID);
			return false;
		}

		Family family = getFamilyDB(familyID);
		if (null == family) {
			CommLogD.error("ChangePlayerFamily({},{}) not find player", playerID, familyID);
			return false;
		}

		FamilyBO familyBO = family.getFamilyBO();
		PlayerBO playerBO = player.getPlayerBO();

		playerBO.setFamilyID(familyID);
		playerBO.setReferer(0);
		playerBO.setOnelevel_agents_id(familyBO.getOnelevel_agents_id());
		playerBO.setTop_agents_id(familyBO.getTop_agents_id());
		playerBO.saveAll();
		playerFamily.onChangePlayerFamily(familyID);
		return true;
	}

	public String output() {
		StringBuilder sBuilder = new StringBuilder();

		sBuilder.append(String.format("\n%10s %10s\n", "familyID", "playerIDList"));

		for (Long familyID : allFamilyPidListMap.keySet()) {
			List<Long> pidIDList = allFamilyPidListMap.get(familyID);

			int pidCount = pidIDList.size();
			if (pidCount > 5) {
				sBuilder.append(String.format("%10s %10s\n", familyID, pidCount));
			} else {
				sBuilder.append(String.format("%10s %10s\n", familyID, pidIDList.toString()));
			}
		}
		String outPutString = sBuilder.toString();
		CommLogD.info(outPutString);
		return outPutString;
	}

}
