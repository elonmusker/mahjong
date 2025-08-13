package com.ddm.server.business.global.family;

import BaseThread.BaseMutexInstance;
import BaseThread.BaseMutexObject;
import com.ddm.common.proto.c2s.cclass.Family_MessageInfo;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.core.database.game.bo.FamilyMessageBO;

import java.util.ArrayList;
import java.util.List;

public class FamilyMessage {

	// 玩家留言信息 messageInfo
	public final List<Family_MessageInfo> allMessageInfoList = new ArrayList<>();
	// 文本留言的玩家ID列表
	public final List<Long> messagePidList = new ArrayList<>();

	public long familyID = 0;

	// 锁标志
	private final BaseMutexObject _lock = new BaseMutexObject();
	final protected BaseMutexInstance m_mutexIns = new BaseMutexInstance();
	// 用户行为锁

	public void lockIns() {
		m_mutexIns.lock();
	}

	public void unlockIns() {
		m_mutexIns.unlock();
	}

	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	// 创建工会消息结构体
	public FamilyMessage(long familyID) {
		this.familyID = familyID;

		List<FamilyMessageBO> allFamilyMessages = BM.getBM(FamilyMessageBO.class).findAll("familyID", this.familyID);
		for (FamilyMessageBO bo : allFamilyMessages) {
			this.addPlayerContent(bo);
		}

		// this.output();

	}

	// 判断玩家是否已经文本留言过了
	public boolean isPlayerHaveMsg(long playerID) {

		if (this.messagePidList.contains(playerID)) {
			return true;
		}

		return false;
	}

	// 获取工会所有消息列表
	public List<Family_MessageInfo> getAllMessageInfoList() {
		return this.allMessageInfoList;
	}

	// 增加留言
	public void addNewMessage(long pid, int likeID, String content) {

		Player player = PlayerMgr.getInstance().getPlayer(pid);
		if (player == null) {
			CommLogD.error("addNewMessage not find pid:{}", pid);
			return;
		}

		FamilyMessageBO newBO = new FamilyMessageBO();
		newBO.setFamilyID(this.familyID);
		newBO.setPid(pid);
		newBO.setLikeID(likeID);
		newBO.setContent(content);

		boolean suc = false;
		lock();
		do {
			try {
				suc = newBO.insert_sync();

				if (suc) {
					this.addPlayerContent(newBO);
				} else {
					CommLogD.error("addNewMessage({},{}) 创建失败", pid, likeID);
				}

			} catch (Exception e) {
				CommLogD.error("addNewMessage({}) 插入失败", newBO.getFamilyID(), e);
			}
		} while (false);

		unlock();
	}

	// 增加玩家留言信息列表
	public void addPlayerContent(FamilyMessageBO newBO) {
		Family_MessageInfo messageInfo = new Family_MessageInfo();

		long pid = newBO.getPid();
		long keyID = newBO.getId();

		Player player = PlayerMgr.getInstance().getPlayer(pid);
		if (player == null) {
			CommLogD.error("addPlayerContent not find pid:{}", pid);
			return;
		}

		messageInfo.keyID = keyID;
		messageInfo.pid = pid;
		messageInfo.name = player.getName();
		messageInfo.headImageUrl = player.getPlayerBO().getHeadImageUrl();

		String content = newBO.getContent();
		messageInfo.likeID = newBO.getLikeID();
		messageInfo.content = content;

		this.allMessageInfoList.add(messageInfo);

		// 如果是玩家手动留言
		if (content.length() > 0) {
			this.messagePidList.add(pid);
		}

		// this.output();
	}

	public void delAllMessage() {
		lock();
		do {
			try {
				BM.getBM(FamilyMessageBO.class).delAll("familyID", this.familyID);
				this.messagePidList.clear();
				this.allMessageInfoList.clear();

			} catch (Exception e) {
				CommLogD.error("delAllMessage 清除失败", e);
			}
		} while (false);

		unlock();
	}

	public String output() {
		StringBuilder sBuilder = new StringBuilder();

		sBuilder.append(String.format("\n%10s %10s %10s\n", "pid", "likeID", "content"));

		int count = this.allMessageInfoList.size();

		for (int index = 0; index < count; index++) {
			Family_MessageInfo messageInfo = this.allMessageInfoList.get(index);
			sBuilder.append(
					String.format("%10s %10s %10s\n", messageInfo.pid, messageInfo.likeID, messageInfo.content));
		}
		String outPutString = sBuilder.toString();
		CommLogD.info(outPutString);
		return outPutString;
	}
}
