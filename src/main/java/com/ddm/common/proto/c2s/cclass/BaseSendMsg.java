package com.ddm.common.proto.c2s.cclass;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */
public abstract class BaseSendMsg {
	
	public String getOpName(){
		return this.getClass().getSimpleName();
	}
	
}
