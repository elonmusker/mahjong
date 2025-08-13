package com.ddm.server.business.global.pk.nn;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker;

import java.util.ArrayList;
import java.util.Comparator;

public class NNGameLogic {
	public final static int MAX_COUNT = 5;
	//扑克类型
	public final static int OX_VALUE0		=0;										//混合牌型
	
	public final static int OX_THREE_SAME	=101;									//三条牌型
	public final static int OX_FOURKING		=102;									//天王牌型
	public final static int OX_FIVEKING		=103;									//天王牌型 五张都是10以上
	public final static int OX_FOUR_SAME	=104;									//四条牌型  炸弹
	public final static int OX_FIVE_SMALL   =105;                                	//5小牌
	
	//获取牌值
	public static byte GetCardValue(Byte card){
		return BasePocker.getCardValue(card);
	}
	
	//获取牌颜色
	public static byte GetCardColor(Byte card){
		return BasePocker.getCardColor(card);
	}
	
	//获取类型
	@SuppressWarnings({ "unchecked", "unused" })
	public static int GetCardType( ArrayList<Byte> list)
	{
		GetOxCard(list);
		
		//5小牌
		byte cbCardCount = (byte) list.size();
		byte smallCardNum=0,smallCardSum=0;
		for(int i=0;i<MAX_COUNT;i++)
		{
			
			if(GetCardValue(list.get(i))<5)
			{
				smallCardNum++;
				smallCardSum += GetCardValue(list.get(i));
			}
			else
				break;

		}
		
		if(smallCardSum<=10 && smallCardNum==5)
			return OX_FIVE_SMALL;

		////炸弹牌型
		byte bSameCount = 0;
		ArrayList<Byte> tempCardData = (ArrayList<Byte>) list.clone();

		tempCardData.sort(sorter);
		byte bSecondValue = GetCardValue(tempCardData.get(MAX_COUNT/2));
		for(byte i=0;i<cbCardCount;i++)
		{
			if(bSecondValue == GetCardValue(tempCardData.get(i)))
			{
				bSameCount++;
			}
		}
		if(bSameCount==4)return OX_FOUR_SAME;

		

		byte bKingCount=0,bTenCount=0;
		for(byte i=0;i<cbCardCount;i++)
		{
			if(GetCardValue(list.get(i))>10)
			{
				bKingCount++;
			}
			else if(GetCardValue(list.get(i))==10)
			{
				bTenCount++;
			}
		}
		if(bKingCount==MAX_COUNT) return OX_FIVEKING;


		ArrayList<Byte> bTemp = new ArrayList<Byte>(MAX_COUNT);
		byte bSum=0;
		for (int i=0;i<cbCardCount;i++)
		{
			byte value = GetCardLogicValue(list.get(i));
			bTemp.add(value);
			bSum+=value;
		}

		for (int i=0;i<cbCardCount-1;i++)
		{
			for (int j=i+1;j<cbCardCount;j++)
			{
				if((bSum-bTemp.get(i)-bTemp.get(j))%10==0)
				{	
					int owValue = ((bTemp.get(i)+bTemp.get(j))>10)?(bTemp.get(i)+bTemp.get(j)-10):(bTemp.get(i)+bTemp.get(j));
					return owValue;
				}
			}
		}

		return OX_VALUE0;
	}

	//获取牛牛
	@SuppressWarnings("unchecked")
	public static  boolean GetOxCard(ArrayList<Byte> list)
	{
		ArrayList<Byte> bTemp = new ArrayList<Byte>(list.size());
		ArrayList<Byte> bTempData = (ArrayList<Byte>) list.clone();
		byte bSum=0;
		for (byte i=0;i<list.size();i++)
		{
			bTemp.add(i, GetCardLogicValue(list.get(i)));
			bSum+=bTemp.get(i);
		}

		//查找牛牛
		for (int i=0;i<list.size()-1;i++)
		{
			for (int j=i+1;j<list.size();j++)
			{
				if((bSum-bTemp.get(i)-bTemp.get(j))%10==0)
				{
					int bCount=0;
					for (int k=0;k<list.size();k++)
					{
						if(k!=i && k!=j)
						{
							list.set(bCount++, bTempData.get(k));
						}
					}
					assert(bCount==3);

					list.set(bCount++, bTempData.get(i));
					list.set(bCount++, bTempData.get(j));

					return true;
				}
			}
		}

		return false;
	}

	//逻辑数值
	public static  byte GetCardLogicValue(byte cbCardData)
	{
		//扑克属性
		byte bCardValue=GetCardValue(cbCardData);

		//转换数值
		return (bCardValue>10)?(10):bCardValue;
	}


	
	public static Comparator<Byte> sorter = (left, right) -> {
		byte v1 = NNGameLogic.GetCardValue( left );
		byte v2 = NNGameLogic.GetCardValue( right );
		if (v1 == v2)
		{
			return NNGameLogic.GetCardColor( right ) - NNGameLogic.GetCardColor( left ) ;
		}
		return  v2 -  v1;
	};
	
	@SuppressWarnings("unchecked")
	public static  boolean CompareCard( ArrayList<Byte> cbLeftData,  ArrayList<Byte> cbRightData)
	{
		if (cbLeftData.size() < 3 || cbLeftData.size() > MAX_COUNT)
		{
			return false;
		}
		//这里先进行倍数比较
		int leftType = NNGameLogic.GetCardType(cbLeftData);
		int RightType = NNGameLogic.GetCardType(cbRightData);

		

		if(leftType!=RightType)
			return leftType > RightType;

	  
		ArrayList<Byte> tempLeftData = (ArrayList<Byte>) cbLeftData.clone() ;
		ArrayList<Byte> tempRightData = (ArrayList<Byte>) cbRightData.clone();
		
		tempLeftData.sort(sorter);
		tempRightData.sort(sorter);

		byte cbLeftMaxValue= NNGameLogic.GetCardValue(tempLeftData.get(0));
		byte cbRightMaxValue= NNGameLogic.GetCardValue(tempRightData.get(0));
		if( cbLeftMaxValue != cbRightMaxValue ) {
			return cbLeftMaxValue > cbRightMaxValue;
		}
		//比较颜色
		return GetCardColor(tempLeftData.get(0)) > GetCardColor(tempRightData.get(0));
	}
}
