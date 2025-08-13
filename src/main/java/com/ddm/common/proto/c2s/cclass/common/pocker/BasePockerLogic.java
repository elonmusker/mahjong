package com.ddm.common.proto.c2s.cclass.common.pocker;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

public class BasePockerLogic extends BasePocker {
	/**
	 * 排序 大到小
	 */
	public static Comparator<Byte> sorter = (left, right) -> {
		byte v1 = getCardValue( left );
		byte v2 = getCardValue( right );
		if (v1 == v2)
		{
			return getCardColor( right ) - getCardColor( left ) ;
		}
		return  v2 -  v1;
	};

	/**
	 *  pockerType 获取对子 获取三条 获取四张一样 （炸弹）
	 * inList 传入数组
	 * outList 返回的对子数组
	 *return 数量
	*/
	public static int  getSameCardByType(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList, PockerValueType pockerType){
		int count  = 0;

		ArrayList<Byte> valueList = sort(inList, false);
		for(int i = 0 ; i < valueList.size(); i++){
			ArrayList<Byte> temp = new ArrayList<Byte>(4);
			byte tmp = valueList.get(i);
			//获取对子
			if( (i+1 < valueList.size() )
					&& PockerValueType.POCKER_VALUE_TYPE_SUB == pockerType
					&& getCardValue(tmp) == getCardValue(valueList.get(i+1))){
				temp.add(tmp);
				temp.add(valueList.get(i+1));
				outList.add((ArrayList<Byte>) temp.clone());
				temp.clear();
				i++;
				count++;
			//获取三条
			}else if( (i+2 < valueList.size() )
					&& (PockerValueType.POCKER_VALUE_TYPE_THREE == pockerType )
					&& (getCardValue(tmp) == getCardValue(valueList.get(i+1)))
					&& (getCardValue(tmp) == getCardValue(valueList.get(i+2)))){
				temp.add(tmp);
				temp.add(valueList.get(i+1));
				temp.add(valueList.get(i+2));
				outList.add((ArrayList<Byte>) temp.clone());
				temp.clear();
				i += 2;
				count++;
			//获取四张一样 （炸弹）
			}else if( (i+3 < valueList.size() )
					&&  (PockerValueType.POCKER_VALUE_TYPE_BOMB == pockerType )){
				temp.add(tmp);
				while (i+1 < valueList.size() &&  getCardValue(tmp) == getCardValue(valueList.get(i+1))) {
					temp.add(valueList.get(i+1));
					i++;
				}
				if (temp.size() >= PockerValueType.POCKER_VALUE_TYPE_BOMB.value() + 1) {
					outList.add((ArrayList<Byte>) temp.clone());
					count++;
				}
				temp.clear();
			}
		}

		return count;
	}

	/**
	 *  pockerType 获取对子 获取三条 获取四张一样 （炸弹）
	 * inList 传入数组
	 * outList 返回的对子数组
	 *return 数量
	*/
	public static int  getSameCardByTypeEx(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList, PockerValueType pockerType){
		int count  = 0;

		ArrayList<Byte> valueList = sort(inList, false);
		
		for(int i = 0 ; i < valueList.size(); i++){
			ArrayList<Byte> temp = new ArrayList<Byte>(4);
			byte tmp = valueList.get(i);
			//获取单张
			if (PockerValueType.POCKER_VALUE_TYPE_SINGLE == pockerType
					&& (valueList.size() > i + 1 && getCardValue(tmp) != getCardValue(valueList.get(i+1))  || i+1 >= valueList.size() )) {
				temp.add(tmp);
				outList.add((ArrayList<Byte>) temp.clone());
				count++;
			}
			//获取对子
			else if( (i+1 < valueList.size() )
					&& PockerValueType.POCKER_VALUE_TYPE_SUB == pockerType
					&& getCardValue(tmp) == getCardValue(valueList.get(i+1))
					&& (valueList.size() > i + 2 && getCardValue(tmp) != getCardValue(valueList.get(i+2))  || i+2 >= valueList.size() ) ){
				temp.add(tmp);
				temp.add(valueList.get(i+1));
				outList.add((ArrayList<Byte>) temp.clone());
				temp.clear();
				i++;
				count++;
			//获取三条
			}else if( (i+2 < valueList.size() )
					&& (PockerValueType.POCKER_VALUE_TYPE_THREE == pockerType )
					&& (getCardValue(tmp) == getCardValue(valueList.get(i+1)))
					&& (getCardValue(tmp) == getCardValue(valueList.get(i+2)))
					&& (valueList.size() > i + 3 && getCardValue(tmp) != getCardValue(valueList.get(i+3))  || i+3 >= valueList.size() ) ){
				temp.add(tmp);
				temp.add(valueList.get(i+1));
				temp.add(valueList.get(i+2));
				outList.add((ArrayList<Byte>) temp.clone());
				temp.clear();
				i += 2;
				count++;
			//获取四张一样 （炸弹）
			}else if( (i+3 < valueList.size() )
					&&  (PockerValueType.POCKER_VALUE_TYPE_BOMB == pockerType ) ){
				temp.add(tmp);
				while (i+1 < valueList.size() &&  getCardValue(tmp) == getCardValue(valueList.get(i+1))) {
					temp.add(valueList.get(i+1));
					i++;
				}
				if (temp.size() >= PockerValueType.POCKER_VALUE_TYPE_BOMB.value() + 1) {
					outList.add((ArrayList<Byte>) temp.clone());
					temp.clear();
					count++;
				}
			}
		}

		return count;
	}
	
	
	/**
	 *  pockerType 获取对子 获取三条 获取四张一样 （炸弹）
	 * inList 传入数组
	 * outList 返回的对子数组
	 *return 数量
	*/
	public static int  getSameCardByType(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList){
		int count  = 0;

		ArrayList<Byte> valueList = sort(inList, false);
		int size = inList.size();
		
		for(int i = 0 ; i < size; i++){
			if(i >= valueList.size()) continue;
			byte tmp = valueList.get(i);
			ArrayList<Byte> tempList = getSameCard(valueList, tmp, true);
			outList.add(tempList);
			valueList.removeAll(tempList);
			count++;
		}
		outList.sort(Comparator.comparingInt(ArrayList::size));
		return count;
	}

