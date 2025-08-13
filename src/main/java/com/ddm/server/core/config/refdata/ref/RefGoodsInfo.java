package com.ddm.server.core.config.refdata.ref;

import com.ddm.common.cenum.ConstEnum;
import com.ddm.common.cenum.ConstEnum.DiscountType;
import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.data.RefAssert;
import com.ddm.common.server.common.data.RefContainer;
import com.ddm.common.server.common.data.RefField;
import com.ddm.common.server.common.utils.CommString;
import com.ddm.server.core.config.refdata.RefDataMgr;

import java.util.List;

public class RefGoodsInfo extends RefBaseGame {
    @RefField(iskey = true)
    public long ID; // 唯一标识
    public int UniformID; // 商品UnformId
    public DiscountType DiscountType; // 货物折扣类型
    public List<Integer> CostWeight; // 消费类型权重
    public List<String> CostUniformId; // 消费的UniformID
    public List<String> Price; // 货物单价列表
    public List<String> Discount; // 折扣后价格
    public int TimeLimit; // 时间限制, 单位秒, 无限时间填0

//     /**
//     * 计算货物数量
//     *
//     * @param count
//     * @return
//     */
//     public int getGoodsCount(int count) {
//     RefUniformItem uniformItem = RefDataMgr.get(RefUniformItem.class, UniformID);
//     if (uniformItem == null) {
//     return count;
//     }
//     RefRandomCount randomCount = null;
//     for (RefRandomCount c : RefDataMgr.getAll(RefRandomCount.class).values()) {
//     if (c.SystemType == SystemType.SecretStore && uniformItem.ItemType == c.ItemType) {
//     randomCount = c;
//     break;
//     }
//     }
//     if (randomCount == null) {
//     return count;
//     }
//     // 权重长度
//     int lengh = Math.min(count, randomCount.Count.size());
//     // 权重列表
//     List<Integer> weightList = randomCount.Weight.subList(0, lengh);
//     // 数量列表
//     List<Integer> countList = randomCount.Count.subList(0, lengh);
//     // 随机取量
//     return CommMath.getRandomValue(weightList, countList);
//     }
    

    @Override
    public boolean Assert() {
        if (this.DiscountType == null) {
            this.DiscountType = ConstEnum.DiscountType.None;
        }
        if (Discount == null || Discount.size() == 0) {
            this.Discount = this.Price;
        }
        if (!RefAssert.inRef(this.UniformID, RefUniformItem.class)) {
            return false;
        }
        if (!RefAssert.listSize(CostWeight, CostUniformId, Price, Discount)) {
            return false;
        }
        if (this.CostUniformId != null) {
            for (String costs : this.CostUniformId) {
                List<Integer> list = CommString.getIntegerList(costs, "&");
                for (int uniformId : list) {
                    if (RefDataMgr.get(RefUniformItem.class, uniformId) == null) {
                        CommLogD.error("表GoodsInfo中ID={}的CostUniformId={}中的数值在物品总表UniformItem中无定义", this.ID, this.CostUniformId);
                        return false;
                    }
                }
            }
        }
        for (int index = 0; index < this.CostUniformId.size(); index++) {
            List<Integer> costs = CommString.getIntegerList(this.CostUniformId.get(index), "&");
            List<Integer> prices = CommString.getIntegerList(this.Price.get(index), "&");
            if (costs.size() != prices.size()) {
                CommLogD.error("表GoodsInfo中ID={}的CostUniformId={}和Price={}配置长度不一致", this.ID, this.CostUniformId, this.Price);
                return false;
            }
            if (this.Discount != null && this.Discount.size() > 0) {
                List<Integer> discounts = CommString.getIntegerList(this.Discount.get(index), "&");
                if (costs.size() != discounts.size()) {
                    CommLogD.error("表GoodsInfo中ID={}的Price={}和Discount={}配置长度不一致", this.ID, this.Price, this.Discount);
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean AssertAll(RefContainer<?> all) {
        return true;
    }
}
