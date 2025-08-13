package com.ddm.common.cenum;

public enum ActivityStatus {
    /**
     * <code>Open = 0;</code>
     *
     * <pre>
     * 0 - 活动开启 - 能参加且显示
     * </pre>
     */
    Open,
    /**
     * <code>Inactive = 1;</code>
     *
     * <pre>
     * 1 - 活动未激活 - 活动的所有事件不触发
     * </pre>
     */
    Inactive,
    /**
     * <code>End = 2;</code>
     *
     * <pre>
     * 2 - 活动结束 - 显示但是已经无法参加
     * </pre>
     */
    End,
    /**
     * <code>Close = 3;</code>
     *
     * <pre>
     * 3 - 活动关闭 - 不能参加且不显示
     * </pre>
     */
    Close,;
}
