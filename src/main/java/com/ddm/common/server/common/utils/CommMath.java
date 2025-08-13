package com.ddm.common.server.common.utils;

import com.ddm.common.server.common.CommLogD;

import java.util.*;
import java.util.stream.Collectors;

public class CommMath {

	private static final String m_randomHexKeyBase = "0123456789abcdef";
	private static final String m_randomAlphamericBase = "0123456789abcdefghijklmnopqrstuvwxyz";

	/**
	 * 产生一个处于[0,1)之间的随机浮点数
	 * 
	 * @return
	 */
	public static float randomFloat() {
		return CommMath.randomInt(10000) / 10000f;
	}

	/**
	 * 产生一个处于[0,Delta]之间的随机整数
	 *
	 * @param iDelta
	 * @return
	 */
	public static int randomInt(int iDelta) {
		return Math.abs(Random.nextInt(iDelta + 1));
	}

	/**
	 * 产生一个处于[min,max]之间的随机整数
	 *
	 * @return
	 */
	public static int randomInt(int min, int max) {
		if (min == max) {
			return min;
		}
		return randomInt(max - min) + min;
	}

	public static <T> T randomOne(List<T> data) {
		int index = randomInt(data.size() - 1);
		return data.get(index);
	}

	/**
	 * rateList 含有各项的权重， totalRate是总权重
	 *
	 * @param _rateList
	 * @param _totalRate
	 * @return 获取列表_rateList的下标编号
	 */
	public static <T> List<T> getRandomListByList(List<T> _totalList, int cnt) {
		List<T> src = new ArrayList<T>(_totalList);
		List<T> ret = new ArrayList<T>();
		if (0 == src.size()) {
			return ret;
		}

		if (cnt > src.size())
			CommLogD.warn("getRandomListByList cnt > _totalList.size()");

		while (cnt > 0 && src.size() > 0) {
			cnt -= 1;
			int index = randomInt(src.size() - 1);
			ret.add(src.remove(index));
		}

		return ret;
	}

	public static List<Integer> getRandomListByWeightList(List<Integer> origin, List<Integer> weight, int count) {
		if (origin.size() != weight.size()) {
			CommLogD.warn("getRandomListByWeightList valueArray.size != weightArray.size");
		}

		List<Integer> idx = getRandomIndexByRate(weight, count);
		List<Integer> ret = new ArrayList<>(idx.size());
		for (int i = 0; i < idx.size(); i++) {
			ret.add(origin.get(idx.get(i)));
		}
		return ret;
	}

	/**
	 * List<Integer> 里可能出现有重复
	 * 
	 * @param origin
	 * @param weight
	 * @param count
	 * @return
	 */
	public static List<Integer> getRepeatableRandList(List<Integer> origin, List<Integer> weight, int count) {
		if (origin.size() != weight.size()) {
			CommLogD.warn("getRandomListByWeightList valueArray.size != weightArray.size");
		}

		List<Integer> ret = new ArrayList<>(count);
		int index = 0;
		while (count > 0) {
			index = getRandomIndexByRate(weight);
			ret.add(origin.get(index));
			count -= 1;
		}
		return ret;
	}

	/**
	 * rateList 含有各项的权重， totalRate是总权重
	 *
	 * @param _rateList
	 * @param _totalRate
	 * @return 获取列表_rateList的下标编号
	 */
	public static int getRandomRateByList(List<Integer> _rateList, int _totalRate) {
		if (0 == _totalRate && _rateList.size() > 0) {
			return 0;
		}

		if (0 == _totalRate) {
			return -1;
		}

		int rand = randomInt(_totalRate - 1) + 1;

		for (int index = 0; index < _rateList.size(); index++) {
			int curRate = _rateList.get(index);
			if (rand <= curRate) {
				return index;
			}
			rand -= curRate;
		}
		return -1;
	}

	/**
	 * 简单打散列表 非线程安全
	 *
	 * @param <T>
	 * @param _src
	 * @return
	 */
	public static <T> ArrayList<T> getRandomList(ArrayList<T> _src) {
		ArrayList<T> temp = new ArrayList<>(_src);
		Collections.shuffle(temp);
		return temp;
	}

	/**
	 * rateList 含有各项的权重
	 *
	 * @param <T>
	 * @param _rateList
	 * @param _valueList
	 * @return
	 */
	public static <T> T getRandomValue(List<Integer> _rateList, List<T> _valueList) {

		if (_rateList == null) {
			CommLogD.error("getRandomValueByRate. _rareList is null");
		}

		if (_valueList == null) {
			CommLogD.error("getRandomValueByRate. _valueList is null");
		}

		int index = getRandomIndexByRate(_rateList);

		if (-1 == index) {
			return null;
		}
		if (index >= _valueList.size()) {
			if (_valueList.isEmpty()) {
				return null;
			} else {
				return _valueList.get(_valueList.size() - 1);
			}
		}
		return _valueList.get(index);
	}

	/**
	 * rateList 含有各项的权重
	 *
	 * @param _rateList
	 * @return
	 */
	public static int getRandomIndexByRate(List<Integer> _rateList) {
		int rand = 0;

		for (Integer rate : _rateList) {
			rand += rate;
		}

		if (_rateList.size() > 0 && rand == 0) {
			return randomInt(_rateList.size() - 1);
		}

		return getRandomRateByList(_rateList, rand);
	}

