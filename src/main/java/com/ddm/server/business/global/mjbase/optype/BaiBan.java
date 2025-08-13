package com.ddm.server.business.global.mjbase.optype;

import com.ddm.server.business.global.mjbase.MJCard;
import com.ddm.server.business.global.mjbase.MJSetPos;

import java.util.List;

public interface BaiBan {
	public List<MJCard> baiBan(MJSetPos mSetPos, int Jin);
}
