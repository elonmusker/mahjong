package com.ddm.common.server.common.zledb;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import BaseTask.AsynTask.AsyncTaskBase;
import BaseTask.AsynTask.AsyncTaskManager;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.*;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 对ZleBaseBo添加异步修改接口
 *
 * 作者：clark
 *
 */
public abstract class ZleBaseBO implements IBaseBO, Comparable<ZleBaseBO> {

    public static AtomicInteger AsynTaskCnt = new AtomicInteger(0);

    public abstract long getAsynTaskTag();

    public static int getAsynTaskCnt() {
        return AsynTaskCnt.get();
    }

    @Override
    public IDBConnectionFactory getConnectionFactory() {
        return DBCons.getZleDBFactory();
    }

    public void insert(final AsynCallBack_Insert _callback) {
        if (this.getId() == 0) {
            this.setId(ZleBM.getBM(this.getClass()).getNextId());
        }
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Insert(this), _callback, getAsynTaskTag());
    }

    public boolean insert_sync() {
        if (this.getId() == 0) {
            this.setId(ZleBM.getBM(this.getClass()).getNextId());
        }
        return SQLExecutor.InsertBO(getConnectionFactory(), this, this.getInsertValueBytes());
    }

    public void insert() {
        if (this.getId() == 0) {
            this.setId(ZleBM.getBM(this.getClass()).getNextId());
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Insert(this), null, getAsynTaskTag());
        } else {
            CommLogD.error("[{}:{}]数据已经存在，进行saveall操作", this.getTableName(), this.getId());
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynRun_UpdateAll(), null, getAsynTaskTag());
        }
    }
    
    
    public void insertZle() {
        if (this.getId() == 0) {
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Insert(this), null, getAsynTaskTag());
        } else {
            CommLogD.error("[{}:{}]数据已经存在，进行saveall操作", this.getTableName(), this.getId());
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynRun_UpdateAll(), null, getAsynTaskTag());
        }
    }

    

    public void del() {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Del(this), null, getAsynTaskTag());
    }

    protected void saveField(String field, Object newValue) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynRun_UpdateField(field, newValue), null, getAsynTaskTag());
    }

    protected void saveFieldBytes(String field, byte[] newValue) {
        AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynRun_UpdateFieldBytes(field, newValue), null, getAsynTaskTag());
    }

    public void saveAll() {
        if (this.getId() == 0) {
            CommLogD.error("[{}]数据还未创建，进行insert操作", this.getTableName());
            this.setId(ZleBM.getBM(this.getClass()).getNextId());
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynCall_Insert(this), null, getAsynTaskTag());
        } else {
            AsyncTaskManager.getDefaultMultQueue().regAsynTask(new AsynRun_UpdateAll(), null, getAsynTaskTag());
        }
    }

    public static abstract class AsynCallBack_Insert extends AsyncCallBackTaskBase<Boolean> {

        protected ZleBaseBO _bo;

        public AsynCallBack_Insert(ZleBaseBO _bo) {
            this._bo = _bo;
        }
    }

    public class AsynCall_Insert implements AsyncTaskBase<Boolean> {

        ZleBaseBO bo;

        public AsynCall_Insert(ZleBaseBO _bo) {
            AsynTaskCnt.getAndIncrement();
            this.bo = _bo;
        }

        @Override
        public Boolean doAsynTask() {
            AsynTaskCnt.getAndDecrement();
            return SQLExecutor.InsertBO(getConnectionFactory(), bo, bo.getInsertValueBytes());
        }
    }

    public class AsynCall_Del implements AsyncTaskBase<Integer> {

        ZleBaseBO _bo;

        public AsynCall_Del(ZleBaseBO _bo) {
            AsynTaskCnt.getAndIncrement();
            this._bo = _bo;
        }

        @Override
        public Integer doAsynTask() {
            Conditions cond = new Conditions();
            cond.setTablesName(_bo.getTableName());
            cond.addAndEquals("`id`", _bo.getId());

            AsynTaskCnt.getAndDecrement();
            return SQLExecutor.delByCondition(getConnectionFactory(), cond);
        }
    }

    public class AsynRun_UpdateField implements AsyncTaskBase<Object> {

        private final String _field;
        private final Object _newValue;

        public AsynRun_UpdateField(String _field, Object _newValue) {
            this._field = _field;
            this._newValue = _newValue;
            AsynTaskCnt.getAndIncrement();
        }

        @Override
        public Object doAsynTask() {
            Conditions cond = new Conditions();
            cond.setTablesName(getTableName());
            cond.addAndEquals("`id`", getId());

            Object val = _newValue;
            if (_newValue instanceof Boolean) { // bool 在db中用tinyint表示
                boolean tmp = (Boolean) _newValue;
                val = tmp ? 1 : 0;
            }
            if (_newValue instanceof String) {
                val = ((String) _newValue).replace("'", "''");
            }
            String sql = String.format("`%s` = '%s'", _field, val);

            AsynTaskCnt.getAndDecrement();
            SQLExecutor.updateByCondition(getConnectionFactory(), cond, sql);
            return null;
        }
    }

    public class AsynRun_UpdateFieldBytes implements AsyncTaskBase<Object> {

        private final String _field;
        private final byte[] _newValue;

        public AsynRun_UpdateFieldBytes(String _field, byte[] _newValue) {
            this._field = _field;
            this._newValue = _newValue;
            AsynTaskCnt.getAndIncrement();
        }

        @Override
        public Object doAsynTask() {
            Conditions cond = new Conditions();
            cond.setTablesName(getTableName());
            cond.addAndEquals("`id`", getId());

            String sql = String.format("`%s` = ?", _field);
            ArrayList<byte[]> _binaryList = new ArrayList<>();
            _binaryList.add(_newValue);

            AsynTaskCnt.getAndDecrement();
            SQLExecutor.updateByCondition(getConnectionFactory(), cond, sql, _binaryList);
            return null;
        }
    }

    public void saveAll_sync() {
        Conditions cond = new Conditions();
        cond.setTablesName(getTableName());
        cond.addAndEquals("`id`", getId());
        SQLExecutor.updateByCondition(getConnectionFactory(), cond, getUpdateKeyValue(), getInsertValueBytes());
    }

    /**
     * `%s` = %s, `%s` = %s, ...
     *
     * @return
     */
    protected abstract String getUpdateKeyValue();

    protected abstract ArrayList<byte[]> getInsertValueBytes();

    public class AsynRun_UpdateAll implements AsyncTaskBase<Object> {

        public AsynRun_UpdateAll() {
            AsynTaskCnt.getAndIncrement();
        }

        @Override
        public Object doAsynTask() {
            AsynTaskCnt.getAndDecrement();
            saveAll_sync();
            return null;
        }
    }

    @Override
    public int compareTo(ZleBaseBO o) {
        return (int) (getId() - o.getId());
    }
}
