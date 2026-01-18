package com.ai.digital.ai.config;
import com.ai.digital.ai.dto.CalcRequest;
import com.ai.digital.ai.dto.NtpCheckRequest;
import com.ai.digital.ai.dto.StockRequest;
import com.ai.digital.ai.dto.WeatherRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.metadata.ToolMetadata;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

@Slf4j
@Configuration
public class AgentToolsConfig {

    @Bean
    public FunctionToolCallback<WeatherRequest, String> weatherTool() {
        ToolMetadata metadata = ToolMetadata.builder()
                .returnDirect(false)   // 默认 false，工具返回结果是否直接给用户
                .build();
        return FunctionToolCallback.builder(
                        "getWeather",
                        (WeatherRequest request, ToolContext ctx) -> {
                            log.info("toolContext ==:{} ", ctx);
                            return "城市：" + request.city() + "，天气：晴天，28°C";
                        })
                .description("""
                获取指定城市当天的天气信息。
                用户询问天气时必须调用该工具。
                """)
                .inputType(WeatherRequest.class)
                .inputSchema("""
                {
                  "type": "object",
                  "properties": {
                    "city": { "type": "string", "description": "城市名" }
                  },
                  "required": ["city"]
                }
            """).toolMetadata(metadata)
                        .toolCallResultConverter((result, ctx) -> "【天气查询结果】" + result)
                        .build();
    }

    @Bean
    public FunctionToolCallback<StockRequest, String> stockTool() {
        return FunctionToolCallback.builder(
                        "getStock",
                        (StockRequest req, ToolContext ctx) -> {
                            log.info("Stock tool called, ctx={}", ctx);
                            return "股票：" + req.symbol() + "，当前价格：100元";
                        })
                .description("查询指定股票价格")
                .inputType(StockRequest.class)
                .toolMetadata(ToolMetadata.builder().returnDirect(false).build())
                .build();
    }


    @Bean
    public FunctionToolCallback<CalcRequest, String> calculatorTool() {
        return FunctionToolCallback.builder(
                        "calculator",
                        (CalcRequest req, ToolContext ctx) -> {
                            double result = switch (req.op()) {
                                case "+" -> req.a() + req.b();
                                case "-" -> req.a() - req.b();
                                case "*" -> req.a() * req.b();
                                case "/" -> req.a() / req.b();
                                default -> 0;
                            };
                            return "计算结果是：" + result;
                        }
                )
                .description("进行基础数学运算")
                .inputType(CalcRequest.class)
                .build();
    }

    @Bean
    public FunctionToolCallback<Void, String> timeTool() {
        return FunctionToolCallback.builder(
                        "current_time",
                        () -> {
                            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"));
                            return now.toString();
                        }
                )
                .description("获取当前北京时间（Asia/Shanghai）")
                .build();
    }


    @Bean
    public FunctionToolCallback<NtpCheckRequest, String> ntpCheckTool() {
        return FunctionToolCallback.builder(
                        "ntp_check",
                        (NtpCheckRequest req, ToolContext ctx) -> {

                            String server = Optional.ofNullable(req.ntpServer())
                                    .orElse("time.aliyun.com");
                            long threshold = req.thresholdMillis() > 0
                                    ? req.thresholdMillis()
                                    : 5000;

                            long systemTime = System.currentTimeMillis();
                            long ntpTime = getNtpTime(server);
                            long diff = Math.abs(systemTime - ntpTime);

                            return """
                        {
                          "ntpServer": "%s",
                          "systemTime": %d,
                          "ntpTime": %d,
                          "diffMillis": %d,
                          "thresholdMillis": %d,
                          "timeValid": %s
                        }
                        """.formatted(
                                    server,
                                    systemTime,
                                    ntpTime,
                                    diff,
                                    threshold,
                                    diff <= threshold
                            );
                        }
                )
                .description("校验服务器时间是否与 NTP 时间一致")
                .inputType(NtpCheckRequest.class)
                .build();
    }

    private long getNtpTime(String host) {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(3000);

            byte[] buffer = new byte[48];
            buffer[0] = 0x1B;

            InetAddress address = InetAddress.getByName(host);
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, 123);
            socket.send(packet);

            socket.receive(packet);

            long seconds = ((buffer[40] & 0xffL) << 24)
                    | ((buffer[41] & 0xffL) << 16)
                    | ((buffer[42] & 0xffL) << 8)
                    | (buffer[43] & 0xffL);

            long fraction = ((buffer[44] & 0xffL) << 24)
                    | ((buffer[45] & 0xffL) << 16)
                    | ((buffer[46] & 0xffL) << 8)
                    | (buffer[47] & 0xffL);

            long ms = ((seconds - 2208988800L) * 1000)
                    + (fraction * 1000 / 0x100000000L);

            return ms;
        } catch (Exception e) {
            throw new RuntimeException("NTP check failed", e);
        }
    }


}
