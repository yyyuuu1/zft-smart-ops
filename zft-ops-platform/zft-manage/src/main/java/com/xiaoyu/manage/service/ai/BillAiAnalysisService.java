package com.xiaoyu.manage.service.ai;

import com.xiaoyu.manage.domain.Order;
import com.xiaoyu.manage.domain.dto.AiChatRequest;
import com.xiaoyu.manage.service.IOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillAiAnalysisService {

    private final IOrderService orderService;
    private final DashScopeStreamClient dashScopeStreamClient;

    public void streamBillAnalysis(AiChatRequest request, OutputStream outputStream) throws IOException {
        String question = request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()
                ? "请分析当前所有账单数据并给出总结。"
                : request.getQuestion().trim();
        boolean enableThinking = request == null || request.getEnableThinking() == null || request.getEnableThinking();
        String model = request == null || request.getModel() == null ? null : request.getModel().trim();

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        try {
            List<Order> allOrders = orderService.selectOrderList(new Order());
            List<Order> paidOrders = allOrders.stream()
                    .filter(o -> Objects.equals(o.getStatus(), 1L) && Objects.equals(o.getPayStatus(), 1L))
                    .collect(Collectors.toList());

            long orderCount = allOrders.size();
            long paidOrderCount = paidOrders.size();
            long totalAmountCent = paidOrders.stream().map(Order::getAmount).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
            long totalBillCent = allOrders.stream().map(Order::getBill).filter(Objects::nonNull).mapToLong(Long::longValue).sum();
            LocalDateTime latestOrderTime = allOrders.stream()
                    .map(Order::getCreateTime)
                    .filter(Objects::nonNull)
                    .max(Comparator.comparing(date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()))
                    .map(date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                    .orElse(null);

            List<Map.Entry<String, Long>> topSku = topBy(paidOrders, Order::getSkuName, 5);
            List<Map.Entry<String, Long>> topRegion = topBy(paidOrders, Order::getRegionName, 3);
            List<Map.Entry<String, Long>> payTypes = topBy(paidOrders, Order::getPayType, 5);

            StringBuilder context = new StringBuilder();
            context.append("账单统计上下文（单位：元）\n")
                    .append("- 订单总数: ").append(orderCount).append('\n')
                    .append("- 支付成功订单数: ").append(paidOrderCount).append('\n')
                    .append("- 支付成功销售总额: ").append(formatYuan(totalAmountCent)).append('\n')
                    .append("- 账单总金额(bill): ").append(formatYuan(totalBillCent)).append('\n');
            if (latestOrderTime != null) {
                context.append("- 最新订单时间: ").append(latestOrderTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append('\n');
            }
            context.append("- 热销商品TOP5: ").append(formatEntries(topSku)).append('\n')
                    .append("- 区域订单TOP3: ").append(formatEntries(topRegion)).append('\n')
                    .append("- 支付方式分布: ").append(formatEntries(payTypes)).append('\n');

            String systemPrompt = "你是售货机运营后台的数据分析助手。请严格使用 Markdown 输出，并按以下结构分点："
                    + "\n## 数据总览"
                    + "\n- 关键指标总结"
                    + "\n## 主要发现"
                    + "\n- 至少3条发现"
                    + "\n## 优化建议"
                    + "\n- 至少3条可执行建议"
                    + "\n## 风险提示"
                    + "\n- 给出需要关注的风险点。";
            String userPrompt = "用户问题：" + question + "\n\n" + context;

            dashScopeStreamClient.streamChat(systemPrompt, userPrompt, model, enableThinking, chunk -> sendSse(writer, chunk));
            sendSse(writer, "[DONE]");
        } catch (Exception e) {
            sendSse(writer, "AI分析失败: " + e.getMessage());
            sendSse(writer, "[DONE]");
        } finally {
            writer.flush();
        }
    }

    private List<Map.Entry<String, Long>> topBy(List<Order> orders, Function<Order, String> classifier, int limit) {
        return orders.stream()
                .map(classifier)
                .filter(Objects::nonNull)
                .filter(v -> !v.trim().isEmpty())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private String formatEntries(List<Map.Entry<String, Long>> entries) {
        if (entries.isEmpty()) {
            return "无";
        }
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Long> entry : entries) {
            parts.add(entry.getKey() + ":" + entry.getValue());
        }
        return String.join("；", parts);
    }

    private String formatYuan(long cent) {
        return String.format("%.2f", cent / 100.0D);
    }

    private void sendSse(BufferedWriter writer, String text) {
        try {
            String[] lines = text.replace("\r", "").split("\n", -1);
            for (String line : lines) {
                writer.write("data: ");
                writer.write(line);
                writer.write('\n');
            }
            writer.write('\n');
            writer.flush();
        } catch (IOException e) {
        }
    }
}
