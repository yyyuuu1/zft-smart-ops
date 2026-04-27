package com.xiaoyu.service.ai;

import com.xiaoyu.domain.Order;
import com.xiaoyu.domain.dto.AiChatRequest;
import com.xiaoyu.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotProductAiAnalysisService {

    private final OrderService orderService;
    private final DashScopeStreamClient dashScopeStreamClient;

    public void streamHotProductAnalysis(AiChatRequest request, OutputStream outputStream) throws IOException {
        String question = request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()
                ? "请分析目前卖得最好的商品并给出购买建议。"
                : request.getQuestion().trim();

        boolean enableThinking = request == null || request.getEnableThinking() == null || request.getEnableThinking();
        String model = request == null || request.getModel() == null ? null : request.getModel().trim();
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));
        try {
            List<Order> allOrders = orderService.lambdaQuery()
                    .select(Order::getSkuName, Order::getInnerCode, Order::getAmount, Order::getStatus, Order::getPayStatus, Order::getCreateTime)
                    .list();
            List<Order> paidOrders = allOrders.stream()
                    .filter(o -> Objects.equals(o.getStatus(), 1) && Objects.equals(o.getPayStatus(), 1))
                    .collect(Collectors.toList());

            long paidOrderCount = paidOrders.size();
            long totalAmountCent = paidOrders.stream().map(Order::getAmount).filter(Objects::nonNull).mapToLong(Integer::longValue).sum();
            LocalDateTime latestOrderTime = paidOrders.stream()
                    .map(Order::getCreateTime)
                    .filter(Objects::nonNull)
                    .max(Comparator.naturalOrder())
                    .orElse(null);

            List<Map.Entry<String, Long>> topSku = topBy(paidOrders, Order::getSkuName, 8);
            List<Map.Entry<String, Long>> topMachine = topBy(paidOrders, Order::getInnerCode, 5);

            StringBuilder context = new StringBuilder();
            context.append("商品销售分析上下文（单位：元）\n")
                    .append("- 支付成功订单数: ").append(paidOrderCount).append('\n')
                    .append("- 支付成功销售总额: ").append(formatYuan(totalAmountCent)).append('\n')
                    .append("- 热销商品TOP8: ").append(formatEntries(topSku)).append('\n')
                    .append("- 热销设备TOP5: ").append(formatEntries(topMachine)).append('\n');
            if (latestOrderTime != null) {
                context.append("- 最新成交时间: ").append(latestOrderTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append('\n');
            }

            String systemPrompt = "你是售货机购买顾问。请严格使用 Markdown 输出，并按以下结构分点："
                    + "\n## 热销结论"
                    + "\n- 列出TOP商品和理由"
                    + "\n## 购买建议"
                    + "\n- 给出3-5条可执行建议"
                    + "\n## 注意事项"
                    + "\n- 提示库存/价格/波动风险。";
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
