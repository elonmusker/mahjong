package com.ddm.server.core.database.game.bo;

import com.ddm.common.server.common.db.BaseBO;
import com.ddm.common.server.common.db.annotation.DataBaseField;
import com.ddm.server.core.server.ServerConfig;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;


/**
 * 推广领取列表
 * @author Huaxing
 *
 */
public class RefererReceiveListBO extends BaseBO {

    @DataBaseField(type = "bigint(20)", fieldname = "id", comment = "自增主key")
    private long id;
    @DataBaseField(type = "bigint(20)", fieldname = "pid", comment = "用户ID")
    private long pid;
    @DataBaseField(type = "bigint(20)", fieldname = "refererId", comment = "推广人ID")
    private long refererId;
    @DataBaseField(type = "int(4)", fieldname = "sumCount", comment = "总次数")
    private int sumCount;
    @DataBaseField(type = "int(4)", fieldname = "completeCount", comment = "完成次数")
    private int completeCount;	
    @DataBaseField(type = "int(4)", fieldname = "receive", comment = "领取（0:No,1:Ok,2:Complete）")
    private int receive;
    @DataBaseField(type = "int(11)", fieldname = "createTime", comment = "时间")
    private int createTime;
	public RefererReceiveListBO () {
    	id = 0L;
    	pid = 0L;
    	refererId = 0L;
    	sumCount = 4;
    	completeCount = 0;
    	receive  = 0;
    	createTime = 0;
	}
	
	public RefererReceiveListBO(ResultSet rs) throws Exception {
    	id = rs.getLong(1);
    	pid = rs.getLong(2);
    	refererId = rs.getLong(3);
    	sumCount = rs.getInt(4);
    	completeCount = rs.getInt(5);
    	receive  = rs.getInt(6);
    	createTime = rs.getInt(7);
	}
	
	
	
	
	
	public long getPid() {
		return pid;
	}

	public void setPid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
	}

	public void savePid(long pid) {
		if (this.pid == pid)
			return;
		this.pid = pid;
        saveField("pid", pid);
	}
	
	public long getRefererId() {
		return refererId;
	}

	public void setRefererId(long refererId) {
		if (this.refererId == refererId)
			return;
		this.refererId = refererId;
	}
	
	public void saveRefererId(long refererId) {
		if (this.refererId == refererId)
			return;
		this.refererId = refererId;
        saveField("refererId", refererId);

	}

	public int getSumCount() {
		return sumCount;
	}

	public void setSumCount(int sumCount) {
		if (this.sumCount == sumCount)
			return;
		this.sumCount = sumCount;
	}

	public void saveSumCount(int sumCount) {
		if (this.sumCount == sumCount)
			return;
		this.sumCount = sumCount;
        saveField("sumCount", sumCount);
	}
	
	public int getCompleteCount() {
		return completeCount;
	}

	public void setCompleteCount(int completeCount) {
		if (this.completeCount == completeCount)
			return;
		this.completeCount = completeCount;
	}

	public void saveCompleteCount(int completeCount) {
		if (this.completeCount == completeCount)
			return;
		this.completeCount = completeCount;
		saveField("completeCount", completeCount);
	}
	
	public int getReceive() {
		return receive;
	}

	public void setReceive(int receive) {
		if (this.receive == receive)
			return;
		this.receive = receive;
	}
	
	public void saveReceive(int receive) {
		if (this.receive == receive)
			return;
		this.receive = receive;
		saveField("receive", receive);

	}

	public int getCreateTime() {
		return createTime;
	}

	public void setCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
	}
	
	public void saveCreateTime(int createTime) {
		if (this.createTime == createTime)
			return;
		this.createTime = createTime;
		saveField("createTime", createTime);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void getFromResultSet(ResultSet rs, List list) throws Exception {
        list.add(new RefererReceiveListBO(rs));
		
	}

	@Override
	public String getItemsName() {
		return "`id`, `pid`, `refererId`, `sumCount`, `completeCount`, `receive`, `createTime`";
	}

	@Override
	public String getTableName() {
		return "`refererReceiveList`";
	}

	@Override
	public String getItemsValue() {
        StringBuilder strBuf = new StringBuilder();
        strBuf.append("'").append(id).append("', ");
        strBuf.append("'").append(pid).append("', ");
        strBuf.append("'").append(refererId).append("', ");
        strBuf.append("'").append(sumCount).append("', ");
        strBuf.append("'").append(completeCount).append("', ");
        strBuf.append("'").append(receive).append("', ");
        strBuf.append("'").append(createTime).append("', ");
        strBuf.deleteCharAt(strBuf.length() - 2);
        return strBuf.toString();
	}

	@Override
	public void setId(long iID) {
		id = iID;
	}

	@Override
	public long getId() {
		return id;
	}

	@Override
	public long getAsynTaskTag() {
		return 0;
	}

	@Override
	protected String getUpdateKeyValue() {
        StringBuilder sBuilder = new StringBuilder();
        sBuilder.append(" `pid` = '").append(pid).append("',");
        sBuilder.append(" `refererId` = '").append(refererId).append("',");
        sBuilder.append(" `sumCount` = '").append(sumCount).append("',");
        sBuilder.append(" `completeCount` = '").append(completeCount).append("',");
        sBuilder.append(" `receive` = '").append(receive).append("',");
        sBuilder.append(" `createTime` = '").append(createTime).append("',");

        sBuilder.deleteCharAt(sBuilder.length() - 1);
        return sBuilder.toString();
	}

	@Override
	protected ArrayList<byte[]> getInsertValueBytes() {
        ArrayList<byte[]> ret = new ArrayList<>();
        return ret;
	}

	
    public static String getSql_TableCreate() {
        String sql = "CREATE TABLE IF NOT EXISTS `refererReceiveList` ("
                + "`id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '自增主键',"
                + "`pid` bigint(20) NOT NULL DEFAULT '0' COMMENT '用户ID',"
                + "`refererId` bigint(20) NOT NULL DEFAULT '0' COMMENT '推广人ID',"
                + "`sumCount` int(4) NOT NULL DEFAULT '4' COMMENT '总次数',"
                + "`completeCount` int(4) NOT NULL DEFAULT '0' COMMENT '完成次数',"
                + "`receive` int(4) NOT NULL DEFAULT '0' COMMENT '领取（0:No,1:Ok,2:Complete）',"
                + "`createTime` int(11) NOT NULL DEFAULT '0' COMMENT '时间',"
                + "PRIMARY KEY (`id`),"
                + "KEY `pid` (`pid`,`receive`)"
                + ") COMMENT='推广领取列表'  DEFAULT CHARSET=utf8 AUTO_INCREMENT=" + (ServerConfig.getInitialID() + 1);
        return sql;
    }
}
