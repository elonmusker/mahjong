package com.ddm.server.core.database.zle.bo;

import com.ddm.common.server.common.zledb.ZleBaseBO;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏公告列表
 * 
 * @param id
 *            公告ID
 * @param clientType
 *            公告类型
 * @param interval
 *            公告次数
 * @param beginTime
 *            公告发布时间
 * @param endTime
 *            公告结束时间
 * @param lastSendTime
 *            公告发送时间
 * @param mainTitle
 *            公告主标题
 * @param title
 *            公告副标题
 * @param content
 *            公告内容
 * 
 * @author liyan
 *
 */
public class NoticeBO extends ZleBaseBO {

	private long id;//公告ID
	private int clientType;//公告类型
	private int interval;//公告次数
	private long beginTime;//开始时间毫秒
	private long endTime;//结束时间毫秒
	private long lastSendTime;//最后活动时间毫秒
	private String mainTitle;//公告主标题
	private String title;//公告标题
	private String content;//公告内容

	public NoticeBO() {
		id = 0L;
		clientType = 0;
		interval = 0;
		beginTime = 0L;
		endTime = 0L;
		lastSendTime = 0L;
		mainTitle = "";
		title = "";
		content = "";
	}

	public NoticeBO(ResultSet rs) throws Exception {
		id = rs.getInt(1);
		clientType = rs.getInt(2);
		interval = rs.getInt(3);
		beginTime = rs.getInt(4);
		endTime = rs.getInt(5);
		lastSendTime = rs.getInt(6);
		mainTitle = rs.getString(7);
		title = rs.getString(8);
		content = rs.getString(9);
	}

	@Override
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
		list.add(new NoticeBO(rs));
	}

	@Override
	public long getAsynTaskTag() {
		return getId();
	}

	@Override
	public String getItemsName() {
		return "`id`, `clientType`, `interval`, `beginTime`, `endTime`, `lastSendTime`, `mainTitle`, `title`, `content`";
	}

	@Override
	public String getTableName() {
		return "`noticeinfo`";
	}

	@Override
	public String getItemsValue() {
		StringBuilder strBuf = new StringBuilder();
		strBuf.append("'").append(id).append("', ");
		strBuf.append("'").append(clientType).append("', ");
		strBuf.append("'").append(interval).append("', ");
		strBuf.append("'").append(beginTime).append("', ");
		strBuf.append("'").append(endTime).append("', ");
		strBuf.append("'").append(lastSendTime).append("', ");
		strBuf.append("'").append(mainTitle == null ? null : mainTitle.replace("'", "''")).append("', ");
		strBuf.append("'").append(title == null ? null : title.replace("'", "''")).append("', ");
		strBuf.append("'").append(content == null ? null : content.replace("'", "''")).append("', ");
		
		strBuf.deleteCharAt(strBuf.length() - 2);
		return strBuf.toString();
	}

	@Override
	public ArrayList<byte[]> getInsertValueBytes() {
		ArrayList<byte[]> ret = new ArrayList<>();
		return ret;
	}

	@Override
	public void setId(long iID) {
		id = iID;
	}

	@Override
	public long getId() {
		return id;
	}

	public int getClientType() {
		return this.clientType;
	}

	public void setClientType(int clientType) {
		if (clientType == this.clientType)
			return;
		this.clientType = clientType;
	}

	public void saveClientType(int clientType) {
		if (clientType == this.clientType)
			return;
		this.clientType = clientType;
		saveField("clientType", clientType);
	}

	public int getInterval() {
		return this.interval;
	}

	public void setInterval(int interval) {
		if (interval == this.interval)
			return;
		this.interval = interval;
	}

	public void saveInterval(int interval) {
		if (this.interval == interval)
			return;
		this.interval = interval;
		saveField("interval", interval);
	}

	public long getBeginTime() {
		return this.beginTime;
	}

	public void setBeginTime(long beginTime) {
		if (beginTime == this.beginTime)
			return;
		this.beginTime = beginTime;
	}

	public void saveBeginTime(long beginTime) {
		if (beginTime == this.beginTime)
			return;
		this.beginTime = beginTime;
		saveField("beginTime", beginTime);
	}

	public long getEndTime() {
		return this.endTime;
	}

	public void setEndTime(long endTime) {
		if (endTime == this.endTime)
			return;
		this.endTime = endTime;
	}

	public void saveEndTime(long endTime) {
		if (endTime == this.endTime)
			return;
		this.endTime = endTime;
		saveField("endTime", endTime);
	}

	public long getLastSendTime() {
		return this.lastSendTime;
	}

	public void setLastSendTime(long lastSendTime) {
		if (lastSendTime == this.lastSendTime)
			return;
		this.lastSendTime = lastSendTime;
	}

	public void saveLastSendTime(long lastSendTime) {
		if (lastSendTime == this.lastSendTime)
			return;
		this.lastSendTime = lastSendTime;
		saveField("lastSendTime", lastSendTime);
	}

	public String getMainTitle() {
		return this.mainTitle;
	}

	public void setMainTitle(String mainTitle) {
		if (mainTitle.equals(this.mainTitle))
			return;
		this.mainTitle = mainTitle;
	}

	public void saveMainTitle(String mainTitle) {
		if (mainTitle.equals(this.mainTitle))
			return;
		this.mainTitle = mainTitle;
		saveField("mainTitle", mainTitle);
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		if (title.equals(this.title))
			return;
		this.title = title;
	}

	public void saveTitle(String title) {
		if (title.equals(this.title))
			return;
		this.title = title;
		saveField("title", title);
	}

	public String getContent() {
		return this.content;
	}

	public void setLastContent(String content) {
		if (content.equals(this.content))
			return;
		this.content = content;
	}

	public void saveContent(String content) {
		if (content.equals(this.content))
			return;
		this.content = content;
		saveField("content", content);
	}

	@Override
	protected String getUpdateKeyValue() {
		StringBuilder sBuilder = new StringBuilder();
		sBuilder.append("'").append(clientType).append("', ");
		sBuilder.append("'").append(interval).append("', ");
		sBuilder.append("'").append(beginTime).append("', ");
		sBuilder.append("'").append(endTime).append("', ");
		sBuilder.append("'").append(lastSendTime).append("', ");
		sBuilder.append("'").append(mainTitle == null ? null : mainTitle.replace("'", "''")).append("', ");
		sBuilder.append("'").append(title == null ? null : title.replace("'", "''")).append("', ");
		sBuilder.append("'").append(content == null ? null : content.replace("'", "''")).append("', ");
		sBuilder.deleteCharAt(sBuilder.length() - 1);

		return sBuilder.toString();
	}
}
