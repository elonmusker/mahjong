package com.ddm.common.proto.c2s.cclass.qdmj;

import com.ddm.common.proto.c2s.cclass.basemj.BaseMJRoom_Set;

import java.util.ArrayList;

/**
 * 红中麻将 配置
 * @author Clark
 * @param <T>
 *
 */
	// 一局信息
	public class QDMJRoom_Set<T> extends BaseMJRoom_Set<T>{
		public ArrayList<Integer> kouTingList = new ArrayList<>();
	}
