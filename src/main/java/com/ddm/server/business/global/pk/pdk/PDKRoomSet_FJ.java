package com.ddm.server.business.global.pk.pdk;

import com.ddm.common.proto.c2s.cclass.common.Victory;
import com.ddm.common.proto.c2s.cclass.pdk.PDK_define.PDK_WANFA;

import java.util.ArrayList;

/**
 * 跑得快一局游戏逻辑
 * @author zaf
 */

public  class PDKRoomSet_FJ extends PDKRoomSet{

	public ArrayList<Victory> roomDouble ;		//房间倍数
	
	@SuppressWarnings("rawtypes")
	public PDKRoomSet_FJ( PDKRoom room) {
		super(room);
		this.roomDouble 				= new ArrayList<Victory>();
	}
	
	/**
	 * @return m_RoomDouble
	 */
	@Override
	public int getRoomDouble(int pos) {
		return Math.max(1,  this.getNumByList(this.roomDouble, pos));
	}


	/**
	 * @param m_RoomDouble 要设置的 m_RoomDouble
	 */
	@Override
	public void addRoomDouble(int pos, int roomAddDouble) {
		if(!this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_ZHANDANFANBEI)){
			return;
		}
		if(this.room.isWanFaByType(PDK_WANFA.PDK_WANFA_MAXZHADAN)  ){
			if (m_AddRoomDoubleCount >= this.room.getConfigMgr().getMaxRoomAddDouble()) {
				return;
			} else {
				m_AddRoomDoubleCount++;
			}
		}
		this.addNumByList(this.roomDouble, pos, roomAddDouble);
	}
}