	/**
	 * 获取顺子
	 * 	inList 传入数组
	 * 	outList 返回的对子数组
	 *	return 数量
	 * **/
	public static int getShunZi(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList){
		int count = 0, idx = 0;

		ArrayList<Byte> valueList = deleteValueEqual(inList);
		System.out.printf("%s", valueList.toString());
		ArrayList<Byte> temp = new ArrayList<Byte>(5);
		for(int i = 0 ; i < valueList.size(); i++){
			temp.add(valueList.get(i));
			if(idx == 0){
				idx++;
				continue;
			}
			if(i == valueList.size() - 1)
			{
				if(temp.size() >= MIN_FLUSH_COUNT){
					outList.add((ArrayList<Byte>) temp.clone());
					count++;
				}
				continue;
			}
			if(Math.abs(getCardValue(temp.get(idx)) - getCardValue(temp.get(idx-1))) == 1   ){
				idx++;
			}else{
				if(temp.size() >= MIN_FLUSH_COUNT){
					temp.remove(idx);
					outList.add((ArrayList<Byte>) temp.clone());
					temp.clear();
					count++;
					idx = 0;
					i--;
				}else{
					idx = 0;
				}
			}
		}
		return count;
	}

	/**
	 * 获取顺子  不重复 固定长度
	 * 	inList 传入数组
	 * 	outList 返回的对子数组
	 *	return 数量
	 * **/
	public static int getShunZiEx(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList, int Count){
		ArrayList<Byte> valueList = deleteValueEqual(inList);
		//System.out.printf("%s", valueList.toString());

		for(int i = 0 ; i <= valueList.size() - Count; i++){
			ArrayList<Byte> temp = new ArrayList<Byte>(Count);
			Byte value = valueList.get(i);
			temp.add(value);
			for(int j = 1; j < Count; j++){
				if(Math.abs(getCardValue(valueList.get(i+j)) - getCardValue(valueList.get(i+j-1))) != 1  ){
					break;
				}
				temp.add(valueList.get(i+j));
			}
			if(temp.size() != Count){
				continue;
			}
			outList.add(temp);
		}
		return outList.size();
	}

	/**
	 * 获取同花顺子
	 * 	inList 传入数组
	 * 	outList 返回的对子数组
	 *	return 数量
	 * **/
	public static int getTongHuaShun(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList){
		int count = 0, idx = 0;
		outList.clear();
		ArrayList<Byte> valueList = sort(inList, true);
		ArrayList<Byte> temp = new ArrayList<Byte>(8);
		for(int i = 0 ; i < valueList.size(); i++){
			temp.add(valueList.get(i) );
			if(idx == 0){
				idx++;
				continue;
			}
			if(Math.abs(getCardValue(temp.get(idx)) - getCardValue(temp.get(idx-1))) == 1
					&& getCardColor(temp.get(idx)) == getCardColor(temp.get(idx-1))) {
				idx++;
			}else{
				if(temp.size() >= MIN_FLUSH_COUNT){
					temp.remove(idx);
					outList.add((ArrayList<Byte>) temp.clone());
					temp.clear();
					count++;
					idx = 0;
					i--;
				}else{
					idx = 0;
				}
			}
		}
		return count;
	}

