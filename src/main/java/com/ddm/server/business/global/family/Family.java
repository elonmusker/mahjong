package com.ddm.server.business.global.family;

import BaseThread.BaseMutexInstance;
import BaseThread.BaseMutexObject;
import com.ddm.common.proto.c2s.cclass.Family_MessageInfo;
import com.ddm.common.proto.c2s.iclass.S2117_InitFamily;
import com.ddm.common.proto.c2s.iclass.S2120_FamilyNewBest;
import com.ddm.common.proto.c2s.iclass.S2121_InitFamilyContent;
import com.ddm.common.proto.c2s.iclass.SFamily_Yesterday;
import com.ddm.common.server.cache.EhcacheUtil;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.FamilyBO;

import java.util.List;

public class Family {
	public static final long DefaultFamilyID = 10001L;
	final protected BaseMutexObject m_mutex = new BaseMutexObject();
	final protected BaseMutexInstance m_mutexIns = new BaseMutexInstance();
	// 用户行为锁

	public void lockIns() {
		m_mutexIns.lock();
	}

	public void unlockIns() {
		m_mutexIns.unlock();
	}

	public void lock() {
		m_mutex.lock();
	}

	public void unlock() {
		m_mutex.unlock();
	}

	private final FamilyBO familyBO;
	private final FamilyMessage familyMessage;
	// private final BestLuckBO bestLuckBO;

	public Family(FamilyBO familyBO) {
		this.familyBO = familyBO;
		this.familyMessage = new FamilyMessage(familyBO.getFamilyID());
		m_mutex.reduceMutexLevel(2);
	}

	public FamilyBO getFamilyBO() {
		return this.familyBO;
	}

	public FamilyMessage getFamilyMessage() {
		return this.familyMessage;
	}

	// --------------------触发接口----------------
//
//	// 天变化
//	public boolean onDayRefresh() {
//
//		this.lock();
//
//		boolean isRefresh = false;
//
//		long yDayPid = this.familyBO.getYDayPid();
//
//		// 如果存在昨日最佳,则清除数据
//		if (yDayPid > 0) {
//			isRefresh = true;
//
//			this.familyBO.setYDayPid(0);
//			this.familyBO.setYDayHuType(0);
//			this.familyBO.setYDayPoint(0);
//			this.familyBO.setYDayZhongMa(0);
//			this.familyBO.setYDayShouCardAll(0);
//			this.familyBO.setYDayHuCard(0);
//			this.familyBO.setYDayPublicCardListString("");
//
//		}
//
//		long pid = this.familyBO.getPid();
//
//		// 如果今日有最佳玩家
//		if (pid > 0) {
//
//			int huType = this.familyBO.getHuType();
//			int point = this.familyBO.getPoint();
//			int zhongMa = this.familyBO.getZhongMa();
//			List<Integer> shouCard = this.familyBO.getShouCardAll();
//			int huCard = this.familyBO.getHuCard();
//			String publicCardListString = this.familyBO.getPublicCardListString();
//
//			// 记录历史最高
//			this.familyBO.setYDayPid(pid);
//			this.familyBO.setYDayHuType(huType);
//			this.familyBO.setYDayPoint(point);
//			this.familyBO.setYDayZhongMa(zhongMa);
//
//			int cardCount = shouCard.size();
//			for (int index = 0; index < cardCount; index++) {
//				this.familyBO.setYDayShouCard(index, shouCard.get(index));
//			}
//			this.familyBO.setYDayHuCard(huCard);
//			this.familyBO.setYDayPublicCardListString(publicCardListString);
//
//			// 清除历史最高
//			this.familyBO.setPid(0);
//			this.familyBO.setHuType(0);
//			this.familyBO.setPoint(0);
//			this.familyBO.setZhongMa(0);
//			this.familyBO.setShouCardAll(0);
//			this.familyBO.setHuCard(0);
//			this.familyBO.setPublicCardListString("");
//
//			isRefresh = true;
//		}
//
//		// 保存数据
//		this.familyBO.saveAll();
//
//		this.unlock();
//
//		if (isRefresh) {
//			// 更新后清除所有消息
//			this.familyMessage.delAllMessage();
//		}
//
//		return isRefresh;
//	}


