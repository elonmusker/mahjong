/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.server.business.player.feature.features;

import com.ddm.common.cenum.ShareDefine;
import com.ddm.common.proto.c2s.iclass.SPlayerHeartBeat;
import com.ddm.common.proto.c2s.iclass.SPlayer_OnlineTime;
import com.ddm.common.server.common.mgr.daily.BaseDailyRefreshEvent;
import com.ddm.common.server.common.mgr.daily.IDailyRefreshRef;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.player.Player;
import com.ddm.server.business.player.feature.PlayerRedBag;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class PlayerDailyRefresh extends BaseDailyRefreshEvent {

	public static abstract class IPlayerDailyRefresh {
		public abstract void doEvent(Player player, IDailyRefreshRef ref, int times);
	}

	public PlayerDailyRefresh(IDailyRefreshRef ref, DailyRefreshFeature container) {
		super(ref, container);
	}

	@Override
	public void doEvent(int times) {
		DailyRefreshFeature containerP = (DailyRefreshFeature) dailyRefresh;
		Player player = containerP.getPlayer();
		player.lockIns();

		switch (ref.getEventTypes()) {
		case Day_h0:
			// 商店刷新

			break;
		case Day_h4:
			break;
		case Day_h8:
			break;
		case Day_h12:
			break;
		case Day_h14:
			break;
		case Day_h18:
			break;
		case Day_h20:
			break;
		case Day_h21:
			break;
		case Day_h22:
			break;
		case Every_ms5:
			if (player.getLastTime() != 0 ) {
				if (CommTime.nowMS() - player.getLastTime() > ShareDefine.MAXHEARBEATINTERVAL) {
					player.loseSession();
				} else {
					SPlayerHeartBeat heart = new SPlayerHeartBeat();
					heart.strBeatMessage = "heart beat normal.";
					heart.bBeatFlag = true;
					heart.lBeatTime = CommTime.nowMS();
					player.pushProto(heart.getOpName(), heart);
				}
			} else if(player.getLastTime() == 0) {
				SPlayerHeartBeat heart = new SPlayerHeartBeat();
				heart.strBeatMessage = "heart beat normal.";
				heart.bBeatFlag = true;
				heart.lBeatTime = CommTime.nowMS();
				player.pushProto(heart.getOpName(), heart);
				
				player.setLastTime(heart.lBeatTime);
			}
			break;
		case Every_m5:
			break;
		case Every_h1:
			player.addHourTime();
			if (player.getHourTime() == 3) {
				player.pushProto(SPlayer_OnlineTime.make(3));
			} else if (player.getHourTime() == 8) {
				player.pushProto(SPlayer_OnlineTime.make(8));
			}
			player.getFeature(PlayerRedBag.class).checkOvertimeRedBag();
			break;
		case Every_h2:
			
			break;
		case Every_h3:
			break;
		case Every_h4:
			break;
		case Every_h8:
			break;
		case Week_d1h4:
			break;
		case Week_d1h0:
			break;
		default:
			break;
		}
		player.unlockIns();
	}
	
	
}
