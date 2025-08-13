package com.ddm.server.business.global.notice;

import com.ddm.common.proto.c2s.cclass.NoticeInfo;
import com.ddm.common.server.common.utils.Maps;

import java.util.Map;

/**
 * 公告列表
 * 
 * @author liyan
 *
 */
public class Notice {

	public long id;// 公告ID
	public String mainTitle;// 公告主标题
	public String title;// 公告副标题
	public String content;// 公告内容
	public int clientType;// 公告类型
	public long beginTime;// 公告开始时间
	public long endTime;// 公告结束时间
	public int interval;// 公告发布次数
	public long lastSendTime;// 公告当前显示时间

	// 所有公告<pid,Notice>
	public final Map<Long, Notice> allNoticeMap = Maps.newConcurrentMap();

	public long getId() {
		return id;
	}

	public void setId(long l) {
		this.id = l;
	}

	public String getMainTitle() {
		return this.mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		this.mainTitle = mainTitle;
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public int getClientType() {
		return clientType;
	}

	public void setClientType(int clientType) {
		this.clientType = clientType;
	}

	public long getBeginTime() {
		return beginTime;
	}

	public void setBeginTime(long beginTime) {
		this.beginTime = beginTime;
	}

	public long getEndTime() {
		return endTime;
	}

	public void setEndTime(long endTime) {
		this.endTime = endTime;
	}

	public int getInterval() {
		return interval;
	}

	public void setInterval(int interval) {
		this.interval = interval;
	}

	public long getLastSendTime() {
		return lastSendTime;
	}

	public void setLastSendTime(long lastSendTime) {
		this.lastSendTime = lastSendTime;
	}

	public NoticeInfo getNoticeInfo() {
		NoticeInfo info = new NoticeInfo();
		info.id = this.id;
		info.mainTitle = this.mainTitle;
		info.title = this.title;
		info.content = this.content;
		info.clientType = this.clientType;
		info.beginTime = this.beginTime;
		info.endTime = this.endTime;

		return info;
	}
}
