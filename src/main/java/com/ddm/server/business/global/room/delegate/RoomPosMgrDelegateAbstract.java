package com.ddm.server.business.global.room.delegate;

import com.ddm.common.cenum.PaymentRoomCardType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseRoom_Pos;
import com.ddm.common.proto.c2s.cclass.Player.ShortPlayer;
import com.ddm.common.proto.c2s.cclass.RoomPlayerPos;
import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.PlayerMgr;
import com.ddm.server.business.player.Robot.RobotMgr;
import com.ddm.server.business.player.feature.PlayerRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * 房间内每个位置信息 管理器
 * 
 * @author zaf
 *
 */

public abstract class RoomPosMgrDelegateAbstract<T> {

	public RoomDelegateAbstract<?> room = null; // 父节点
	public ArrayList<RoomPosDelegateAbstract<?> > posList = new ArrayList<RoomPosDelegateAbstract<?> >(); // 0-3位置
	public int playerNum;

	private long LostConnectTime = 0;// 出手的时间
	private int InitTime = 100000;

	public RoomPosMgrDelegateAbstract(RoomDelegateAbstract<?> room) {
		this.room = room;
		this.playerNum = room.getPlayerNum();
//继承时自己实现
//		for (int i = 0; i < playerNum; i++) {
//			posList.add(new RoomPosDelegateAbstract(i, room));
//		}
		
	}

