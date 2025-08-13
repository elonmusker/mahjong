package com.ddm.server.business.global.gmmail;

import BaseTask.SyncTask.SyncTaskManager;
import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.RobotManager;
import com.ddm.server.business.player.feature.features.MailFeature;
import com.ddm.server.business.player.item.Reward;
import com.ddm.server.business.player.item.UniformItem;
import com.ddm.server.core.config.refdata.RefDataMgr;
import com.ddm.server.core.database.game.bo.GlobalMailBO;
import com.ddm.server.core.database.game.bo.PlayerMailBO;
import com.ddm.server.core.logger.flow.FlowLogger;
import com.google.common.collect.Lists;

import java.util.*;

/**
 * 邮件管理数据类
 * 
 * 
 * @date 2016年2月14日
 */
public class MailCenter {

	private static MailCenter instance = new MailCenter();

	public static MailCenter getInstance() {
		return instance;
	}

	// 全局邮件列表
	public List<GlobalMailBO> allBOs = Lists.newArrayList();
	// 缓存邮件列表<cid, 邮件列表>
	public HashMap<Long, List<PlayerMailBO>> offLineMailCached = new HashMap<>();

	// 锁标志信息
	protected BaseMutexObject m_mutex = new BaseMutexObject();

	public void lock() {
		m_mutex.lock();
	}

	public void unlock() {
		m_mutex.unlock();
	}

	public void init() {
		allBOs = BM.getBM(GlobalMailBO.class).findAll();
		// 排序
		Collections.sort(allBOs, new Comparator<GlobalMailBO>() {

			public int compare(GlobalMailBO o1, GlobalMailBO o2) {
				return (int) (o1.getId() - o2.getId());
			}
		});
		// 定期清理
		SyncTaskManager.schedule(10 * 60 * 1000, () -> {
			clearGlobalMail();
			return true;
		});
	}

	/**
	 * 返回玩家加载的所有邮件
	 * 
	 * @param
	 * @return
	 */

	public List<PlayerMailBO> loadPrivateMail(long cid) {
		List<PlayerMailBO> mails = BM.getBM(PlayerMailBO.class).findAll("pid", cid);
		synchronized (this.offLineMailCached) {
			List<PlayerMailBO> cached = this.offLineMailCached.get(cid);
			if (cached != null && cached.size() > 0) {
				mails.addAll(cached);
			}
			return mails;
		}
	}

	/**
	 * 清除过期全局邮件
	 */

	public void clearGlobalMail() {
		if (this.allBOs.size() <= 0) {
			return;
		}
		this.lock();
		List<GlobalMailBO> removeList = new ArrayList<>();
		int curTime = CommTime.nowSecond();
		for (GlobalMailBO bo : this.allBOs.subList(0, this.allBOs.size() - 1)) {
			if (bo.getCreateTime() + bo.getExistTime() < curTime) {
				removeList.add(bo);
			}
		}
		for (GlobalMailBO bo : removeList) {
			this.allBOs.remove(bo);
			bo.del();
		}
		this.unlock();
	}

	/**
	 * 获取全局邮件列表
	 * 
	 * @return
	 */
	public List<GlobalMailBO> getGlobalMailList() {
		List<GlobalMailBO> list = null;
		this.lock();
		list = Lists.newArrayList(this.allBOs);
		this.unlock();
		return list;
	}

	/**
	 * 添加广播邮件
	 * 
	 * @param senderName
	 * @param title
	 * @param content
	 * @param existTime
	 * @param pickUpExistTime
	 * @param uniformIDList
	 * @param uniformCountList
	 */
	public void sendGlobalMail(String senderName, String title, String content, int existTime, int pickUpExistTime,
			String uniformIDList, String uniformCountList) {
		if (existTime == 0) {
			existTime = RefDataMgr.getFactor("MailDefaultExistTime", 86400 * 7);
		}
		GlobalMailBO bo = new GlobalMailBO();
		bo.setSenderName(senderName);
		bo.setTitle(title);
		bo.setContent(content);
		bo.setCreateTime(CommTime.nowSecond());
		bo.setExistTime(existTime);
		bo.setPickUpExistTime(pickUpExistTime);
		bo.setUniformIDList(uniformIDList);
		bo.setUniformCountList(uniformCountList);

		this.lock();
		bo.insert();
		this.allBOs.add(bo);
		this.unlock();

		// 在线玩家，通知领取最新全局邮件
		Collection<Player> players = PlayerMgr.getInstance().getOnlinePlayers();
		for (Player p : players) {
			SyncTaskManager.task(() -> p.getFeature(MailFeature.class).achieveGlobalMail());
		}
	}

