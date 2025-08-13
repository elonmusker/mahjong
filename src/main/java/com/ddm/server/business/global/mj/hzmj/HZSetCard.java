package com.ddm.server.business.global.mj.hzmj;


/**
 * 红中麻将 每一局麻将底牌信息
 * @author Clark
 *
 *
 * 抓牌人是逆时针出手
 * 牌是顺时针被抓
 * 
 */



public class HZSetCard {
//	public static int HZ = 45;  //金
//	public final int SaiziCnt = 2; // 筛子数量
//	
//	public List<Integer> Saizi = new ArrayList<>(); // 筛子点数 
//	public List<MJCard> leftCards = new LinkedList<>(); // 麻将牌编号
//	public Hashtable<Integer, MJCard> id2Cards = new Hashtable<>();
//	public HZRoomSet set = null; // 父节点
//
//	public int startPaiPos = 0; // 开始拿牌的位置
//	public int startPaiDun = 0; // 开始拿牌的蹲位
//	public int leftMa = 0; // 留码
//	
//	public final List<Integer> ZhongMaList = new ArrayList<>(Arrays.asList(1,5,9)); // 中码的点数
//	
//	public int normalMoCnt = 0; // 正常摸牌数量
//	public int gangMoCnt = 0; // 杠牌后，倒序摸牌数量
//	
//	public HZSetCard(HZRoomSet set, int leftMa){
//		this.set = set;
//		this.leftMa = leftMa;
//		this.init();
//	}
//	
//	public void init(){
//		//this.randomJin();
//		this.randomSaizi();
//		this.randomCard();
//	}
//	//随机开金
//	@SuppressWarnings("static-access")
//	public void randomJin(){
//		int max=39;
//        int min=11;
//        Random random = new Random();
//        int s = random.nextInt(max)%(max-min+1) + min;
//        if(s%10==0){
//        	this.randomJin();
//        }
//        HZSetCard.HZ=s;
//        CommLogD.info("jinSer id:{}", s);
//	}
//	
//	// 随机筛子
//	public void randomSaizi(){
//		int totalPoint = 0;
//		int totalMin = 6;
//		for (int i = 0; i < SaiziCnt; i++){
//			int tmp = CommMath.randomInt(1, 6);
//			this.Saizi.add(tmp);
//			totalPoint += tmp;
//			totalMin = Math.min(totalMin, tmp);
//		}
//		
//		this.startPaiDun = totalMin;
//		this.startPaiPos = (totalPoint - 1) % 4; 
//	}
//	
//	// 洗牌
//	public void randomCard(){
//		this.leftCards = new ArrayList<>();
//		
//		// 加牌 万		
//		for (int i = 11; i <= 19; i++){
//			this.leftCards.add(new MJCard(i * 100 + 1));
//			this.leftCards.add(new MJCard(i * 100 + 2));
//			this.leftCards.add(new MJCard(i * 100 + 3));
//			this.leftCards.add(new MJCard(i * 100 + 4));
//		}
//		// 加牌 条		
//		for (int i = 21; i <= 29; i++){
//			this.leftCards.add(new MJCard(i * 100 + 1));
//			this.leftCards.add(new MJCard(i * 100 + 2));
//			this.leftCards.add(new MJCard(i * 100 + 3));
//			this.leftCards.add(new MJCard(i * 100 + 4));
//		}
//		// 加牌 索
//		for (int i = 31; i <= 39; i++){
//			this.leftCards.add(new MJCard(i * 100 + 1));
//			this.leftCards.add(new MJCard(i * 100 + 2));
//			this.leftCards.add(new MJCard(i * 100 + 3));
//			this.leftCards.add(new MJCard(i * 100 + 4));
//		}
//		
//		// 加风头
//		/*for (int i = 41; i <= 45; i++){
//			this.leftCards.add(new MJCard(i * 100 + 1));
//			this.leftCards.add(new MJCard(i * 100 + 2));
//			this.leftCards.add(new MJCard(i * 100 + 3));
//			this.leftCards.add(new MJCard(i * 100 + 4));
//		}*/
//			
//		
//		// 红中
//		int i = 45;
//		this.leftCards.add(new MJCard(i * 100 + 1));
//		this.leftCards.add(new MJCard(i * 100 + 2));
//		this.leftCards.add(new MJCard(i * 100 + 3));
//		this.leftCards.add(new MJCard(i * 100 + 4));
//		
//		// 打乱
//		this.leftCards = CommMath.getRandomList((ArrayList<MJCard>)this.leftCards);
//		for (i = 0; i < this.leftCards.size(); i++){
//			MJCard card = this.leftCards.get(i);
//			this.id2Cards.put(card.cardID, card);
//		}
//	}
//	
//	public MJCard getCardByID(int id){
//		return this.id2Cards.get(id);
//	}
//	
//	// 发牌
//	public List<MJCard> popList(int cnt){
//		List<MJCard> ret = this.leftCards.subList(0, cnt);
//		this.leftCards = this.leftCards.subList(cnt, this.leftCards.size());
//		this.normalMoCnt += cnt;
//		return ret;
//	}
//	
//	public List<MJCard> forcePopList(List<Integer> forcePop){
//		List<MJCard> ret = new ArrayList<>();
//		for (int type: forcePop){
//			for (MJCard card: leftCards){
//				if (card.type == type){
//					ret.add(card);
//					leftCards.remove(card);
//					this.normalMoCnt += 1;
//					break;
//				}
//			}
//		}
//		
//		return ret;
//	}
//	
//	// 发牌
//	public MJCard pop(boolean isNormalMo){
//		// 无牌
//		if (this.leftCards.size() <= this.leftMa)
//			return null;
//		
//		MJCard ret = this.leftCards.remove(0);
//		if (isNormalMo)
//			normalMoCnt += 1;
//		else 
//			gangMoCnt += 1;
//		
//		return ret;
//	}
//	
//	public void moveTopType(int type, int index){
//		MJCard cardRet = null;
//		for (MJCard card: leftCards){
//			if (card.type == type) {
//				cardRet = card;
//				break;
//			}
//		}
//		if (cardRet != null){
//			leftCards.remove(cardRet);
//			leftCards.set(index, cardRet);
//		}
//	}
//	
//	public void moveTop(int cardID, int index){
//		MJCard card = id2Cards.get(cardID);
//		if (leftCards.contains(card)){
//			leftCards.remove(card);
//			leftCards.set(index, card);
//		}
//	}
//	
//	// 结算中码情况  
//	public int calcZhongMaCnt(int addMa, boolean is4Hz){
//		int ret = 0;
//		// 4红中
//		if (is4Hz && set.room.cfg.sihzqm)
//			return calcMaCntByCard(leftCards);
//		
//		switch (set.room.cfg.zhama) {
//		case TwoMa:
//		case FourMa:
//		case SixMa:
//			List<Integer> leftMaList = getZhaMaCards(addMa + leftMa);
//			// 普通
//			ret = calcMaCnt(leftMaList);
//			break;
//			
//		case Ymqz:
//			if (leftCards.size() > 1){
//				MJCard ma = leftCards.get(0);
//				if (ma.type == HZ)
//					ret = 10;
//				else 
//					ret = ma.type % 10;
//			}
//			break;
//			
//		case Yzdm: // 一张定码 
//			if (leftCards.size() > 1){
//				MJCard ma = leftCards.get(0);
//				if (ma.type == HZ)
//					ret = 12;
//				else 
//					ret = ma.type % 10;
//			}
//			break;
//		default:
//			break;
//		}
//		return ret;
//	}
//	
//	public List<Integer> calcZhongMaList(int addMa, boolean is4Hz){
//		List<Integer> ret = new ArrayList<>();
//		// 4红中
//		if (is4Hz && set.room.cfg.sihzqm)
//			return ret;
//		
//		switch (set.room.cfg.zhama) {
//		case TwoMa:
//		case FourMa:
//		case SixMa:
//			ret = getZhaMaCards(addMa + leftMa);
//			break;
//		
//		case Ymqz:
//		case Yzdm: 
//			if (leftCards.size() > 1){
//				MJCard ma = leftCards.get(0);
//				ret.add(ma.cardID);
//			}
//			break;
//		default:
//			break;
//		}
//		return ret;
//	}
//	
//	// 获取总中马数量
//	private List<Integer> getZhaMaCards(int leftMa){
//		List<Integer> ret = new ArrayList<>();
//		int cnt = 0;
//		for (MJCard card: this.leftCards){
//			cnt += 1;
//			if (cnt > leftMa)
//				break;
//			
//			ret.add(card.cardID);
//		}
//		return ret;
//	}
//	
//	private int calcMaCnt(List<Integer> toCheck){
//		int ret = 0;
//		for (Integer card: toCheck){
//			if (this.isMa(card)){
//				ret += 1;
//			}
//		}
//		return ret;
//	}
//	
//	private int calcMaCntByCard(List<MJCard> toCheck){
//		int ret = 0;
//		for (MJCard card: toCheck){
//			if (this.isMa(card.cardID)){
//				ret += 1;
//			}
//		}
//		return ret;
//	}
//	
//	// 判断某张牌是否中马
//	private boolean isMa(int cardID){
//		boolean ret = false;
//		int type = cardID / 100;
//		// 红中
//		if (type == HZ) {
//			return true;
//		}
//		
//		// 1/5/9中马
//		if (type < 4000){
//			int cardPoint = type % 10;
//			if (this.ZhongMaList.contains(cardPoint)){
//				return true;
//			}
//		}
//		
//		return ret;
//	}
}

