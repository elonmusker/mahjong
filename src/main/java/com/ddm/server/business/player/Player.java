/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.player;

import BaseCommon.CommClass;
import BaseThread.BaseMutexInstance;
import BaseThread.BaseMutexObject;
import com.ddm.common.cenum.PlayerEnum.GMLEVEL;
import com.ddm.common.cenum.PlayerEnum.TRY_TO_PLAY_USERS;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.Player.Property;
import com.ddm.common.proto.c2s.cclass.Player.PropertyLong;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.iclass.S1010_SystemMessage;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.room.RoomMgr;
import com.ddm.server.business.player.feature.Feature;
import com.ddm.server.business.player.feature.PlayerArena;
import com.ddm.server.business.player.feature.PlayerBase;
import com.ddm.server.business.player.feature.features.DailyRefreshFeature;
import com.ddm.server.core.database.game.bo.PlayerBO;
import com.ddm.server.core.database.game.bo.PlayerGameRecordBO;
import com.ddm.server.core.logger.flow.FlowLogger;
import com.ddm.server.core.network.client2game.ClientSession;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class Player {

	private long roomID  = 0L;  //房间ID
	
	private List<Integer> gameList = new ArrayList<Integer>();
	final protected BaseMutexObject m_mutex = new BaseMutexObject();
	final protected BaseMutexInstance m_mutexIns = new BaseMutexInstance();
	// 用户行为锁

	private int hourTime = 0;
	private long lastTime = 0L;

	public long getLastTime() {
		return lastTime;
	}

	public void setLastTime(long lastTime) {
		this.lastTime = lastTime;
	}

	public void lockIns() {
		m_mutexIns.lock();
	}

	//
	public void unlockIns() {
		m_mutexIns.unlock();
	}

	public void lock() {
		m_mutex.lock();
	}

	//
	public void unlock() {
		m_mutex.unlock();
	}

	private final PlayerBO playerBO;
	private final boolean isVPlayer;

	public Player(PlayerBO playerBO) {
		this.playerBO = playerBO;

		long accountID = playerBO.getAccountID();
		if (accountID == 0) {
			this.isVPlayer = true;
		} else {
			this.isVPlayer = false;
		}

		m_mutex.reduceMutexLevel(2);
	}

	/**
	 * 更新玩家信息
	 * @param playerBO
	 */
	public void updatePlayer (PlayerBO playerBO) {
		this.playerBO.setReferer(playerBO.getReferer());
		this.playerBO.setFamilyID(playerBO.getFamilyID());
		this.playerBO.setOnelevel_agents_id(playerBO.getOnelevel_agents_id());
		this.playerBO.setTop_agents_id(playerBO.getTop_agents_id());
	}
	
	/**
	 * 在线时间+1
	 */
	public void addHourTime() {
		hourTime++;
	}

	/**
	 * 获取在线小时
	 * 
	 * @return
	 */
	public int getHourTime() {
		return hourTime;
	}

	/**
	 * 清空在线小时
	 * 
	 * @return
	 */
	public void cleanHourTime() {
		this.hourTime = 0;
	}

	/**
	 * 玩家游戏列表
	 * 
	 * @param gameType
	 */
	public void setGameList(int gameType) {
		if (!gameList.contains(gameType)) {
			gameList.add(gameType);
		}
	}

	/**
	 * 获取游戏列表
	 * 
	 * @return
	 */
	public String getGameList() {
		return gameList.toString();
	}

	/**
	 * 清除游戏列表
	 */
	public void clearGameList() {
		gameList.clear();
	}

	public PlayerBO getPlayerBO() {
		return playerBO;
	}

	// 需要被抛弃的接口
	public long getPid() {
		return playerBO.getId();
	}

	// 新接口
	public long getId() {
		return playerBO.getId();
	}

	public long getAccountID() {
		return playerBO.getAccountID();
	}

	public int getSid() {
		return playerBO.getSid();
	}

	public String getName() {
		return playerBO.getName();
	}

	public String getHeadImageUrl() {
		return playerBO.getHeadImageUrl();
	}

	public int getLv() {
		return playerBO.getLv();
	}

	public int getVipLevel() {
		return playerBO.getVipLevel();
	}

	/**
	 * 保存 微信ID
	 * @param wx_unionid
	 */
	public void saveWx_unionid(String wx_unionid) {
		lock();
		this.playerBO.saveWx_unionid(wx_unionid);
		unlock();
	}
	
	/**
	 * 是否游客
	 * T : 是
	 * F : 否
	 * @return
	 */
	public boolean isTourist() {
		return this.playerBO.getIcon() >0;
	}
	
	/**
	 * 试玩用户
	 * @return
	 */
	public void tryToPlayUsers () {
		// 检查用户是否试玩
		if (this.playerBO.getVipLevel() > 0) {
			return ;
		}
		// 如果试玩用户是游客
		if (isTourist()) {
			return;
		}
		// 获取秒级时间戳
		int createPlayerTime = (int) (this.playerBO.getCreateTime() /1000);
		// 检查是否同一天注册并玩房卡游戏。
		if (CommTime.isSameDayWithInTimeZone(createPlayerTime,CommTime.nowSecond())) {
			// 设置同一天
			this.playerBO.saveVipLevel(TRY_TO_PLAY_USERS.CUR_TRIAL_PLAY.value());
			FlowLogger.playerDataLog(this.playerBO.getId(), this.playerBO.getCreateTime(), TRY_TO_PLAY_USERS.CUR_TRIAL_PLAY.value());
		} else {
			this.playerBO.saveVipLevel(TRY_TO_PLAY_USERS.NOT_TRY_TO_PLAY.value());
		}
	}

	
	/**
	 * 推荐人
	 * 
	 * @return
	 */
	public int getReferer() {
		return playerBO.getReferer();
	}

	public int getCrystal() {
		return playerBO.getCrystal();
	}
	
	public long getFamiliID() {
		return playerBO.getFamilyID();
	}

	public int getOnelevel_agents_id() {
		return playerBO.getOnelevel_agents_id();
	}

	public int getTop_agents_id() {
		return playerBO.getTop_agents_id();
	}

	public void setCurrentGameType(int currentGameType) {
		playerBO.savecurrentGameType(currentGameType);
	}

	public void cleanCurrentGameType() {
		playerBO.savecurrentGameType(-1);
	}

	public void setRealPlayer(String realName, String realNumber) {
		playerBO.saveRealName(realName);
		playerBO.saveRealNumber(realNumber);

	}

	/**
	 * 获取房卡
	 * @return
	 */
	public int getRoomCard () {
		return this.playerBO.getRoomCard() + this.playerBO.getZleRoomCard();
		
	}

	
	
	public boolean isVirtualPlayer() {
		return isVPlayer;
	}

	public boolean isBanned() {
		int expiredTime = playerBO.getBannedLoginExpiredTime();
		return expiredTime == -1 || expiredTime > CommTime.nowSecond();
	}

	// 更新玩家头像URL
	public void updateHeadImageUrl(String newHeadImageUrl, String nickName) {

		if (newHeadImageUrl.length() == 0) {
			return;
		}
		this.lock();

		this.playerBO.setName(nickName);
		this.playerBO.saveHeadImageUrl(newHeadImageUrl);

		this.unlock();

	}

	// 更新玩家昵称
	public void updateNickName(String nickName) {

		if (nickName.length() == 0) {
			return;
		}
		this.lock();

		this.playerBO.setName(nickName);

		this.unlock();

	}

	// 组件列表
	private Hashtable<String, Feature> features = new Hashtable<>();

	public boolean isLoaded(Class<? extends Feature> clazz) {
		return features.get(clazz.getName()) != null;
	}

	@SuppressWarnings("unchecked")
	public <T extends Feature> T getFeature(Class<T> clazz) {
		Feature feature = getFeature(clazz.getName());
		feature.tryLoadDBData();
		return (T) feature;
	}

	private Feature getFeature(String featureName) {
		Feature feature = features.get(featureName);
		if (feature != null) {
			feature.updateLastActiveTime();
			return feature;
		}
		synchronized (features) {
			feature = features.get(featureName);
			if (feature != null) {
				return feature;
			}
			try {
				Class<?> cs = CommClass.forName(featureName);
				@SuppressWarnings("unchecked")
				Constructor<Feature> constructor = (Constructor<Feature>) cs.getConstructor(Player.class);
				feature = constructor.newInstance(this);
				features.put(featureName, feature);
				return feature;
			} catch (Exception e) {
				CommLogD.error(e.getMessage(), e);
				System.exit(-1);
				return null;
			}
		}
	}

	/**
	 * 释放组件
	 * 
	 * @param activeTime
	 *            --保持活跃留存的秒数-当前为一天时间的秒数
	 */
	public void releaseFeature(int activeTime) {
		int curTime = CommTime.nowSecond();

		// 不是正常玩家，不处理
		if (this.isVirtualPlayer())
			return;

		// 在线的不处理
		if (isOnline())
			return;

		// activeTime时间内使用过，先不处理
		if (getPlayerBO().getLastLogin() + activeTime > curTime) {
			return;
		}

		lockIns();
		try {
			for (Feature feature : new ArrayList<>(features.values())) {
				// activeTime时间内使用过，先不处理
				if (feature.getLastActiveTime() + activeTime > curTime) {
					continue;
				}
				features.remove(feature.getClass().getName());
			}
		} catch (Exception e) {
			CommLogD.error("释放玩家Feature时发生异常", e);
		}

		unlockIns();
	}

	// ============================== 网络相关 ====================================
	private ClientSession session;

	public ClientSession getClientSession() {
		return session;
	}

	public boolean isOnline() {
		return session != null;
	}

	public void bindSession(ClientSession session) {
		lockIns();
		// 连接到来
		this.session = session;
		this.setLastTime(0L);
		// 标识玩家在线
		PlayerMgr.getInstance().regOnlinePlayer(this);
		if (!CommTime.isSameDayWithInTimeZone(this.playerBO.getLastLogin(),CommTime.nowSecond()) && isTourist()) {
			FlowLogger.playerDataLog(this.playerBO.getId(), this.playerBO.getCreateTime(), TRY_TO_PLAY_USERS.NEW_USER.value());
		}
		// 更新最近一次登陆的时间
		addLoginNum();
		playerBO.saveLastLogin(CommTime.nowSecond());
		// 触发连接对接
		this.getFeature(PlayerBase.class).onConnect();
		// 更新掉线状态

		RoomMgr.getInstance().lostConnect(this.getId(), false);
		
		cleanHourTime();
		this.getFeature(PlayerArena.class).bindOrloseSession(true);
		unlockIns();
	}

	public void loseSession() {
		PlayerMgr.getInstance().unregOnlinePlayer(this);
		session = null;
		// 更新掉线状态
		RoomMgr.getInstance().lostConnect(this.getId(), true);
		
		this.getFeature(PlayerArena.class).bindOrloseSession(false);
		// this.getFeature(PlayerBase.class).onDisconnect();
		PlayerGameRecordBO playerGameRecord = new PlayerGameRecordBO();
		playerGameRecord.setPid(getPid());
		playerGameRecord.setLastLogin(playerBO.getLastLogin());
		playerGameRecord.setLastLogout(playerBO.getLastLogout());
		playerGameRecord.setGameList(getGameList());
		playerGameRecord.setCreateTime(CommTime.nowSecond());
		playerGameRecord.insert();
		cleanHourTime();
		clearGameList();
	}

	/**
	 * 连续登录
	 */
	private void addLoginNum (){
		int missDays = 0;
		missDays = CommTime.daysBetween(this.playerBO.getLastLogin(), CommTime.nowSecond());
		if (missDays <= 0)
			return;
		if (missDays == 1) {
			int loginIn = this.playerBO.getLv() + 1;
			if (loginIn >20) {
				this.playerBO.saveLv(1);
			} else {
				this.playerBO.saveLv(loginIn);
			}
		} else {
			this.playerBO.saveLv(1);
		}
	}
	
	// ============================== 网络相关 ====================================
	public void pushProto(BaseSendMsg msg) {
		pushProto(msg.getOpName(), msg);
	}

	public void pushProto(String operation, Object proto) {
		if (session != null && session.isPrint()) {
			CommLogD.error(String.format("[notify][%s]：%s", operation, proto.toString()));
		}

		if (session != null) {
			session.notifyMessage(operation, proto);
		}
	}

	public void pushProperties(String name, int value) {
		List<Property> properties = new ArrayList<>();
		properties.add(new Property(name, value));
		this.pushProperties(properties);
	}

	public void pushProperties(String name, long value) {
		List<PropertyLong> properties = new ArrayList<>();
		properties.add(new PropertyLong(name, value));
		this.pushLongProperties(properties);
	}

	public void pushProperties(String name0, int value0, String name1, int value1) {
		List<Property> properties = new ArrayList<>();
		properties.add(new Property(name0, value0));
		properties.add(new Property(name1, value1));
		this.pushProperties(properties);
	}

	public void pushProperties(List<Property> properties) {
		this.pushProto("playerchanged", properties);
	}

	public void pushLongProperties(List<PropertyLong> properties) {
		this.pushProto("playerchanged", properties);
	}

	public void pushMessage(String key, String... params) {
		ArrayList<String> p = new ArrayList<>();
		for (String s : params)
			p.add(s);
		pushProto("S1010_SystemMessage", S1010_SystemMessage.make(key, p));
	}

	// ============================== 刷新组件 ====================================
	private DailyRefreshFeature dailyRefreshFeature;
	private Object dailyLockObject = new Object();

	public boolean isDailyRefreshLoaded() {
		return dailyRefreshFeature != null;
	}

	public DailyRefreshFeature getDailyRefreshFeature() {
		if (null == dailyRefreshFeature) {
			synchronized (dailyLockObject) {
				if (null == dailyRefreshFeature)
					dailyRefreshFeature = new DailyRefreshFeature(this);
			}
		}
		return dailyRefreshFeature;
	}

	public ShortPlayer getShortPlayer() {
		ShortPlayer ret = new ShortPlayer();
		ret.name = playerBO.getName();
		ret.pid = getPid();
		ret.iconUrl = playerBO.getHeadImageUrl();
		ret.accountID = playerBO.getAccountID();
		return ret;
	}

	
	//获取房间id 
	public long getRoomID() {
		return this.roomID;
	}
	
	//设置房间ID
	public void setRoomID(long roomID) {
		this.roomID = roomID;
	}
	
	/**
	 * 是否拥有GM权限
	 * @return
	 */
	public boolean isGmLevel () {
		if (this.playerBO.getGmLevel() >= GMLEVEL.GMLEVEL_LEVEL_ONE.value() )
			return true;
		return false;
	}
	
	public boolean isGmLevelEx () {
		if (this.playerBO.getGmLevel() >= GMLEVEL.GMLEVEL_LEVEL_TWO.value() )
			return true;
		return false;
	}
	



	
	
}