	public static List<Integer> getRandomIndexByRate(List<Integer> _rateList, int count) {
		ArrayList<Integer> copy = new ArrayList<>(_rateList);
		ArrayList<Integer> ret = new ArrayList<>();
		int idx = 0;
		while (count > 0) {
			idx = getRandomIndexByRate(copy);
			ret.add(idx);
			copy.set(idx, 0);
			count -= 1;
		}
		return ret;
	}

	public static <T> List<T> getRandomListByCnt(List<T> src, int count) {
		ArrayList<T> copy = new ArrayList<>(src);
		// 补满待选对象
		int ct = count / src.size();
		while (ct > 0) {
			copy.addAll(src);
			ct -= 1;
		}

		copy = getRandomList(copy);
		return copy.subList(0, count);
	}

	/**
	 * 生成长度为32的16进制字符串
	 *
	 * @return
	 */
	public static String randomHex() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < 32; i++) {
			int iIndex = Random.nextInt(m_randomHexKeyBase.length());
			sb.append(m_randomHexKeyBase.charAt(iIndex));
		}
		return sb.toString();
	}

	/**
	 * 生成指定位数的由字母数字构成的随机字符串
	 *
	 * @param count
	 * @return
	 */
	public static String randString(int count) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < count; i++) {
			int iIndex = Random.nextInt(m_randomAlphamericBase.length());
			sb.append(m_randomAlphamericBase.charAt(iIndex));
		}

		return sb.toString();
	}

	/**
	 * 计算余数进一
	 * 
	 * @return
	 */
	public static int getMathCeil(double aD, double bD) {
		return (int) Math.ceil(aD / bD);

	}

	/**
	 * 顺子
	 * 
	 * @param numbers
	 * @return
	 */
	public static boolean isContinuous(List<Integer> numbers) {
		double sum = 0;// 等差数列求和
		int count = 0;
		if (numbers == null || numbers.size() <= 0) {
			return false;
		}
		ArrayList<Integer> list = new ArrayList<Integer>();
		for (int i = 0; i < numbers.size(); i++) {
			count += numbers.get(i);
			list.add(numbers.get(i));
		}
		int len = list.size();

		Collections.sort(list);
		int num = len == 5 ? 4 : 2;

		if (Math.abs(list.get(0) - list.get(len - 1)) > num) {
			return false;
		}
		for (int i = 0; i < len - 1; i++) {
			if (list.get(i) == list.get(i + 1)) {
				return false;
			}
		}

		sum = Double.parseDouble(String.valueOf(len * (list.get(0) + list.get(len - 1)) / 2.0));
		if (count != sum) {
			return false;
		}

		return true;
	}

	public static Map<Integer, Long> groupingBy(List<Integer> pCards) {
		Map<Integer, Long> map = pCards.stream().collect(Collectors.groupingBy(p -> p, Collectors.counting()));
		return map;
	}

	/**
	 * 
	 * @param privateCards
	 *            私有牌
	 * @param cardType
	 *            牌类型
	 * @param idx
	 *            位置
	 * @param chiList
	 *            吃列表
	 * @return
	 */
	public static List<Integer> shunZi(List<Integer> pCards, int cardType, int idx, List<Integer> chiList) {
		List<Integer> cardInts = new ArrayList<Integer>();
		// 如果 下标 和 手牌长度一致
		if (idx == pCards.size())
			return chiList;
		// 从指定的下标开始，遍历出所有手牌
		for (int i = idx, size = pCards.size(); i < size; i++) {
			// 如果 手牌中的类型 == 牌的类型
			if (pCards.get(i) == cardType || pCards.get(i) > 39)
				continue;
			// 如果 手牌中类型 不出现重复 并且 记录的牌数 < 2
			if (!cardInts.contains(pCards.get(i)) && cardInts.size() < 2) {
				// 添加不重复的牌
				cardInts.add(pCards.get(i));
				// 如果 记录牌数 == 2 结束循环
			} else if (cardInts.size() == 2)
				break;
		}
		idx++;
		// 如果 记录牌数 == 2
		if (cardInts.size() == 2) {
			// 添加牌
			cardInts.add(cardType);
			// 判断是否顺子
			if (CommMath.isContinuous(cardInts)) {
				// 如果是否有重复的顺子
				if (!chiList.contains(cardInts))
					return cardInts;
				return shunZi(pCards, cardType, idx, chiList);
			}
		}
		return shunZi(pCards, cardType, idx, chiList);
	}

	/**
	 * 数字排序
	 * 
	 * @param list
	 * @param asc
	 *            T 升序（1..2）,F降序（2..1）
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void getSort(List list, boolean asc) {
		// 字符串排序
		Collections.sort(list);
		Collections.sort(list, new Comparator() {
			@Override
			public int compare(Object o1, Object o2) {
				if (asc) {
					return new Integer((Integer) o1).compareTo(new Integer((Integer) o2));
				} else {
					return new Integer((Integer) o2).compareTo(new Integer((Integer) o1));
				}
			}
		});
	}

	/**
	 * 判断是否有重复的元素
	 * 
	 * @param list
	 * @return
	 */
	public static boolean notHasSame(List<? extends Object> list) {
		if (null == list)
			return false;
		return list.size() == new HashSet<Object>(list).size();
	}

}
