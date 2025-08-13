package com.ddm.server.business.global.room.delegate;

import com.ddm.common.proto.c2s.cclass.BaseSendMsg;
import com.ddm.common.proto.c2s.cclass.PlayBackData;

import java.util.List;

public interface RoomPlayBack {
	/**
	 * 添加回放记录
	 * @param playBackData
	 */
	public void addPlayBack (PlayBackData playBackData);
	
	/**
	 * 获取回放码
	 * @return
	 */
	public int playBackCode();
	
	/**
	 * 
	 * @param msg
	 * @param setPosCard
	 */
	public <T> void playBack2All(BaseSendMsg msg);
	
	/**
	 * 
	 * @param pos
	 * @param msg
	 * @param setPosCard
	 */
	public <T> void playBack2Pos(int pos, BaseSendMsg msg,List<T> setPosCard);
}
