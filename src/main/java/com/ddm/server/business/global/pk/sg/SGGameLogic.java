package com.ddm.server.business.global.pk.sg;

import com.ddm.common.proto.c2s.cclass.common.pocker.BasePocker;

import java.util.ArrayList;
import java.util.Comparator;

public class SGGameLogic {
	public final static int MAX_COUNT = 3;
	//扑克类型
	public final static int SG_VALUE0		=0;						//混合牌型-单牌
	
	public final static int SG_SINGLESG		=101;					//单公
	public final static int SG_TWOSG		=102;					//双公
	public final static int SG_SG			=103;					//混三公
	public final static int SG_MINSG		=104;					//小三公
	public final static int SG_MAXSG		=105;					//大三公
	public final static int SG_MAXNINE		=106;					//爆九
	
	public final static byte THREEVALUE		=0x03;					//三的值
	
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
		//5小牌
		byte cbCardCount = (byte) list.size();
		byte smallCardNum=0,smallCardSum=0;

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
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) == GetCardValue(THREEVALUE)) return SG_MAXNINE;
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) > 10)return SG_MAXSG;
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) <= 10)return SG_MINSG;
		

		byte bKingCount=0,bTenCount=0;
		for(byte i=0;i<cbCardCount;i++)
		{
			if(GetCardValue(list.get(i))>10)
			{
				bKingCount++;
			}
		}
		if(bKingCount==MAX_COUNT) return SG_SG;
		if(bKingCount==MAX_COUNT - 1) return SG_TWOSG;
		if(bKingCount==MAX_COUNT - 2) return SG_SINGLESG;

//		ArrayList<Byte> bTemp = new ArrayList<Byte>(MAX_COUNT);
//		byte bSum=0;
//		for (int i=0;i<cbCardCount;i++)
//		{
//			byte value = GetCardLogicValue(list.get(i));
//			bTemp.add(value);
//			bSum+=value;
//		}
		return SG_VALUE0;
	}
	
	//获取类型
	@SuppressWarnings({ "unchecked", "unused" })
	public static int GetCardTypeEx( ArrayList<Byte> list)
	{
		//5小牌
		byte cbCardCount = (byte) list.size();
		byte smallCardNum=0,smallCardSum=0;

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
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) == GetCardValue(THREEVALUE)) return SG_MAXNINE;
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) > 10)return SG_MAXSG;
		if(bSameCount==MAX_COUNT && GetCardValue(tempCardData.get(MAX_COUNT/2)) <= 10)return SG_MINSG;
		

		byte bKingCount=0,bTenCount=0;
		for(byte i=0;i<cbCardCount;i++)
		{
			if(GetCardValue(list.get(i))>10)
			{
				bKingCount++;
			}
		}
		if(bKingCount==MAX_COUNT) return SG_SG;
//		if(bKingCount==MAX_COUNT - 1) return SG_TWOSG;
//		if(bKingCount==MAX_COUNT - 2) return SG_SINGLESG;

		ArrayList<Byte> bTemp = new ArrayList<Byte>(MAX_COUNT);
		byte bSum=0;
		for (int i=0;i<cbCardCount;i++)
		{
			byte value = GetCardLogicValue(list.get(i));
			bTemp.add(value);
			bSum+=value;
		}
		return bSum%10;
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
		byte v1 = SGGameLogic.GetCardValue( left );
		byte v2 = SGGameLogic.GetCardValue( right );
		if (v1 == v2)
		{
			return SGGameLogic.GetCardColor( right ) - SGGameLogic.GetCardColor( left ) ;
		}
		return  v2 -  v1;
	};
	
	@SuppressWarnings("unchecked")
	public static  boolean CompareCard( ArrayList<Byte> cbLeftData,  ArrayList<Byte> cbRightData)
	{
		if (cbLeftData.size() != MAX_COUNT)
		{
			return false;
		}
		//这里先进行倍数比较
		int leftType = SGGameLogic.GetCardTypeEx(cbLeftData);
		int RightType = SGGameLogic.GetCardTypeEx(cbRightData);

		

		if(leftType!=RightType)
			return leftType > RightType;

	  
		byte leftKingCount=0,rightTenCount=0;
		for(byte i=0;i<MAX_COUNT;i++)
		{
			if(GetCardValue(cbLeftData.get(i))>10)
			{
				leftKingCount++;
			}
			if(GetCardValue(cbRightData.get(i))>10)
			{
				rightTenCount++;
			}
		}
		
		if(leftKingCount != rightTenCount)
			return leftKingCount > rightTenCount;
			
		ArrayList<Byte> tempLeftData = (ArrayList<Byte>) cbLeftData.clone() ;
		ArrayList<Byte> tempRightData = (ArrayList<Byte>) cbRightData.clone();
		
		tempLeftData.sort(sorter);
		tempRightData.sort(sorter);

		byte cbLeftMaxValue= SGGameLogic.GetCardValue(tempLeftData.get(0));
		byte cbRightMaxValue= SGGameLogic.GetCardValue(tempRightData.get(0));
		if( cbLeftMaxValue != cbRightMaxValue ) {
			return cbLeftMaxValue > cbRightMaxValue;
		}
		//比较颜色
		return GetCardColor(tempLeftData.get(0)) > GetCardColor(tempRightData.get(0));
	}
}