	/**
	 * 昨天最佳
	 * 
	 * @return
	 */
	public boolean onYesterdayRefresh() {
		Object bObject = EhcacheUtil.getInstance().getValue("Yesterday");
		if (null != bObject) {
			EhcacheUtil.getInstance().remove("Yesterday");
		}
		return true;

	}



	// 修改工会名称
	public void onChangeName(String name) {
		this.lock();
		this.familyBO.saveName(name);
		this.unlock();
	}

	// 修改工会会长ID
	public void onChangeOwnerPid(long newOwnerID) {
		this.lock();
		this.familyBO.saveOwnerPid(newOwnerID);
		this.unlock();
	}

	// 增加工会副会长
	public boolean onAddVicePid(long newViceID) {
		this.lock();

		List<Long> vicePidList = this.familyBO.getVicePidListAll();
		int count = vicePidList.size();
		boolean isFind = false;
		for (int index = 0; index < count; index++) {
			long oldPlayerID = vicePidList.get(index);
			// 找到一个空位置

			if (oldPlayerID == 0) {
				this.familyBO.saveVicePidList(index, newViceID);
				isFind = true;
				break;
			}
		}

		this.unlock();

		return isFind;
	}

	// 删除工会副会长
	public boolean onDelVicePid(long newViceID) {

		List<Long> vicePidList = this.familyBO.getVicePidListAll();
		int index = vicePidList.indexOf(newViceID);
		if (index < 0) {
			return false;
		}

		this.lock();
		// 清除工会副会长
		this.familyBO.saveVicePidList(index, 0);

		this.unlock();

		return true;
	}

	// --------------------封包数据接口------------------------

	// 获取工会完整信息
	public S2117_InitFamily getFamilyInfo() {

		S2117_InitFamily ret = new S2117_InitFamily();

		ret.familyID = this.familyBO.getFamilyID();
		ret.createTime = this.familyBO.getCreateTime();
		ret.name = this.familyBO.getName();
		ret.ownerPid = this.familyBO.getOwnerPid();
		ret.vicePidList = this.familyBO.getVicePidListAll();

		Object object = EhcacheUtil.getInstance().getValue("Yesterday");
		if (object != null) {
			SFamily_Yesterday sYesterday = (SFamily_Yesterday) object;
			ret.sYesterday = sYesterday.familyYesterdays;
		} 

		return ret;
	}

	// 获取通知客户端消息列表
	public S2121_InitFamilyContent getFamilyMessageInfo() {

		long familyID = this.familyBO.getFamilyID();
		List<Family_MessageInfo> messageInfoList = this.familyMessage.getAllMessageInfoList();

		S2121_InitFamilyContent ret = S2121_InitFamilyContent.make(familyID, messageInfoList);

		return ret;
	}

	// 获取工会最新最佳牌型玩家
	public S2120_FamilyNewBest getFamilyNewBest() {
		S2120_FamilyNewBest ret = new S2120_FamilyNewBest();

		long yDayPid = this.familyBO.getYDayPid();

		String yDayPidName = "";
		String yDayHeadImageUrl = "";

		if (yDayPid == 0) {
			CommLogD.error("getFamilyNewBest not find pid");
			return null;
		}

		Player yDayPlayer = PlayerMgr.getInstance().getPlayer(yDayPid);
		if (yDayPlayer == null) {
			CommLogD.error("getFamilyNewBest not find:{}", yDayPid);
			return null;
		}
		yDayPidName = yDayPlayer.getName();
		yDayHeadImageUrl = yDayPlayer.getPlayerBO().getHeadImageUrl();

		ret.familyID = this.familyBO.getFamilyID();
		ret.yDayPid = yDayPid;
		ret.yDayPidName = yDayPidName;
		ret.yDayHeadImageUrl = yDayHeadImageUrl;

		ret.yDayHuType = this.familyBO.getYDayHuType();
		ret.yDayPoint = this.familyBO.getYDayPoint();
		ret.yDayZhongMa = this.familyBO.getYDayZhongMa();
		ret.yDayShouCard = this.familyBO.getYDayShouCardAll();
		ret.yDayHuCard = this.familyBO.getYDayHuCard();
		ret.yDayPublicCardListString = this.familyBO.getYDayPublicCardListString();

		return ret;
	}

}