	/**
	 * 获取同花
	 * 	inList 传入数组
	 * 	outList 返回的对子数组
	 *	return 数量
	 * **/
	public static int getTongHua(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList){
		int count = 0, idx = 0;

		ArrayList<Byte> valueList = sort(inList, true);
		ArrayList<Byte> temp = new ArrayList<Byte>(8);
		for(int i = 0 ; i < valueList.size(); i++){
			temp.add(valueList.get(i));
			if(idx == 0){
				idx++;
				continue;
			}
			if(i == valueList.size() - 1 ){
				outList.add((ArrayList<Byte>) temp.clone());
				count++;
				continue;
			}
			if(getCardColor(temp.get(idx)) == getCardColor(temp.get(idx-1) )){
				idx++;
			}else{
				temp.remove(idx);
				outList.add((ArrayList<Byte>) temp.clone());
				temp.clear();
				i--;
				count++;
				idx = 0;
			}
		}
		return count;
	}

	/*
	 * 去掉相同值的牌
	 * */
	public static ArrayList<Byte> deleteValueEqual(ArrayList<Byte> pockerList){
		ArrayList<Byte> List =  sort(pockerList, false);
		ArrayList<Byte> outList = new ArrayList<Byte>();
		for(int i = 0 ; i < List.size(); i++){
			outList.add( List.get(i));
			while(i < List.size() - 1  && getCardValue(List.get(i)) == getCardValue(List.get(i+1)) ){
				i++;
			}
		}

		return outList;
	}