	/**
	 * 全部准备
	 * @param <T>
	 * 
	 * @return
	 */
	public  boolean isAllReady() {
		boolean ret = true;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null != pos) {
				if (!pos.isReady) {
					ret = false;
					break;
				}
			}
		}
		return ret;
	}

	/**
	 * 全部继续游戏
	 * 
	 * @return
	 */
	public boolean isAllContinue() {
		boolean ret = true;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (!pos.isGameReady() && pos.pid != 0) {
				ret = false;
				break;
			}
		}
		return ret;
	}

	/**
	 * 检查用户超时
	 */
	public void checkOverTime(int ServerTime) {
		if (ServerTime == 0) {
			return;
		}

		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null == pos)
				continue;
			if (pos.getLatelyOutCardTime() <= 0)
				continue;
			if (pos.isTrusteeship()) {
				continue;
			}
			if (pos.isRobot() && CommTime.nowMS() > pos.getLatelyOutCardTime() + RobotMgr.getInstance().getThinkTime()) {
				room.RobotDeal(pos.posID);
				continue;
			}
			if (CommTime.nowMS() > pos.getLatelyOutCardTime() + ServerTime) {
				pos.setLatelyOutCardTime(CommTime.nowMS());
				if (null != room) {
					// 启动定时器
					room.startTrusteeShipTime();
				}
				pos.setTrusteeship(true, false);
			}
		}
	}

	/**
	 * 设置所有用户的超时
	 */
	public void setAllLatelyOutCardTime() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null != pos)
				pos.setLatelyOutCardTime(CommTime.nowMS());
		}
	}

	/**
	 * 清空除自己的所有人状态
	 * 
	 * @param posID
	 */
	public void clearPosLatelyOutCardTime(RoomPosDelegateAbstract<?> roomPos) {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null != pos) {
				if (pos.posID == roomPos.posID) {
					pos.setLatelyOutCardTime(CommTime.nowMS());
					continue;
				}
				pos.clearLatelyOutCardTime();
			}

		}
	}

	/**
	 * 清空所有的房间解散
	 */
	public void clearAllDissolveRoom() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null != pos) {
				pos.setDissolveRoom(false);
			}
		}
	}

	/**
	 * 是否所有都离线
	 * 
	 * @return
	 */
	public boolean isAllLostConnect() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null == pos)
				continue;
			if (!pos.isLostConnect)
				return false;
		}

		LostConnectTime = CommTime.nowMS();
		return true;
	}

	/**
	 * 离线结束房间
	 * 
	 * @return
	 */
	public boolean LostConnectEndRoom() {
		if (LostConnectTime == 0)
			return false;
		if (!isAllLostConnect())
			return false;
		if (CommTime.nowMS() > LostConnectTime + InitTime)
			return true;
		return false;
	}

	/**
	 * 当所有人取消所有托管状态
	 */
	public boolean notAllTrusteeship() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (null != pos) {
				if (pos.isTrusteeship()) {
					return false;
				}
				if(pos.isRobot()){
					return false;
				}
			}
		}
		return true;
	}

	// 所有人设为初始状态
	public  void clearReady() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			pos.clearGameReady();
		}
	}

	public  RoomPosDelegateAbstract<?> getPos(int index) {
		RoomPosDelegateAbstract<?> posRet = null;
		for (int i = 0,size = this.posList.size();i<size;i++) {
			RoomPosDelegateAbstract<?> pos = this.posList.get(i);
			if (pos.posID == index) {
				posRet = pos;
				break;
			}
		}
		return posRet;
	}

	public  RoomPosDelegateAbstract<?> getPosByPid(long pid) {
		RoomPosDelegateAbstract<?> posRet = null;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (pos.pid == pid) {
				posRet = pos;
				break;
			}
		}
		return posRet;
	}

	/***
	 *  获取一个空位置
	 * @return
	 */
	public RoomPosDelegateAbstract<?> getEmptyPos() {
		RoomPosDelegateAbstract<?> posRet = null;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (pos.pid == 0) {
				posRet = pos;
				break;
			}
		}
		return posRet;
	}

	/**
	 * 剩余的空位
	 * 
	 * @return
	 */
	public int getEmptyPosSize() {
		int count = 0;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (pos.pid == 0) {
				count++;
			}
		}
		return count;
	}

	
	/**
	 * 房间没人
	 * 
	 * @return
	 */
	public boolean isEmpty() {
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> pos = posList.get(i);
			if (pos.pid != 0) {
				return false;
			}
		}
		return true;
	}

	public ArrayList<Long> getAllPlayer() {
		ArrayList<Long> ret = new ArrayList<Long>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if (pos.pid > 0)
				ret.add(pos.pid);
		}
		return ret;
	}
	
	
	/**
	 * 排除所有机器人
	 * @return
	 */
	public ArrayList<Long> getAllPlayerGold() {
		ArrayList<Long> ret = new ArrayList<Long>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if (pos.pid > 700000000000000L)
				ret.add(pos.pid);
		}
		return ret;
	}
	

	/**
	 * 清除玩家身上的房间状态
	 * @param allPlayer
	 */
	public void onClose(List<Long> allPlayer) {
		Player player = null;
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			player = PlayerMgr.getInstance().getPlayer(pos.pid);
			if (null == player)
				continue;
			player.getFeature(PlayerRoom.class).setPlayerIds(allPlayer);
			player.getFeature(PlayerRoom.class).onExitRoom(this.room.getRoomID(), player);
			if (PrizeType.RoomCard.equals(this.room.getPrizeType()) && this.room.getCurSetID() > 1) {
				// 如果 消耗类型是房卡，并且玩过一局以上，就可以验证标记为 试玩用户
				player.tryToPlayUsers();
			}
			pos.setTrusteeship(false, false);
			pos.clearLatelyOutCardTime();
		}
	}

	public List<BaseRoom_Pos> getNotify_PosList() {
		List<BaseRoom_Pos> ret = new ArrayList<>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			BaseRoom_Pos tmPos = pos.getNotify_PosInfo();
			ret.add(tmPos);
		}
		return ret;
	}

	public List<RoomPlayerPos> getRoomPlayerPosList() {
		List<RoomPlayerPos> ret = new ArrayList<>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			RoomPlayerPos rPlayerPos = pos.roomPlayerPos();
			if (null != rPlayerPos)
				ret.add(rPlayerPos);
		}
		return ret;
	}
	
	public List<ShortPlayer> getShortPlayerList () {
		List<ShortPlayer> ret = new ArrayList<>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			ShortPlayer rPlayerPos = pos.getShortPlayer();
			if (null != rPlayerPos)
				ret.add(rPlayerPos);
		}
		return ret;
	}	
	
	/**
	 * 获取大赢家pid
	 * **/
	public ArrayList<Long> getWinnerPid(){
		Victory vic = new Victory(-1, -1);
		ArrayList<Long> winList = new ArrayList<Long>();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			if(pos.pid <= 0) continue;
			if (vic.getPos() == -1) {
				vic.setPos(pos.posID);
				vic.setNum(pos.point);
			} else if(pos.point > vic.getNum()){
				vic.setPos(pos.posID);
				vic.setNum(pos.point);
				winList.clear();
			}else if(pos.point == vic.getNum()){
				winList.add(pos.pid);
			}
		}
		long pid = this.getPos(vic.getPos()).pid;
		if(pid > 0 && !winList.contains(pid)) winList.add(pid);
		return winList;
	}
	
	/**
	 * 大赢家付
	 * **/
	public void onWinnerPay(boolean isAllGiveBack){
		if(room.getPaymentRoomCardType() != PaymentRoomCardType.PaymentRoomCardType_WinnerPay.value()) return;
		if(room.getHistorySet() <= 0) return;
		ArrayList<Long> winList = this.getWinnerPid();
		for (RoomPosDelegateAbstract<?> pos : this.posList) {
			Player player = PlayerMgr.getInstance().getPlayer(pos.pid);
			if (0 == pos.pid)
				continue;
//			if(!isAllGiveBack && winList.contains(pos.pid)) continue;
			
			if (null != player) {			
				if (!isAllGiveBack && winList.contains(pos.pid)) {
					player.getFeature(PlayerRoom.class).giveBack(room.getRoomConfigure(), winList.size());
				} else {
					player.getFeature(PlayerRoom.class).giveBack(room.getRoomConfigure());
				}
			}
		}
	}
	
	//玩的人数一般同意就解散
	public boolean isAllAgreeEx(int playingCount) {
		int agreeCnt = 0;
		boolean agreeDissolve = false;
		for (int i = 0; i < playerNum; i++) {
			RoomPosDelegateAbstract<?> roomPosDelegateAbstract = this.getPos(i);
			if(!roomPosDelegateAbstract.isPlayTheGame()) continue;
			if (this.room.getDissolveRoom().getPosAgreeList().get(i) == 1)
				agreeCnt += 1;
		}
		if (playingCount > 2 && agreeCnt >=  Math.ceil((playingCount + 1)/2.0))
			agreeDissolve = true;
		else
			agreeDissolve = agreeCnt >= playingCount;
		return agreeDissolve;
	}
}