	/**
	 * 对玩家发私人邮件
	 * 
	 * @param cid
	 * @param senderName
	 * @param title
	 * @param content
	 * @param prize
	 */
	public void sendMail(long cid, String senderName, String title, String content, Reward prize) {
		String uniformIds = "", counts = "";
		for (UniformItem item : prize) {
			uniformIds = uniformIds + item.getUniformId() + ";";
			counts = counts + item.getCount() + ";";
		}
		sendMail(cid, senderName, title, content, uniformIds, counts);
	}

	/**
	 * 对玩家发私人邮件
	 * 
	 * @param cid
	 * @param senderName
	 * @param title
	 * @param content
	 * @param uniformIdList
	 * @param countList
	 */
	public void sendMail(long cid, String senderName, String title, String content, List<Integer> uniformIdList,
			List<Integer> countList) {
		int existTime = RefDataMgr.getFactor("MailDefaultExistTime", 86400 * 7);
		int pickUpExistTime = 0;
		if (uniformIdList == null || uniformIdList.size() == 0) {
			pickUpExistTime = RefDataMgr.getFactor("MailDefaultPickExistTime", 86400 * 3);
		}
		sendMail(cid, senderName, title, content, existTime, pickUpExistTime, uniformIdList, countList);
	}

	/**
	 * 对玩家发私人邮件
	 * 
	 * @param cid
	 * @param senderName
	 * @param title
	 * @param content
	 * @param uniformIds
	 * @param counts
	 */
	public void sendMail(long cid, String senderName, String title, String content, String uniformIds, String counts) {
		int existTime = RefDataMgr.getFactor("MailDefaultExistTime", 86400 * 7);
		int pickUpExistTime = 0;
		if (uniformIds == null || uniformIds.length() == 0) {
			pickUpExistTime = RefDataMgr.getFactor("MailDefaultPickExistTime", 86400 * 3);
		}
		sendMail(cid, senderName, title, content, existTime, pickUpExistTime, uniformIds, counts);
	}

	// /**
	// * 对玩家发私人邮件
	// *
	// * @param cid
	// * @param mailId
	// * @param param
	// */
	// public void sendMail(long cid, int mailId, String... param) {
	// RefMail refMail = RefDataMgr.get(RefMail.class, mailId);
	// RefReward refReward = RefDataMgr.get(RefReward.class, refMail.RewardId);
	// String content = refMail.Content;
	// for (int i = 0; i < param.length; ++i) {
	// content = content.replace("{" + i + "}", param[i]);
	// }
	// List<Integer> uniformIdList = null, countList = null;
	// if (refReward != null) {
	// uniformIdList = Lists.newArrayList();
	// countList = Lists.newArrayList();
	// for (UniformItem item : refReward.genReward()) {
	// uniformIdList.add(item.getUniformId());
	// countList.add(item.getCount());
	// }
	// }
	// sendMail(cid, "", refMail.Title, content, refMail.ExistTime,
	// refMail.PickUpExistTime, uniformIdList, countList);
	// }

	// /**
	// * 对玩家发私人邮件-额外奖励
	// *
	// * @param cid
	// * @param mailId
	// * @param uniformId
	// * @param count
	// * @param param
	// */
	// public void sendMail(long cid, int mailId, int uniformId, int count,
	// String... param) {
	// List<Integer> uniformIdList = Lists.newArrayList(), countList =
	// Lists.newArrayList();
	// uniformIdList.add(uniformId);
	// countList.add(count);
	// sendMail(cid, mailId, uniformIdList, countList, param);
	// }