	/**
	 * 某一张牌的个数
	 * */
	public static int  getCardCount(ArrayList<Byte> cardList, byte card, boolean isValueEqual ) {
		int count = 0;
		try {

			int num = cardList.size();
			for (int i = 0; i < num ; i++) {
				if(i >= cardList.size()) {
					continue;
				}
				Byte byte1 =  cardList.get(i);
				if(isValueEqual && BasePocker.getCardValue(byte1) == BasePocker.getCardValue(card)){
					count++;
				}else if (!isValueEqual && byte1 == card) {
					count++;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			return count;
		}

	}

	/*
	 * 删除某一张牌
	 * */
	public static int  deleteSameCard(ArrayList<Byte> cardList, byte card, boolean isValueEqual ) {
		int count = 0;
		for (int i = 0 ; i < cardList.size();  ) {
			if(isValueEqual && BasePocker.getCardValue(cardList.get(i)) == BasePocker.getCardValue(card)){
				count++;
				cardList.remove(i);
			}else if (!isValueEqual && cardList.get(i) == card) {
				count++;
				cardList.remove(i);
			}else{
				i++;
			}
		}
		return count;
	}

	/**
	 * 获取相同的牌
	 * */
	public static ArrayList<Byte>  getSameCard(ArrayList<Byte> cardList, byte card, boolean isValueEqual ) {
		ArrayList<Byte>  temp = new ArrayList<Byte>();
		for (int i = 0 ; i < cardList.size(); i++ ) {
			if(isValueEqual && BasePocker.getCardValue(cardList.get(i)) == BasePocker.getCardValue(card)){
				temp.add(cardList.get(i));
			}else if (!isValueEqual && cardList.get(i) == card) {
				temp.add(cardList.get(i));
			}
		}
		return temp;
	}

	/**
	 * 获取固定长度的顺子  比如 3456789 获取固定长度为5 有数字34567 45678 56789
	 *	inList 传入数组
	 * 	outList 返回的对子数组
	 * 	count 固定长度
	 *	return 数量
	 * */
	public static int getShunZiByCount(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList, int Count){
		ArrayList<Byte> list =  sort(inList, false);
		ArrayList< ArrayList<Byte> > equallist = new ArrayList< ArrayList<Byte> >();
		getPockerEqualValue(equallist, list);
		ArrayList< ArrayList<Byte> > tempList = new ArrayList< ArrayList<Byte> >(ONE_COLOR_POCKER_COUNT);
		getShunZiEx(tempList, list, Count);

		for(int i = 0; i < tempList.size(); i++){
			ArrayList<Byte> temp = tempList.get(i);
			ArrayList< ArrayList<Byte> > tempShunZilist =  new ArrayList< ArrayList<Byte> >(ONE_COLOR_POCKER_COUNT);
			tempShunZilist.add((ArrayList<Byte>) temp.clone());
			for(int j = 0; j < Count; j++){
				int num = tempShunZilist.size();
				Byte value = temp.get(j);
				ArrayList<Byte> equal = getSameCard(list, getCardValue(value), true);
 				if(null == equal || (null != equal && equal.size() == 0)){
					continue;
				}
				for(int k = 0; k < num; k++){
					ArrayList<Byte> tmp = (ArrayList<Byte>) tempShunZilist.get(k).clone();
					for(int h = 0; h < equal.size(); h++){
						if(equal.get(h) == value || equal.get(h) == null){
							continue;
						}
						tmp.set(j, equal.get(h));
						tempShunZilist.add((ArrayList<Byte>) tmp.clone());
					}
				}
			}
			outList.addAll(tempShunZilist);
		}

		//System.out.print("outList:");
		print( outList);
		//System.out.print("outList:\n");

		rechecking(outList);
		return outList.size();
	}

	/**
	 * 查找重复的
	 * @param outList
	 */
	public static void rechecking(ArrayList< ArrayList<Byte> > outList){
		for(int i = 0; i < outList.size() ; i++ ){
			ArrayList<Byte>  tempList = outList.remove(i);
			if(!outList.contains(tempList)){
				outList.add(tempList);
			}else{
				System.out.printf("重复 %s", tempList);
			}
		}
	}

	public static void recursionAdd(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> list, int  Count){
		ArrayList< ArrayList<Byte> > tempList = new ArrayList< ArrayList<Byte> >();
		tempList.add((ArrayList<Byte>) outList.clone());
		for(int i = 0; i < tempList.size(); i++){
			ArrayList<Byte> needList = tempList.get(i);
			outList.add((ArrayList<Byte>) needList.clone());

			for(int j = 0; j < Count; j++){
				Byte value = needList.get(j);
				for(int k = 0; k < list.size(); k++){
					Byte temp = list.get(k);
					if(getCardValue(value) == getCardValue(temp) && value != temp){
						needList.set(j, temp);
						outList.add((ArrayList<Byte>) needList.clone());

					}
				}
			}
		}
		recursionAdd(outList, list, Count);
	}

	/**
	 *  相同的牌放到一个数组中
	 * inList 传入数组
	 * outList 返回的对子数组
	 *return 数量
	*/
	public static int  getPockerEqualValue(ArrayList< ArrayList<Byte> > outList, ArrayList<Byte> inList){
		int count  = 0;

		ArrayList<Byte> valueList = sort(inList, false);

		for(int i = 0 ; i < valueList.size();){
			byte tmp = valueList.get(i);
			int num = getCardCount(valueList, valueList.get(i), true);
			if(num <= 1) {
				i++;
				continue;
			}
			ArrayList<Byte> tempList = new ArrayList<Byte>();
			for (int j = 0; j < num; j++) {
				byte card = 0;
				if(i+j < valueList.size()) {
					card = valueList.get(i+j);
				}else{
					//todo CommLog 实现
					//CommLog.error("getPockerEqualValue i="+i+",j="+j+",size="+valueList.size()+",card="+valueList.get(i));
				}
				if(card <= 0) {
					continue;
				}
				tempList.add(card);
			}
			i += num;
			count++;
			outList.add(tempList);
		}
		return count;
	}

	/**
	 * 排序
	 *  flag 是否加入花色排序 true:按花色 false：不按花色
	 *  return 返回的排序后的数组
	 * */
	public static ArrayList<Byte> sort(ArrayList<Byte> pockerList, boolean flag){
		ArrayList<Byte> outList = (ArrayList<Byte>) pockerList.clone();
		for(int i = 0; i < outList.size() -1; i++){
			for(int j = 0; j < outList.size() - 1 - i; j++){
				Byte byte2 = outList.get(j+1);
				Byte byte1 = outList.get(j);
				Byte temp = byte1;
				if(flag){
					if(getCardColor(byte1) != getCardColor(byte2)){
						if(getCardColor(byte1) > getCardColor(byte2)){
							outList.set(j, byte2);
							outList.set(j+1, temp);
						}
					}else{
						if(getCardValue(byte1) > getCardValue(byte2)){
							outList.set(j, byte2);
							outList.set(j+1, temp);
						}
					}
				}else{
					if(getCardValue(byte1) != getCardValue(byte2)){
						if(getCardValue(byte1) > getCardValue(byte2)){
							outList.set(j, byte2);
							outList.set(j+1, temp);
						}
					}else{
						if(getCardColor(byte1) > getCardColor(byte2)){
							outList.set(j, byte2);
							outList.set(j+1, temp);
						}
					}
				}
			}
		}
		return outList;
	}

	/**
	 * 获取乱牌
	 * normalcount 加几幅普通牌
	 * trumpCount 带几对大小王
	 * */
	public static ArrayList<Byte> getRandomPockerList(int normalCount  , int trumpCount , PockerListType pocketListType){
		int total = MAX_NORMAL_POCKER * normalCount + trumpCount * MAX_TRUMP_POCKER;
		ArrayList<Byte> list = new ArrayList<Byte>(total);
		for(int i = 0; i  < normalCount ; i++){
			if(PockerListType.POCKERLISTTYPE_AFIRST == pocketListType) {
				list.addAll(Arrays.asList(PockerList_AFirst));
			}else	if(PockerListType.POCKERLISTTYPE_AEND == pocketListType) {
					list.addAll(Arrays.asList(PockerList_AEnd));
			} else {
				list.addAll(Arrays.asList(PockerList_TWOEnd));
			}
		}
		for(int i = 0; i  < trumpCount ; i++){
			list.addAll(Arrays.asList(Trump_PockerList));
		}
		Collections.shuffle(list);
		return list;
	}

	/**
	 *获取赖子
	 * **/
	public static byte getRandomRazz(PockerListType pocketListType){
		int index = (int) (Math.random() * ONE_COLOR_POCKER_COUNT );
		byte cardValue = -1;
		if(PockerListType.POCKERLISTTYPE_AFIRST == pocketListType) {
			cardValue = BasePocker.getCardValue(PockerList_AFirst[index]);
		}else	if(PockerListType.POCKERLISTTYPE_AEND == pocketListType) {
			cardValue = BasePocker.getCardValue(PockerList_AEnd[index]);
		} else {
			cardValue = BasePocker.getCardValue(PockerList_TWOEnd[index]);
		}
		return cardValue;
	}

	/**
	 * 打印二维数组
	 * */
	public static void print(ArrayList< ArrayList<Byte> > list){
		System.out.print("ArrayList< ArrayList<Byte> > start list:");
		for(int i = 0 ; i < list.size(); i++ ){
			System.out.print(list.get(i).toString());
			System.out.print(" \n");
		}
		System.out.print(" \n");
	}

//	public static void permutateSequence(char[] strArrs,int i){
//        char temp;
//        if(strArrs==null||i>strArrs.length||i<0){
//            return;
//        }
//        else if(i==strArrs.length){
//           System.out.println(strArrs);
//       }
//       else{
//           for(int j=i;j<strArrs.length;j++){
//               temp = strArrs[j];//
//               strArrs[j] = strArrs[i];
//               strArrs[i] = temp;
//               permutateSequence(strArrs, i+1);
//               temp = strArrs[j];//
//               strArrs[j] = strArrs[i];
//               strArrs[i] = temp;
//           }
//       }
//   }


	//debug
	public static void main(String[] agrs) {
//		ArrayList<Byte> list = getRandomPockerList(1, 0, false);
//		System.out.printf("list=%s \n", list.toString());
//		System.out.print("\n");
//
//		//char strArrs[] = {'d', 'a', 'c', 'e'};
//        //permutateSequence(strArrs, 0);
//		Byte[] list1 = {0x02, 0x12,  0x03, 0x13,  0x04, 0x14, 0x24, 0x05, 0x15, 0x06, 0x16, 0x07, 0x17};
//		list.clear();
//		list.addAll(Arrays.asList(list1));
//		System.out.printf("list=%s \n", list.toString());
//		System.out.print("\n");
//		ArrayList< ArrayList<Byte> > outList = new ArrayList< ArrayList<Byte> >(ONE_COLOR_POCKER_COUNT);
//		getShunZiByCount(outList, list, 5);
//		print( outList);
//		System.out.print("\n");
//		outList.clear();
//		getShunZi(outList, list);
//		print( outList);
//		System.out.print("\n");
//		outList.clear();
//		getFlush(outList, list);
//		print( outList);
//		System.out.print("\n");
//		outList.clear();
//		getPockerValueType(outList, list, PockerValueType.POCKER_VALUE_TYPE_BOMB);
//		print( outList);
//		System.out.print("\n");
//		outList.clear();
//		getPockerValueType(outList, list, PockerValueType.POCKER_VALUE_TYPE_THREE);
//		print( outList);
//		System.out.print("\n");
//		outList.clear();
//		getPockerValueType(outList, list, PockerValueType.POCKER_VALUE_TYPE_SUB);
//		print( outList);
//		System.out.print("\n");
	}
}
