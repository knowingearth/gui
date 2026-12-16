package com.y.gui.common.utils;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 限流器
 */
public class SentinelUtil {
    // 资源名：用户、订单、库存等场景可以各定义自己的资源
    private static final String RESOURCE_NAME = "invoiceWriteInRed";

    private static final Integer MAX_QPS = 30;// 每秒放行的请求次数

    /**
     * 初始化限流器
     */
    /*@PostConstruct
    public void initFlowRules() {
        initFlowRule(MAX_QPS);
    }*/

    /**
     * 初始化限流器
     * @param count 每秒允许请求的次数
     */
    private Boolean initFlowRule(Integer count) {
        FlowRule rule = new FlowRule();

        /*
         * 资源名
         */
        rule.setResource(RESOURCE_NAME);
        /*
         * 阈值类型：0 并发线程数，1 QPS（默认）
         * 慢接口用线程数防堆积，快接口用 QPS
         */
        rule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        /*
         * 阈值：
         * QPS模式为每秒请求数，线程数模式为最大并发数
         */
        rule.setCount(count);
        /*
         * 流控效果：
         * 0 快速失败（默认）、1 预热、2 匀速排队、3 预热+匀速排队
         */
        rule.setControlBehavior(RuleConstant.CONTROL_BEHAVIOR_RATE_LIMITER);
        /*
         * 流控模式：
         * 0 直接（默认）、1 关联、2 链路
         * 关联模式需配合 refResource 指定关联资源
         */
        rule.setStrategy(RuleConstant.STRATEGY_DIRECT);
        /*
         * 每个请求排队等待上限（毫秒）：
         * 仅当 controlBehavior 设为 CONTROL_BEHAVIOR_RATE_LIMITER（匀速排队）或 CONTROL_BEHAVIOR_WARM_UP_RATE_LIMITER（预热+排队）时生效，且阈值类型必须是 QPS，线程数模式不生效
         */
        rule.setMaxQueueingTimeMs(1000);// 1秒
        /*
         * 针对来源：
         * default 表示不区分调用来源；
         * 指定 origin 名则只对特定调用方生效；
         * other 表示除指定来源外的其余调用方。
         * 同一资源多条规则生效顺序为：{some_origin_name} > other > default
         */
        rule.setLimitApp(RuleConstant.LIMIT_APP_DEFAULT);

        List<FlowRule> rules = new ArrayList<>();
        rules.add(rule);

        /*
         * loadRules是整体覆盖，不是增量追加。如果需要临时调整某个规则的阈值，需要new个新FlowRule对象重新loadRules，而不是找到指定规则setCount()
         * 1、可以将所有规则声明好后，一次性loadRules()
         * 2、先FlowRuleManager.getRules()，再增量添加新规则后，重新loadRules()
         */
        FlowRuleManager.loadRules(rules);

        return Boolean.TRUE;
    }

    public static void main(String[] args) {
        SentinelUtil s = new SentinelUtil();
        s.initFlowRule(1);// 1秒限流1次


        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            list.add(i);
        }

        while (true) {
            if (list.isEmpty()) {
                break;
            }
            Entry entry = null;
            try {
                entry = SphU.entry(RESOURCE_NAME);// 限流器控制速率
                Integer i = list.remove(list.size() - 1);
                System.out.println(i + ":" + DateUtil.getDateTimeStr(new Date()));
            } catch (BlockException e) {
                System.out.println("未获取到token");
            } finally {
                if (Objects.nonNull(entry)) {
                    entry.exit();
                }
            }
        }
    }
}
