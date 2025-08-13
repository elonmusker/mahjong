package com.ddm.common.server.common.zledb;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import BaseTask.AsynTask.AsyncTaskBase;
import BaseTask.AsynTask.AsyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.Config;
import com.ddm.common.server.common.db.*;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ZleBM<T extends IBaseBO> {

    private static Map<Class<? extends IBaseBO>, ZleBM<?>> map = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public static <M extends IBaseBO> ZleBM<M> getBM(Class<M> classType) {
        ZleBM<M> boInfo = (ZleBM<M>) map.get(classType);
        if (boInfo == null) {
            map.put(classType, boInfo = new ZleBM<>(classType));
        }
        return boInfo;
    }

    private String tableName;
    private T boInctance;

    private IDBConnectionFactory getConnectionFactory() {
        return DBCons.getZleDBFactory();
    }

    public ZleBM(Class<T> classType) {
        try {
            this.boInctance = classType.newInstance();
        } catch (InstantiationException | IllegalAccessException e) {
        }
        this.tableName = this.boInctance.getTableName();
    }

    private final AtomicLong _nextId = new AtomicLong(-1);
    private final AtomicLong begin_id = new AtomicLong(0);
    private static final int MAX_ID_RANGE = 100;

    public synchronized long getNextId() {
        long newId = this._nextId.getAndIncrement();
        if (newId < this.begin_id.get() || newId >= this.begin_id.get() + MAX_ID_RANGE) {
            long curMax = this.getCurMaxId();
            curMax = Math.max(curMax, this._nextId.get());
            this._nextId.set(curMax + 1);
            this.begin_id.set(curMax + 1);
            newId = this._nextId.getAndIncrement();
        }
        return newId;
    }

    private long getCurMaxId() {
        PreparedStatement pstm = null;
        ResultSet rs = null;
        java.sql.Connection conn = null;
        try {
            conn = this.getConnectionFactory().getConnection();
            String sql = String.format("SELECT MAX(id) FROM %s", this.tableName);
            pstm = conn.prepareStatement(sql);
            rs = pstm.executeQuery();

            long maxId = 0;
            if (rs.next()) {
                maxId = rs.getLong(1);
            }
            if (maxId == 0) {
                return Config.getInitialID();
            }
            return maxId;
        } catch (SQLException e) {
            CommLogD.error(e.getMessage(), e);
            return 0;
        } finally {
            SQLUtil.close(rs, pstm, conn);
        }
    }

    public void delAll() {
        Conditions cond = new Conditions();
        cond.setTablesName(this.tableName);
        SQLExecutor.delByCondition(this.getConnectionFactory(), cond);
    }

    public void delAll(String key, Object value) {
        Conditions cond = new Conditions();
        cond.addAndEquals(String.format("`%s`", key), value);
        cond.setTablesName(this.tableName);
        SQLExecutor.delByCondition(this.getConnectionFactory(), cond);
    }

    public void delAll(String key, Object value, AsyncCallBackTaskBase<Integer> _callBackObj) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_DelAll(key, value), _callBackObj);
    }

    public void delAll(String key, Object value, AsyncCallBackTaskBase<Integer> _callBackObj, int cid) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_DelAll(key, value), _callBackObj, cid);
    }

    public List<T> findAll() {
        Conditions cond = new Conditions();
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    public List<T> findAll(String key, Object value) {
        Conditions cond = new Conditions();
        cond.addAndEquals(String.format("`%s`", key), value);
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    public List<T> findAllSmallAndEquals(String key, Object value) {
        Conditions cond = new Conditions();
        cond.addAndSmallAndEquals(String.format("`%s`", key), value);
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    /**
     * 查询SQL
     * @param key
     * @return
     */
    public List<T> findSelectSql(int key,long familyID) {
        Conditions cond = new Conditions();
        cond.addSelectSql("TO_DAYS(NOW())-TO_DAYS(`endTime`) = 1 AND gameID ='"+key+"' AND familyID='"+familyID+"'  order by point DESC LIMIT 1");
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    
    /**
     * 查询SQL
     * @param key
     * @return
     */
    public List<T> findSelectDay(HashMap<String, Object> conditions,int dayTime,String timeName,String sortKey,boolean asc) {
        Conditions cond = new Conditions();
        for (String key : conditions.keySet()) {
			cond.addAndEquals(String.format("`%s`", key), conditions.get(key));
		}
        cond.addAndLardgeThan(timeName,dayTime);
        cond.addOrderItemsInfo(sortKey);
        cond.setSortType(asc ? "ASC" : "DESC");
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    
//    SELECT * FROM 表名 where DATE_SUB(CURDATE(), INTERVAL 7 DAY) <= date(时间字段名)
    
    
    public List<T> findAll(HashMap<String, Object> conditions) {
        Conditions cond = new Conditions();
        for (String key : conditions.keySet()) {
			cond.addAndEquals(String.format("`%s`", key), conditions.get(key));
		}
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }

    public void findAll(String key, Object value, AsyncCallBackTaskBase<List<T>> _callBackObj) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_FindAll<T>(key, value), _callBackObj);
    }

    public void findAll(String key, Object value, AsyncCallBackTaskBase<List<T>> _callBackObj, int cid) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_FindAll<T>(key, value), _callBackObj, cid);
    }

    public List<T> findAllBySort(String sortKey, boolean asc, int limit) {
        Conditions cond = new Conditions();
        cond.setTablesName(this.tableName);
        cond.setLimit(limit);
        cond.addOrderItemsInfo(sortKey);
        cond.setSortType(asc ? "ASC" : "DESC");
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }


    public List<T> findAllBySort(String prizeType,String sortKey, boolean asc, int limit) {
        Conditions cond = new Conditions();
        cond.setTablesName(this.tableName);
        cond.addAndNotEquals("prizeType", 0);
        cond.setLimit(limit);
        cond.addOrderItemsInfo(sortKey);
        cond.setSortType(asc ? "ASC" : "DESC");
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }


    public List<T> findAllBySort(HashMap<String, Object> conditions,String sortKey, boolean asc, int limit) {
        Conditions cond = new Conditions();
        cond.setTablesName(this.tableName);
        for (String key : conditions.keySet()) {
			cond.addAndEquals(String.format("`%s`", key), conditions.get(key));
		}
        cond.setLimit(limit);
        cond.addOrderItemsInfo(sortKey);
        cond.setSortType(asc ? "ASC" : "DESC");
        return SQLExecutor.getListByCondition(this.getConnectionFactory(), cond, this.boInctance);
    }


    public int Count() {
        return SQLExecutor.executeQueryCount("select count(1) from " + this.tableName, this.getConnectionFactory());
    }

    public T findOne(HashMap<String, Object> conditions) {
        List<T> bos = this.findAll(conditions);

        T tmp = null;

        if (bos != null && !bos.isEmpty()) {
            tmp = bos.get(0);
        }

        return tmp;
    }

    public T findOne(String key, Object value) {
        List<T> bos = this.findAll(key, value);

        T tmp = null;

        if (bos != null && !bos.isEmpty()) {
            tmp = bos.get(0);
        }

        return tmp;
    }

    public <M extends IBaseBO> void findOne(String key, Object value, AsyncCallBackTaskBase<M> _callBackObj) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Find<M>(key, value), _callBackObj);
    }

    public <M extends IBaseBO> void findOne(String key, Object value, AsyncCallBackTaskBase<M> _callBackObj, int cid) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Find<M>(key, value), _callBackObj, cid);
    }

    // ============== 异步读取 ================
    public class AsynCall_Find<M extends IBaseBO> implements AsyncTaskBase<M> {

        private final String key;
        private final Object value;

        public AsynCall_Find(String key, Object value) {
            this.key = key;
            this.value = value;
        }

        @SuppressWarnings("unchecked")
        @Override
        public M doAsynTask() {
            return (M) ZleBM.this.findOne(this.key, this.value);
        }
    }

    public class AsynCall_FindAll<M extends IBaseBO> implements AsyncTaskBase<List<M>> {

        private final String key;
        private final Object value;

        public AsynCall_FindAll(String key, Object value) {
            this.key = key;
            this.value = value;
        }

        @SuppressWarnings("unchecked")
        @Override
        public List<M> doAsynTask() {
        	if(null == this.key) {
				return (List<M>) ZleBM.this.findAll();
			}
            return (List<M>) ZleBM.this.findAll(this.key, this.value);
        }
    }

    public class AsynCall_DelAll implements AsyncTaskBase<Integer> {

        private final String key;
        private final Object value;

        public AsynCall_DelAll(String key, Object value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Integer doAsynTask() {
            Conditions cond = new Conditions();
            cond.addAndEquals(String.format("`%s`", this.key), this.value);
            cond.setTablesName(ZleBM.this.tableName);
            int res = SQLExecutor.delByCondition(ZleBM.this.getConnectionFactory(), cond);
            return res;
        }
    }
}
