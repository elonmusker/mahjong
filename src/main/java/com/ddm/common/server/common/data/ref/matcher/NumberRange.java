package com.ddm.common.server.common.data.ref.matcher;


import com.ddm.common.server.common.CommLogD;
import com.ddm.common.server.common.utils.CommMath;

/**
 * num~num eg:-1~2
 * 
 * /** 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 
 * 
 * @date 2016年1月12日
 */
public class NumberRange {
    int from;
    int to;

    public NumberRange() {
        from = 0;
        to = 0;
    }

    public NumberRange(int f, int t) {
        from = f;
        to = t;
    }

    public boolean within(int r) {
        return (r >= from) && (r <= to || to == -1);
    }

    public static NumberRange parse(String data) {
        NumberRange range = new NumberRange();
        if (data == null || "".equals(data)) {
            range.from = 0;
            range.to = 9999;
        } else {
            range.parseFrom(data);
        }
        return range;
    }

    public int getLow() {
        return from;
    }

    public int getTop() {
        return to;
    }

    public boolean isNarrow() {
        return from == to;
    }

    public void parseFrom(String data) {
        if (data == null) {
            CommLogD.error("NumberRange failed to parse string 'null'");
            return;
        }
        String[] split = data.split("~");
        try {
            if (split.length == 1) {
                from = to = Integer.parseInt(data);
            } else if (split.length == 2) {
                int a = Integer.parseInt(split[0]);
                int b = Integer.parseInt(split[1]);
                from = Math.min(a, b);
                to = Math.max(a, b);
            }
        } catch (Exception e) {
            CommLogD.error("NumberRange failed to parse string '" + data + "'");
            CommLogD.error(e.getMessage(), e);
        }
    }

    public int random() {
        return CommMath.randomInt(from, to);
    }

    @Override
    public String toString() {
        return "[ " + from + " ~ " + to + " ]";
    }
}
