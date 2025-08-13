package com.ddm.server.business.global.room;

import BaseTask.AsynTask.AsyncCallBackTaskBase;
import BaseThread.BaseMutexManager;
import com.ddm.common.cenum.CEnum.GameType;
import com.ddm.common.cenum.PrizeType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.db.BM;
import com.ddm.common.server.common.utils.CommTime;
import com.ddm.server.business.global.lymj.LYMJRoomRecord;
import com.ddm.server.business.global.mjbase.MJRoomRecord;
import com.ddm.server.business.global.pk.nn.NNRoomRecord;
import com.ddm.server.business.global.pk.pdk.PDKRoomRecord;
import com.ddm.server.business.global.pk.sg.SGRoomRecord;
import com.ddm.server.business.global.pk.sss.SSSRoomRecord;
import com.ddm.server.business.global.pk.yglfl.YGLFLRoomRecord;
import com.ddm.server.business.global.pk.zjh.ZJHRoomRecord;
import com.ddm.server.business.global.room.base.RoomRecord;
import com.ddm.server.business.global.room.delegate.RoomDelegateAbstract;
import com.ddm.server.core.database.game.bo.GameRoomBO;

import java.util.Hashtable;
import java.util.List;

/*
 * 房间记录器
 * @auther zaf
 * */
public class RoomRecordMgr {
	//单列
	private static RoomRecordMgr instance =   new  RoomRecordMgr();
	
	private final BaseMutexManager _lock = new BaseMutexManager();
	private Hashtable<Long, RoomRecord> rooms = new Hashtable<>();
	public final static int THREE_MONTH = CommTime.DaySec * 1 * 30;//3个月
	public static RoomRecordMgr getInstance() {
		return instance;
	}
	
	//初始化
	public void init(){
		for (GameType gameType : GameType.values()) {
			this.initGameRecord(gameType);
		}
	}
	
	public void lock() {
		_lock.lock();
	}

	public void unlock() {
		_lock.unlock();
	}

	public void initGameRecord(GameType gameType) {
		lock();
		List<GameRoomBO> bos = BM.getBM(GameRoomBO.class).findAll("gameType", gameType.value());
		for (GameRoomBO bo : bos) {
			// 检查不删除的数据
			if (this.isNotDel(bo)) {
				// 判断不删除数据是否代开房。
				// 添加代开房类型房间到代开管理器中。
				HelpRoomMgr.getInstance().addHelpRoomRecord(bo);
			}
		}
		unlock();
	}


	public void remove (long id) {
		lock();
		this.rooms.remove(id);
		unlock();
	}

	public RoomRecord getRoom(long id) {
		return rooms.get(id);
	}

	public void add(RoomDelegateAbstract<?> room, GameType gameType) {
		lock();
		RoomRecord  roomRecord = this.getRoomRecord(room, gameType);
		if(roomRecord != null){
			rooms.put(room.getRoomID(),roomRecord);
		}
		room = null;
		unlock();
	}
	

	/**
	 * 获取类名称
	 * 
	 * @param gameType
	 * @return
	 */
	public RoomRecord getRoomRecord(RoomDelegateAbstract<?> room, GameType gameType) {
		RoomRecord roomRecord = null;
		switch (gameType) {
		case ZJH:
			roomRecord = new ZJHRoomRecord(room);
			break;
		case PDK:
			roomRecord = new PDKRoomRecord(room);
			break;
		case YGLFL:
			roomRecord = new YGLFLRoomRecord(room);
			break;
		case LYMJ:
			roomRecord = new LYMJRoomRecord(room);
			break;
		case SSS:
			roomRecord = new SSSRoomRecord(room);
			break;
		case SG:
			roomRecord = new SGRoomRecord(room);
			break;
		case NN:
			roomRecord = new NNRoomRecord(room);
			break;
		case HZMJ:
		case XMMJ:
		case FZMJ:
		case QZMJ:
		case ZZMJ:
		case PTMJ:
		case NDMJ:
		case XYMJ:
		case NPMJ:
		case SSMJ:
		case NAMJ:
		case SMMJ:
		case PT13MJ:
		case NPGZMJ:
		case ZJJHMJ:
		case HBYXMJ:
		case QDMJ:
		case YGMJ:
			roomRecord = new MJRoomRecord(room);
			break;
		default:
			break;
		}
		room = null;
		return roomRecord;
	}
	
	/**
	 * 删除三个月以上的记录
	 */
	public void delMonth () {
		for (GameType gameType : GameType.values()) {
			asyncfindAll(gameType);
		}
	}
	
	
    /**
     * 异步查询
     * 通过类型查询
     * 删除类型
     * 判断结束时间是否超过1个月，如果超过就删除。
     * @param nowDayTime
     */
    public void asyncfindAll(GameType gameType) {
    	BM.getBM(GameRoomBO.class).findAll("gameType", gameType.value(),true,new AsyncCallBackTaskBase<List<GameRoomBO>>() {
    		@Override
			public void runError() {
				CommLogD.error("每天6点清空数据，出现错误! GameType : {} ",gameType);
			}
			@Override
			public void runSuc(List<GameRoomBO> gRoomBOs) {
				if (null == gRoomBOs)
					return;
				HelpRoomMgr.getInstance().cleanHelpRoomRecord();
				for (GameRoomBO bo : gRoomBOs) {
					// 检查不删除的数据
					if (isNotDel(bo)) {
						// 判断不删除数据是否代开房。
						// 添加代开房类型房间到代开管理器中。
						HelpRoomMgr.getInstance().addHelpRoomRecord(bo);
					}
				}
			}
		});
    }
    
    /**
     * 检查不删除的数据
     * 删除超时和不记录战绩的房间信息
     * @param bo
     */
    private boolean isNotDel(GameRoomBO bo) {
		if (bo.getEndTime() == 0) {
			bo.del();
			return false;
		}
		if (bo.getRoomType() == PrizeType.Gold.value()) {
			bo.del();
			return false;
		}
		//判断结束时间是否超过1个月，如果超过就删除。
		int threeMonthTime = bo.getCreateTime() + THREE_MONTH;
		if (threeMonthTime < CommTime.nowSecond()) {				
			bo.del();
			return false;
		}
		return true;
    }
	
	
}
