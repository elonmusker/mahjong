package com.ddm.server.business.player;

import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.*;
import com.ddm.common.server.websocket.def.ErrorCode;
import com.ddm.server.business.player.feature.PlayerBase;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.config.refdata.ref.RefPlayerInit;
import com.ddm.server.core.config.refdata.ref.RefPlayerName;
import com.ddm.server.core.config.refdata.ref.RefRobot;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.network.client2game.ClientSession;
import com.ddm.server.core.server.ServerConfig;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class PlayerMgr {

	// 在线玩家<pid,player>
	public final Map<Long, Player> allOnLinePlayerMap = Maps.newConcurrentMap();
	// 所有玩家<pid,player>
	public final Map<Long, Player> allPlayerMap = Maps.newConcurrentMap();
	// 所有玩家<name, playerID>
	public final Map<String, Long> allNamePlayerIDMap = Maps.newConcurrentMap();
	// 素有玩家<accountID, playerID>
	public final Map<Long, Long> allAccountIDPlayerIDMap = Maps.newConcurrentMap();

	// 等待创角连接<accountID, session>
	public final Map<Long, ClientSession> allWaitCreateMap = Maps.newConcurrentMap();

	// 锁标志
	private final BaseMutexObject _lock = new BaseMutexObject();
	// private Lock _lock = new ReentrantLock();// 锁对象

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	private static PlayerMgr instance = new PlayerMgr();

	public static PlayerMgr getInstance() {
		return instance;
	}

	private PlayerMgr() {
		_lock.reduceMutexLevel(1);
	}

	// 开服初始化
	public void init() {
		CommLogD.info("[PlayerMgr.init] load player begin...]");

		lock();

		List<PlayerBO> allPlayers = BM.getBM(PlayerBO.class).findAll();
		for (PlayerBO bo : allPlayers) {
			regPlayer(new Player(bo));
		}
		unlock();

		CommLogD.info("[PlayerMgr.init] load player success, count: {}", allPlayerMap.size());
	}

	// 新增玩家对象
	private void regPlayer(Player player) {
		lock();
		PlayerBO playerBO = player.getPlayerBO();
		long playerID = playerBO.getId();
		String playerName = playerBO.getName();
		long accountID = playerBO.getAccountID();

		if (allPlayerMap.get(playerID) != null) {
			CommLogD.error("regPlayer({}) allPlayerMap have find", playerID);
		}
		allPlayerMap.put(playerID, player);

		if (allNamePlayerIDMap.containsKey(playerName)) {
			CommLogD.error("regPlayer({},{}) allNamePlayerIDMap have find ({})", playerName, playerID,
					allNamePlayerIDMap.get(playerName));
		}
		allNamePlayerIDMap.put(playerName, playerID);

		// 机器人不追加
		if (accountID != 0) {
			if (allAccountIDPlayerIDMap.containsKey(accountID)) {
				CommLogD.error("regPlayer({},{}) allAccountIDPlayerIDMap have find ({})", accountID, playerID,
						allAccountIDPlayerIDMap.get(accountID));
			}
			allAccountIDPlayerIDMap.put(accountID, playerID);
		}

		unlock();
	}

	// 注册在线玩家
	public void regOnlinePlayer(Player player) {
		lock();
		long playerID = player.getId();
		allOnLinePlayerMap.put(playerID, player);
		unlock();
	}

	// 卸载在线玩家
	public void unregOnlinePlayer(Player player) {
		lock();
		long playerID = player.getId();
		allOnLinePlayerMap.remove(playerID);
		unlock();
	}

	/**
	 * 获取在线玩家
	 * 
	 * @param pid
	 * @return
	 */
	public Player getOnlinePlayerByPid(long playerID) {
		Player player = allOnLinePlayerMap.get(playerID);

		// if(player == null){
		// CommLogD.error("getOnlinePlayerByPid({}) not online", playerID);
		// }
		return player;

	}

	public boolean havePlayer(long playerID) {
		Player player = allPlayerMap.get(playerID);
		if (player == null) {
			return false;
		}
		return true;
	}

	/**
	 * 获取玩家信息
	 * 
	 * @param pid
	 * @return
	 */
	public Player getPlayer(long playerID) {
		Player player = allPlayerMap.get(playerID);
		if (player == null) {
//			CommLogD.error("getPlayer({}) not find player", playerID);
		}
		return player;
	}

	/**
	 * 通过微信UID获取玩家信息
	 * @param uid
	 * @return
	 */
	public Player uidGetPlayer(String uid) {
		PlayerBO playerBO = BM.getBM(PlayerBO.class).findOne("wx_unionid", uid);
		// 数据库中查询用户信息
		if (null == playerBO) {
			return null;
		}
		// 通过查询的用户ID 获取玩家信息
		return getPlayer(playerBO.getId());
	}
	
	/**
	 * 更新玩家信息
	 * 从数据库获取指定玩家数据
	 * @param playerID 玩家ID
	 * @return
	 */
	public boolean updatePlayerMgr (long playerID) {
		PlayerBO playerBO = BM.getBM(PlayerBO.class).findOne("id", playerID);
		if (playerBO == null)
			return false;
		Player player= new Player(playerBO);
		lock();
		this.allPlayerMap.put(playerID, player);
		unlock();
		return true;
	}
	
	/**
	 * 更新玩家信息
	 * @param playerID
	 * @return
	 */
	public boolean updatePlayer (long playerID) {
		Player player = this.getPlayer(playerID);
		if (player == null)
			return false;
		PlayerBO playerBO = BM.getBM(PlayerBO.class).findOne("id", playerID);
		if (playerBO == null)
			return false;
		lock();
		player.updatePlayer(playerBO);
		unlock();
		return true;
	}
	
	
	
	// 判断玩家是否存在
	public boolean havePlayerByAccountID(long accountID) {
		if (!allAccountIDPlayerIDMap.containsKey(accountID)) {
			return false;
		}
		long playerID = allAccountIDPlayerIDMap.get(accountID);

		Player player = allPlayerMap.get(playerID);
		if (player == null) {
			CommLogD.error("havePlayerByAccountID({},{}) not find player", accountID, playerID);
			return false;
		}
		return true;
	}

	/**
	 * 通过账号ID获取玩家对象
	 * 
	 * @param pid
	 * @return
	 */
	public Player getPlayerByAccountID(long accountID) {

		if (!allAccountIDPlayerIDMap.containsKey(accountID)) {
			CommLogD.error("getPlayerByAccountID({}) not find", accountID);
			return null;
		}

		long playerID = allAccountIDPlayerIDMap.get(accountID);
		Player player = allPlayerMap.get(playerID);
		if (player == null) {
			CommLogD.error("getPlayerByAccountID({},{}) not find player", playerID, accountID);
		}
		return player;

	}
	
	public long accountIDGetPid (long accountID) {
		long playerID = allAccountIDPlayerIDMap.get(accountID);
		return playerID;
	}
	
	/**
	 * 排行榜使用
	 * @param accountID
	 * @return
	 */
	public long accountIDGetPidRank (long accountID) {
		// 检查是否有accountID
		if (this.allAccountIDPlayerIDMap.containsKey(accountID)) {
			// 获取  accountID 对应的 pid
			return allAccountIDPlayerIDMap.get(accountID);
		} else {
			// 否则 pid == 0;
			return 0L;
		}
	}

	public int getOnlinePlayerSize () {
		return this.allOnLinePlayerMap.size();
	}
	
	/**
	 * 通过名字来检索
	 * 
	 * @param name
	 *            玩家名称
	 * @return
	 */
	public boolean havePlayerByName(String playerName) {
		return allNamePlayerIDMap.containsKey(playerName);
	}

	/**
	 * 所有以存储玩家
	 *
	 * @return
	 */
	public List<Player> getAllPlayers() {
		return Lists.newArrayList(allPlayerMap.values());
	}

	/**
	 * 所有在线玩家集合
	 *
	 * @return
	 */
	public Collection<Long> getPlayerIDList() {
		return Lists.newArrayList(allPlayerMap.keySet());
	}

	/**
	 * 所有在线玩家集合
	 *
	 * @return
	 */
	public Collection<Player> getOnlinePlayers() {
		List<Player> players = Lists.newArrayList(allOnLinePlayerMap.values());
		return players;
	}

	/**
	 * 所有在线玩家集合
	 *
	 * @return
	 */
	public Collection<Long> getOnlinePlayerIDList() {
		return Lists.newArrayList(allOnLinePlayerMap.keySet());
	}

	/**
	 * 创建玩家对象
	 * 
	 * @param newBO
	 * @return
	 */
	public Player createPlayer(PlayerBO newBO) {
		Player ret = null;
		lock();
		do {
			try {
				boolean suc = newBO.insert_sync();
				if (suc) {
					ret = new Player(newBO);
					regPlayer(ret);
				}
			} catch (Exception e) {
				CommLogD.error("数据库中已经存在名为{}的玩家", newBO.getName());
			}
		} while (false);
		unlock();

		return ret;
	}

	/**
	 * 记录等待创建角色的账号ID连接
	 * 
	 */
	public void addWaitCreateAccountID(long accountID, ClientSession session) {
		allWaitCreateMap.put(accountID, session);
	}

	/**
	 * 删除等待创建角色的账号ID连接
	 * 
	 */
	public void deleteWaitCreateAccountID(long accountID) {
		allWaitCreateMap.remove(accountID);
	}

	/**
	 * 获取等待创建角色的账号ID连接session
	 * 
	 */
	public ClientSession getWaitCreateSessionByAccountID(long accountID) {
		return allWaitCreateMap.get(accountID);
	}

	/**
	 * session与Player建立连接,这个锁必须是独立的,只保证链接对接的顺序同步
	 * 
	 * @param session
	 * @param player
	 * @return
	 */
	public synchronized boolean connectPlayer(ClientSession session, Player player) {
		ClientSession oldSession = player.getClientSession();
		// 重复enter
		if (oldSession == session) {
			return true;
		}

		// ================= 释放旧的 ======================
		if (oldSession != null) {
			// 旧的连接，被替换
			oldSession.losePlayer();
		}

		Player oldPlayer = session.getPlayer();
		if (oldPlayer != null) {
			// 旧的账号， 失去连接
			oldPlayer.loseSession();
		}

		// ================= 对接新的 ======================
		session.bindPlayer(player);
		player.bindSession(session);
		return true;
	}

	/**
	 * 改名更新缓存
	 * 
	 * @param cid
	 * @param oldName
	 * @param newName
	 */
	public void onPlayerRename(long playerID, String oldName, String newName) {
		lock();

		Player player = getPlayer(playerID);
		if (player != null) {
			this.allNamePlayerIDMap.remove(oldName);
			this.allNamePlayerIDMap.put(newName, playerID);
		}

		unlock();
	}

	public String output() {
		StringBuilder sBuilder = new StringBuilder();
		lock();

		sBuilder.append(String.format("online:%s, all:%s\n", this.allOnLinePlayerMap.size(), this.allPlayerMap.size()));
		sBuilder.append(
				String.format("%20s %10s %10s %10s %10s %10s\n", "cid", "sid", "pid", "isOnline", "lv", "name"));
		for (Player player : this.allPlayerMap.values()) {
			sBuilder.append(String.format("%20s %10s %10s %10s %10s %10s\n", player.getId(), player.getSid(),
					player.getAccountID(), player.isOnline(), player.getLv(), player.getName()));
		}
		unlock();
		return sBuilder.toString();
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
			if (!this.allNamePlayerIDMap.containsKey(str)) {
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
	public Player createRobot(RefRobot init) {
		String roleName = getRandomName();
		this.lock();
		try {
			String testHeadImageUrl = "";
			PlayerBO bo = new PlayerBO();
			bo.setName(roleName);
			bo.setAccountID(0);
			bo.setSid(ServerConfig.ServerID());
			bo.setLv(0);
			bo.setVipLevel(init.VIP);
			bo.setSex(0);
			bo.setHeadImageUrl(testHeadImageUrl);
			Player player = this.createPlayer(bo);
			if (player == null) {
				return null;
			}
			player.getFeature(PlayerBase.class).onCreate(init);
			return player;
		} catch (Exception e) {
			CommLogD.error("创建角色失败出现异常", e);
			return null;
		} finally {
			this.unlock();
		}
	}

	/**
	 * 创建玩家Player
	 * 
	 * @param session
	 * @param openid
	 * @param sid
	 * @param name
	 * @param selectedId
	 * @return
	 */
	public ErrorCode createPlayer(ClientSession session, long accountID, int serverID, String name, String headImageUrl,
			int sex, int referer, long familyID, int onelevel_agents_id, int top_agents_id, int real_referer,int tourist) {
		Player player = null;
		this.lock();
		try {
			PlayerBO bo = new PlayerBO();
			bo.setAccountID(accountID);
			bo.setSid(serverID);
			bo.setName(name);
			bo.setSex(sex);
			bo.setCreateTime(CommTime.nowMS());
			bo.setHeadImageUrl(headImageUrl);
			bo.setReferer(referer);
			bo.setFamilyID(familyID);
			bo.setOnelevel_agents_id(onelevel_agents_id);
			bo.setTop_agents_id(top_agents_id);
			bo.setReal_referer(real_referer);
			bo.setWx_unionid(session.getWxUnionid());
			bo.setIcon(tourist);
			initPlayerBO(bo, 0);
			player = this.createPlayer(bo);
			if (player == null) {
				return ErrorCode.NotAllow;
			}
			player.getFeature(PlayerBase.class).onCreate(0);
		} catch (Exception e) {
			CommLogD.error("创建角色失败出现异常", e);
			return ErrorCode.NotAllow;
		} finally {
			this.unlock();
		}
		this.connectPlayer(session, player);

		return ErrorCode.Success;
	}

	/**
	 * 根据配表初始化
	 * 
	 * @param bo
	 * @param initType
	 */
	public void initPlayerBO(PlayerBO bo, int initType) {
		// CommLogD.error("initPlayerBO initType {}", initType);
		RefPlayerInit playerInit = RefDataMgr.get(RefPlayerInit.class, initType);
		if (playerInit == null) {
			playerInit = RefDataMgr.get(RefPlayerInit.class, 0);
		}
		bo.setLv(0);
		bo.setVipLevel(playerInit.VipLevel);
		bo.setGmLevel(playerInit.GmLevel);

		// bo.setRoomCard(playerInit.RoomCard);
		bo.setRoomCard(Config.newPlayerCard());
		bo.setCrystal(playerInit.Crystal);
		bo.setGold(Config.newPlayerGold());
	}

	/**
	 * 释放玩家-对组建进行卸载
	 * 
	 * @param activeTime
	 */
	public void releasPlayer(int activeTime) {
		for (Player player : this.getAllPlayers()) {
			player.releaseFeature(activeTime);
		}
	}

	//////////////////// 简单推荐玩家好友系统 ////////////////////////////////////
	public List<Player> randomLoadOnlinePlayersSync(int count, Collection<Long> exceptCids) {
		List<Player> randomOnlinePlayers = Lists.newArrayList();
		for (Player player : this.allPlayerMap.values()) {
			if (exceptCids.contains(player.getId())) {
				continue;
			}
			randomOnlinePlayers.add(player);
		}
		if (randomOnlinePlayers.size() <= count) {
			return randomOnlinePlayers;
		}
		List<Player> listPlayers = Lists.newArrayList();
		int randIndex = CommMath.randomInt(randomOnlinePlayers.size() - count);
		for (int i = randIndex; i < randomOnlinePlayers.size(); i++) {
			Player player = randomOnlinePlayers.get(i);
			listPlayers.add(player);
			if (listPlayers.size() == count) {
				break;
			}
		}
		return listPlayers;
	}

	public long randomLoadPlayerID() {
		List<Long> randomPlayers = Lists.newArrayList(this.allPlayerMap.keySet());
		int randIndex = CommMath.randomInt(randomPlayers.size() - 1);
		return randomPlayers.get(randIndex);
	}
}
