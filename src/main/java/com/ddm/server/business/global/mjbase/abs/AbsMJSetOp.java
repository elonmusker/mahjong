package com.ddm.server.business.global.mjbase.abs;

import com.ddm.common.cenum.mj.MJCEnum.OpType;
import com.ddm.server.business.global.mjbase.MJSetPos;



public abstract class AbsMJSetOp {	

	
	public abstract boolean doOpType (MJSetPos setPos,int cardID,OpType opType);
	public abstract boolean checkOpType (MJSetPos setPos,int cardID,OpType opType);

}	

