package com.ddm.server.business.global.notice;

import com.ddm.common.proto.c2s.cclass.NoticeInfo;
import com.ddm.common.proto.c2s.iclass.S2226_InitNotice;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.Lists;
import com.ddm.common.server.common.zledb.ZleBM;
import com.ddm.server.core.database.zle.bo.NoticeBO;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 公告管理
 * @author liyan
 *
 */
public class NoticeMgr {

	private static NoticeMgr instance = new NoticeMgr();

	public static NoticeMgr getInstance() {
		return instance;
	}

	// 公告列表
	public LinkedList<Notice> NoticeList = Lists.newLinkedList();

	public void init() {
		// 下载公告
		try {
			List<NoticeBO> allPlayers = ZleBM.getBM(NoticeBO.class).findAll();
			if (null == allPlayers)
				return;
			for (NoticeBO bo : allPlayers) {
				Notice notice = new Notice();
				notice.setId(bo.getId());
				notice.setMainTitle(bo.getMainTitle());
				notice.setTitle(bo.getTitle());
				notice.setContent(bo.getContent());
				notice.setBeginTime(bo.getBeginTime());
				notice.setEndTime(bo.getEndTime());
				notice.setClientType(bo.getClientType());
				// 添加缓存
				NoticeList.add(notice);
			}

		} catch (Exception e) {
			CommLogD.error("downMarqueeFromPHP发生错误:" + e.toString());
		}
	}

	/**
	 * GM后台添加跑马灯公告信息
	 * 
	 * @param id
	 * @param content
	 * @param beginTime
	 * @param endTime
	 * @param interval
	 * @param clientType
	 * @return
	 */
	public String gmAddMarqueeNotice(int id, String content, int beginTime, int endTime, int interval, int clientType) {
		Notice bo = new Notice();
		bo.setId(id);
		bo.setContent(content);
		bo.setBeginTime(beginTime);
		bo.setEndTime(endTime);
		bo.setInterval(interval);
		bo.setClientType(clientType);
		synchronized (this) {
			this.NoticeList.add(bo);
		}
		return "添加成功";
	}


	public S2226_InitNotice getNoticeInfoList() {
		List<NoticeInfo> noticeInfoList = new ArrayList<>();
		for (Notice notice : this.NoticeList) {
			noticeInfoList.add(notice.getNoticeInfo());
		}
		return S2226_InitNotice.make(noticeInfoList);
	}
}
