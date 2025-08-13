package com.ddm.server.business.global.mjbase;

import com.ddm.common.cenum.CEnum.CreateType;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.CEnum.TrusteeshipState;
import com.ddm.common.cenum.ItemFlow;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.server.business.global.room.delegate.RoomPosMgrDelegateAbstract;

import java.util.List;

public interface MJRoom {
	public boolean isPublic();

	/**
	 * 可选玩法
	 * @param m
	 * @return
	 */
	public <E> boolean RoomCfg (E m); 
	
	/**
	 * 玩法
	 * @return
	 */
	public int getWanfa();
	
	/**
	 * 人数
	 * @return
	 */
	public int getPlayerNum();
	
	/**
	 * 游戏类型
	 * @return
	 */
	public GameType getGameType();
	
	/**
	 * 创建类型
	 * @return
	 */
	public ItemFlow getItemFlow();
	
	/**
	 * 局数
	 * @return
	 */
	public int getCount();
	
	/**
	 * 房间ID
	 * @return
	 */
	public long getRoomID();
	
	/**
	 * 设置当前局数
	 * @param curSetID
	 */
	public void SetcurSetID (int curSetID);
	
	public int getCurSetID();
	
	public RoomPosMgrDelegateAbstract<?> getPosMgr();
	
	public void notify2All(BaseSendMsg msg);
	
	public void notify2Pos(int pos, BaseSendMsg msg);
	
	public void setTrusteeshipState(TrusteeshipState trusteeshipState);
	/**
	 * 房间key
	 */
	public String getRoomKey();
	/**
	 * 消费类型
	 * @return
	 */
	public PrizeType getPrizeType();
	
	public List<List<Integer>> getForceCardTypeList(); // 强制庄家发牌

	public int getBaseMark();

	/**
	 * 获取连庄次数
	 * @return
	 */
	public int getEvenDpos();

	/**
	 * 设置连庄次数
	 * @param evenDpos
	 */
	public void setEvenDpos(int evenDpos);
	
	public int getXiPaiSize();
	
	public void cleanXiPai();
	
	public void godCardMsg(String msg,long pid);
	
	/**
	 * 获取创建类型
	 * @return
	 */
	public CreateType getCreateType ();
}
