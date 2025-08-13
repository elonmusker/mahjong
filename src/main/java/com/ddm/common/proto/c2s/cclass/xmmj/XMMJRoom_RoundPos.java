package com.ddm.common.proto.c2s.cclass.xmmj;
import com.ddm.common.cenum.mj.MJCEnum.OpType;

import java.util.ArrayList;
import java.util.List;

/**
 * 红中麻将 配置
 * @author Clark
 *
 */
	
	public class XMMJRoom_RoundPos{
		// 本次等待
		public int waitOpPos = -1; //当前等待操作的人   暗操作，填-1
		public List<OpType> opList = new ArrayList<>(); // 可执行者独享，可操作列表
		public List<List<Integer>> chiList = new ArrayList<List<Integer>>();
		public List<Integer> tingYouList = new ArrayList<Integer>();
		public List<Integer> tingList = new ArrayList<Integer>();
		public int LastOpCard = 0;
		public OpType opType = OpType.Pass;
		public int opCard = 0;
	}
	
