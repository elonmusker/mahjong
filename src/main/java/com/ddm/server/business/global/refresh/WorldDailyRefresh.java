/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.global.refresh;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.mgr.daily.BaseDailyRefreshEvent;
import com.ddm.common.server.common.mgr.daily.IDailyRefreshRef;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.GM.MaintainServerMgr;
import com.ddm.server.business.global.eMail.EMailMgr;
import com.ddm.server.business.global.rank.RankMgr;
import com.ddm.server.business.global.room.RoomRecordMgr;
import com.ddm.server.business.global.room.base.PlayBackMgr;
import com.ddm.server.core.database.game.bo.PlayerPlayBackBO;

import java.util.List;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class WorldDailyRefresh extends BaseDailyRefreshEvent {

    public WorldDailyRefresh(IDailyRefreshRef ref, WorldDailyRefreshContainer container) {
        super(ref, container);
    }

    @Override
    public void doEvent(int times) {
        switch (ref.getEventTypes()) {
        case Day_h0:
        	EMailMgr.getInstance().refreshEMail();
        	CommLogD.error("保存数据 Day_h0"+CommTime.nowSecond());
            break;
        case Day_h4:
        	//保存排行榜数据
        	RankMgr.getInstance().saveAllRankRecordBO();
        	CommLogD.error("保存数据 Day_h4"+CommTime.nowSecond());
            break;
        case Day_h7:
        	MaintainServerMgr.getInstance().checkRestartServerTime();
        	CommLogD.error("保存数据 Day_h7"+CommTime.nowSecond());
        	break;
        case Day_h8:
        	MaintainServerMgr.getInstance().completeServer();
        	//每天8点删除超过1个月的数据
        	RoomRecordMgr.getInstance().delMonth();
        	CommLogD.error("保存数据 Day_h8"+CommTime.nowSecond());
            break;
        case Day_h9:
            break;
        case Day_h12:
            break;
        case Day_h13:
            break;
        case Day_h16:
            break;
        case Day_h18:
            break;
        case Day_h19:
            break;
        case Day_h20:
            break;
        case Day_h21:
            break;
        case Day_h22:
            break;
        case Week_d1h0:
        	//清除重置排行榜
        	RankMgr.getInstance().cleanAllMap();
        	CommLogD.error("清除重置排行榜");
            break;
        case Week_d1h4:
            break;
        case Every_ms5:
        	break;
        case Every_m5:
        	//检查维护时间是否完毕
        	MaintainServerMgr.getInstance().checkCompleteServer();
            break;
        case Every_m15:
            break;
        case Every_m30:
            break;
        case Every_h1:
        	try {
            	int nowDayTime = CommTime.nowSecond() - CommTime.DaySec;
            	int count = BM.getBM(PlayerPlayBackBO.class).CountEndTime(nowDayTime);
            	if (count <= 0)
            		break;
            	asyncfindAll(nowDayTime);
            	System.out.println("=============  24小时后的回放记录 ======================");
			} catch (Exception e) {
				CommLogD.error("清除24小时后的回放记录，出现错误! {}",e.getMessage());
			}

            break;
        default:
            break;
        }
    }
    
    /**
     * 异步查询
     * @param nowDayTime
     */
    public void asyncfindAll(int nowDayTime) {
    	BM.getBM(PlayerPlayBackBO.class).findAll("endTime", nowDayTime,false,new AsyncCallBackTaskBase<List<PlayerPlayBackBO>>() {
			
    		@Override
			public void runError() {
				CommLogD.error("查询24小时后的回放记录，出现错误! nowDayTime : {} ",nowDayTime);
			}
			
			@Override
			public void runSuc(List<PlayerPlayBackBO> arg0) {
				if (arg0 == null)
					return;
				for (int i = 0,size = arg0.size();i<size;i++) {
					//收回回放码的Key
					PlayBackMgr.getInstance().giveBackKey(arg0.get(i).getPlayBackCode());
				}
				//异步删除
				asyncDelete(nowDayTime);
			}
		});
    }
    
    /**
     * 异步删除
     * @param nowDayTime
     */
    public void asyncDelete(int nowDayTime) {
		BM.getBM(PlayerPlayBackBO.class).delSmallThanAll("endTime", nowDayTime,new AsyncCallBackTaskBase<Integer>() {
			@Override
			public void runError() {
				CommLogD.error("清除24小时后的回放记录，出现错误! nowDayTime : {} ",nowDayTime);
			}
			@Override
			public void runSuc(Integer arg0) {
				CommLogD.info("清除成功24小时后的回放记录，记录数 ：Integer : {} ",arg0);

			}
		});
    }
    
}
