package com.ddm.server.business.player.feature;

import BaseThread.BaseMutexObject;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.common.server.common.utils.StringUtils;
import com.ddm.common.server.http.client.HttpAsyncTimeoutClient;
import com.ddm.common.server.http.client.IResponseHandler;
import com.ddm.server.business.player.Player;
import com.ddm.server.core.database.game.bo.RedBagRecordBO;
import com.ddm.server.core.network.http.proto.RedBag_Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 玩家红包
 * @author Huaxing
 *
 */
public class PlayerRedBag extends Feature{
	private List<RedBagRecordBO>  redBagList = new ArrayList<>();
	private final BaseMutexObject _lock = new BaseMutexObject();
	public PlayerRedBag(Player player) {
		super(player);
	}
	@Override
	public void loadDB() {
		this.redBagList = BM.getBM(RedBagRecordBO.class).findSmallAll("pid", this.player.getId(),"state",2);
	}
	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	
	
	/**
	 * 获取微信红包记录分类
	 * 0：未领取，1：超时领取，2：已领取
	 * @param groupId
	 * @return
	 */
	public List<RedBagRecordBO> getGroupingBy(Integer groupId) {
		// 如果玩家身上没有红包记录或小于等于0，返回null
		if (this.redBagList == null || this.redBagList.size() <= 0)
			return null;
		Map<Integer, List<RedBagRecordBO>> collect = this.redBagList.stream().collect(Collectors.groupingBy(RedBagRecordBO::getState));
		// 如果没有分组记录或小于等于0，返回null
		if (null == collect || collect.size() <= 0)
			return null;
		return collect.get(groupId);	
	}
	
	/**
	 * 检查超时用户
	 */
	public void checkOvertimeRedBag () {
		List<RedBagRecordBO> redBagList = getGroupingBy(1);
		// 查询出所有分组超时列表
		if (null == redBagList || redBagList.size() <= 0) {
			return;
		}
		// 遍历出红包超时列表
		for (RedBagRecordBO rBo:redBagList) {
			// 检查 超时的红包和状态超时状态
			if (CommTime.hourTimeDifference(rBo.getupdate_time()) >24 && rBo.getState() == 1) {
				// 
				this.httpClient(rBo,rBo.getorder_number());				
			}
		}
	}
	
	public void httpClient (RedBagRecordBO rBo,long orderNumber) {
		// 微信订单号确认URl
		if (!StringUtils.isNotStrNull(Config.wxOrderNumberURL())) {
			CommLogD.error("game_conf not wxOrderNumberURL");
			return;
		}
    	HttpAsyncTimeoutClient.startHttpGet(Config.wxOrderNumberURL()+orderNumber,500,1500, new IResponseHandler() {
			@Override
			public void failed(Exception exception) {				
				return;
			}
			@Override
			public void compeleted(String response) {
				// 检查返回是否为null
				if (!StringUtils.isNotStrNull(response))
					return;
				// 检查长度是否 >=50
				if (response.length() >=50)
					return;
				// 将 json 转 实体
				RedBag_Result redBag = RedBag_Result.fromJson(response);
				if (null == redBag)
					return;
				// 是否已经确认-领取
				if (redBag.getCode() == 200) {
					rBo.setState(2);
				} else {
					// 未领取
					rBo.setState(0);
				}
				rBo.setupdate_time(CommTime.nowSecond());
				rBo.saveAll_sync();
				return;
			}
		});
	}
	
	
	/**
	 * 新增红包记录
	 * @param rBo
	 */
	public void addPlayerRedBag(RedBagRecordBO rBo) {
		if (null != rBo) {
			lock();
			this.redBagList.add(rBo);
			unlock();
		}
	}
	
}