	// /**
	// * 对玩家发私人邮件-额外奖励
	// *
	// * @param cid
	// * @param mailId
	// * @param extUniformIdList
	// * @param extCountList
	// * @param param
	// */
	// public void sendMail(long cid, int mailId, List<Integer>
	// extUniformIdList, List<Integer> extCountList, String... param) {
	// RefMail refMail = RefDataMgr.get(RefMail.class, mailId);
	// RefReward refReward = RefDataMgr.get(RefReward.class, refMail.RewardId);
	// String content = refMail.Content;
	// for (int i = 0; i < param.length; ++i) {
	// content = content.replace("{" + i + "}", param[i]);
	// }
	// List<Integer> uniformIdList = Lists.newArrayList(), countList =
	// Lists.newArrayList();
	// if (refReward != null) {
	// for (UniformItem uniform : refReward.genReward()) {
	// uniformIdList.add(uniform.getUniformId());
	// countList.add(uniform.getCount());
	// }
	// }
	// if (extUniformIdList != null && extUniformIdList.size() > 0) {
	// uniformIdList.addAll(extUniformIdList);
	// countList.addAll(extCountList);
	// }
	// sendMail(cid, "", refMail.Title, content, refMail.ExistTime,
	// refMail.PickUpExistTime, uniformIdList, countList);
	// }
	//
	// /**
	// * 发送邮件-zone服使用
	// * 注:附件内容=RefMail配置的奖励 + extrasItemList和extrasCountList额外奖励共兩部份
	// *
	// * @param cid
	// * @param mailId
	// * @param extrasUniformIds
	// * @param extrasCounts
	// * @param params
	// */
	// public void sendMail(long cid, int mailId, String extrasUniformIds,
	// String extrasCounts, String params) {
	// RefMail refMail = RefDataMgr.get(RefMail.class, mailId);
	// // 邮件内容
	// String content = refMail.Content;
	// if (params != null && params.length() > 0) {
	// String[] array = params.split(";");
	// for (int i = 0; i < array.length; ++i) {
	// content = content.replace("{" + i + "}", array[i]);
	// }
	// }
	// // 附件内容
	// StringBuilder itemId = new StringBuilder();
	// StringBuilder counts = new StringBuilder();
	// // 邮件奖励
	// RefReward reward = RefDataMgr.get(RefReward.class, refMail.RewardId);
	// if (reward != null) {
	// for (UniformItem item : reward.genReward()) {
	// itemId.append(item.getUniformId()).append(';');
	// counts.append(item.getCount()).append(';');
	// }
	// }
	// // 额外奖励
	// if (extrasUniformIds != "" && extrasUniformIds.length() > 0) {
	// itemId.append(extrasUniformIds);
	// counts.append(extrasCounts);
	// }
	// if (itemId.toString().endsWith(";")) {
	// itemId.deleteCharAt(itemId.length() - 1);
	// }
	// if (counts.toString().endsWith(";")) {
	// counts.deleteCharAt(counts.length() - 1);
	// }
	// sendMail(cid, "", refMail.Title, content, refMail.ExistTime,
	// refMail.PickUpExistTime, itemId.toString(), counts.toString());
	// }

	/**
	 * 缓存离线玩家邮件
	 * 
	 * @param cid
	 * @param mail
	 */
	private void addCachedPrivateMail(long cid, PlayerMailBO mail) {
		synchronized (this.offLineMailCached) {
			List<PlayerMailBO> mails = this.offLineMailCached.get(cid);
			if (mails == null) {
				this.offLineMailCached.put(cid, mails = new ArrayList<>());
			}
			mails.add(mail);
			this.offLineMailCached.put(cid, mails);

		}
	}

	/**
	 * 对玩家发私人邮件
	 * 
	 * @param cid
	 * @param senderName
	 * @param title
	 * @param content
	 * @param existTime
	 * @param pickUpExistTime
	 * @param uniformIdList
	 * @param countList
	 */
	private void sendMail(long cid, String senderName, String title, String content, int existTime, int pickUpExistTime,
			List<Integer> uniformIdList, List<Integer> countList) {
		String uniformIds = "", counts = "";
		if (uniformIdList != null && uniformIdList.size() > 0) {
			uniformIds = StringUtils.list2String(uniformIdList);
			counts = StringUtils.list2String(countList);
		}
		sendMail(cid, senderName, title, content, existTime, pickUpExistTime, uniformIds, counts);
	}

	/**
	 * 对玩家发私人邮件
	 * 
	 * @param cid
	 * @param senderName
	 * @param title
	 * @param content
	 * @param existTime
	 * @param pickUpExistTime
	 * @param uniformIDList
	 * @param uniformCountList
	 */
	private void sendMail(long cid, String senderName, String title, String content, int existTime, int pickUpExistTime,
			String uniformIDList, String uniformCountList) {
		if (RobotManager.getInstance().isRobot(cid)) {
			return;
		}
		PlayerMailBO bo = new PlayerMailBO();
		bo.setPid(cid);
		bo.setSenderName(senderName);
		bo.setTitle(title);
		bo.setContent(content);
		bo.setCreateTime(CommTime.nowSecond());
		bo.setExistTime(existTime);
		bo.setPickUpExistTime(pickUpExistTime);
		bo.setUniformIDList(uniformIDList);
		bo.setUniformCountList(uniformCountList);
		bo.insert();

		Player player = PlayerMgr.getInstance().getPlayer(cid);
		if (player == null) {
			return;
		}
		// db数据已经加载，可能已经加载了这个新的bo。so addMail要做去重判断
		if (player.isLoaded(MailFeature.class)) {
			player.getFeature(MailFeature.class).addMail(bo);
		}
		// 另外一种可能是 insert阻塞 尚未入库db数据加载漏掉了bo玩家模块自行判断是否有漏
		else {
			addCachedPrivateMail(cid, bo);
		}

		// 记录日志
		FlowLogger.mail(player.getPid(), player.getAccountID(), player.getVipLevel(), player.getLv(), // 玩家信息
				bo.getId(), title, uniformIDList, uniformCountList, senderName, "new");
	}

	/**
	 * 移除玩家邮件
	 * 
	 * @param cid
	 * @param mail
	 */
	public void delPrivateMail(long cid) {
		synchronized (this.offLineMailCached) {
			this.offLineMailCached.remove(cid);
		}
	}
}
