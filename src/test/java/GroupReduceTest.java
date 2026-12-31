import com.github.underscore.U;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
class GroupReduceTest {
    // 用自己的代码替换等号右边的 abort(...)，保留断言。
    // 第 1~3 题用 groupingBy，第 4~6 题用 reduce，第 7~10 题练习订单分组和统计。
    // 也可以尝试用 underscore-java 的 U.groupBy 和 U.reduce 重写。

    private final List<Order> orders = List.of(
            new Order(1, "杭州", "图书", 40, "PAID"),
            new Order(2, "上海", "数码", 500, "CANCELLED"),
            new Order(3, "杭州", "数码", 300, "PAID"),
            new Order(4, "上海", "图书", 25, "PAID"),
            new Order(5, "杭州", "图书", 90, "REFUNDED"),
            new Order(6, "上海", "食品", 30, "PAID")
    );

    @Test
    @DisplayName("01 按单词长度分组，保留重复项和组内原顺序")
    void test01() {
        List<String> words = List.of("java", "js", "go", "vue", "java");
        // Java Stream：每个单词的长度就是分组的键。
        Map<Integer, List<String>> streamResult = words.stream()
                .collect(Collectors.groupingBy(item -> item.length()));

        // underscore-java：第一个参数是集合，第二个参数是分组规则。
        Map<Integer, List<String>> libraryResult = U.groupBy(words, item -> item.length());

        log.info("Stream = {}", streamResult);
        log.info("underscore-java = {}", libraryResult);
        Map<Integer, List<String>> expected = Map.of(
                2, List.of("js", "go"), 3, List.of("vue"), 4, List.of("java", "java"));
        assertEquals(expected, streamResult);
        assertEquals(expected, libraryResult);
    }

    @Test
    @DisplayName("02 按奇偶分组，键为“奇数”和“偶数”，保留组内原顺序")
    void test02() {
        List<Integer> numbers = List.of(3, 0, -5, 8, 7, -2);
        // 负奇数的余数是 -1，所以只判断余数是否为 0。
        Map<String, List<Integer>> streamResult = numbers.stream()
                .collect(Collectors.groupingBy(item -> item % 2 == 0 ? "偶数" : "奇数"));
        Map<String, List<Integer>> libraryResult = U.groupBy(numbers,
                item -> item % 2 == 0 ? "偶数" : "奇数");
        Map<String, List<Integer>> data = numbers.stream().collect(Collectors.groupingBy(item -> item % 2 == 0 ? "'偶数'" : "'奇数'"));

        log.info("data = {}", data);
        log.info("Stream = {}", streamResult);
        log.info("underscore-java = {}", libraryResult);
        Map<String, List<Integer>> expected = Map.of("奇数", List.of(3, -5, 7), "偶数", List.of(0, 8, -2));
        assertEquals(expected, streamResult);
        assertEquals(expected, libraryResult);
    }

    @Test
    @DisplayName("03 统计每种水果出现的次数，使用 Long 保存次数")
    void test03() {
        List<String> fruits = List.of("苹果", "梨", "梨", "苹果", "橙子", "梨");
        Map<String, Long> result = fruits.stream()
                .collect(Collectors.groupingBy(item -> item, Collectors.counting()));
        log.info("第 03 题结果 = {}", result);
        assertEquals(Map.of("苹果", 2L, "梨", 3L, "橙子", 1L), result);
    }

    @Test
    @DisplayName("04 用 reduce 计算当天净收入，负数代表退款")
    void test04() {
        List<Integer> amounts = List.of(120, -30, 60, -10);
        int result = amounts.stream().reduce(0, (acc, item) -> acc + item);
        log.info("第 04 题结果 = {}", result);
        assertEquals(140, result);
    }

    @Test
    @DisplayName("05 用 reduce 求所有数字的乘积")
    void test05() {
        List<Integer> numbers = List.of(2, 3, -4, 5);
        int result = numbers.stream().reduce(1, (acc, item) -> acc * item);
        ;
        log.info("第 05 题结果 = {}", result);
        assertEquals(-120, result);
    }

    @Test
    @DisplayName("06 用不带初始值的 reduce 求最大值，空列表应得到 Optional.empty()")
    void test06() {
        checkMax(List.of(-8, -3, -12), Optional.of(-3));
        checkMax(List.of(), Optional.empty());
    }

    private void checkMax(List<Integer> numbers, Optional<Integer> expected) {
        Optional<Integer> result = numbers.stream().reduce((acc, item) -> Math.max(acc, item));
        log.info("第 06 题结果 = {}", result);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("07 按城市分组，列出每个城市的订单编号，保持原顺序")
    void test07() {
        Map<String, List<Integer>> result = orders.stream()
                .collect(Collectors.groupingBy(item -> item.getCity(), Collectors.mapping(item -> item.getId(), Collectors.toList())));
        // underscore-java：先按城市分组，再把每组订单转换成编号列表。
        Map<String, List<Order>> groups = U.groupBy(orders, item -> item.getCity());
        Map<String, List<Integer>> libraryResult = new HashMap<>();
        groups.forEach((city, cityOrders) -> {
            List<Integer> ids = U.map(cityOrders, item -> item.getId());
            libraryResult.put(city, ids);
        });

        log.info("Stream = {}", result);
        log.info("underscore-java = {}", libraryResult);
        Map<String, List<Integer>> expected = Map.of("杭州", List.of(1, 3, 5), "上海", List.of(2, 4, 6));
        assertEquals(expected, result);
        assertEquals(expected, libraryResult);
    }

    @Test
    @DisplayName("08 统计每个分类的订单总金额，包含所有状态")
    void test08() {
        Map<String, Integer> result = orders.stream()
                .collect(Collectors.groupingBy(item -> item.getCategory(), Collectors.summingInt(item -> item.getAmount())));
        log.info("第 08 题结果 = {}", result);
        assertEquals(Map.of("图书", 155, "数码", 800, "食品", 30), result);
    }

    @Test
    @DisplayName("09 只统计 PAID 订单，按城市再按分类计算金额总和")
    void test09() {
        Map<String, Map<String, Integer>> result = orders.stream()
                .filter(item -> "PAID".equals(item.getStatus()))
                .collect(Collectors.groupingBy(
                        item -> item.getCity(),
                        Collectors.groupingBy(
                                item -> item.getCategory(),
                                Collectors.summingInt(item -> item.getAmount()))));
        log.info("第 09 题结果 = {}", result);
        assertEquals(Map.of("杭州", Map.of("图书", 40, "数码", 300),
                "上海", Map.of("图书", 25, "食品", 30)), result);
    }

    @Test
    @DisplayName("10 每个分类选出金额最高的 PAID 订单，返回完整对象，不包含无有效订单的分类")
    void test10() {
        Map<String, Order> result = orders.stream()
                .filter(item -> "PAID".equals(item.getStatus()))
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        Comparator.comparingInt(Order::getAmount)
                                ),
                                Optional::orElseThrow
                        )
                ));
        log.info("第 10 题结果 = {}", result);
        assertEquals(Map.of("图书", orders.get(0), "数码", orders.get(2), "食品", orders.get(5)), result);
    }

    // 第 7~10 题共用以下订单，金额单位为元。第 7 题先练习分组后提取字段。
    @Value
    static class Order {
        int id;
        String city;
        String category;
        int amount;
        String status;
    }
}
