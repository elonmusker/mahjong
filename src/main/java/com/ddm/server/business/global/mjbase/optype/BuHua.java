package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJSetPos;

public interface BuHua {
	/**
	 * 手牌补花
	 * @param mSetPos
	 */
	public void privateCardApplique (MJSetPos mSetPos);
	/**
	 * 检查是否还需要补花
	 * @param mSetPos
	 * @return
	 */
	public boolean checkApplique (MJSetPos mSetPos);
	/**
	 * 首牌补花
	 * @param mSetPos
	 */
	public void handCardApplique (MJSetPos mSetPos);
}
