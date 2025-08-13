package com.ddm.common.proto.c2s.cclass.yglfl;

import java.util.ArrayList;
import java.util.List;

/**
 * 余干六副里配置
 * @author Clark
 *
 */


// 一局结束的信息
public class YGLFLRoom_SetEnd{
	public int endTime = 0;
	public List<YGLFLRoom_PosEnd> posResultList = new ArrayList<>(); // 每个玩家的结算
}

