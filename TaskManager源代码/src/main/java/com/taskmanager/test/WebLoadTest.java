package com.taskmanager.test;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

/**
 * Web负载压力测试
 * 测试Web接口在高并发下的表现
 */
public class WebLoadTest {

    private static final String BASE_URL = "http://localhost:8080/TaskManager"; // 根据实际部署地址修改
    private static AtomicInteger successCount = new AtomicInteger(0);
    private static AtomicInteger failCount = new AtomicInteger(0);
    private static long totalResponseTime = 0;

    public static void main(String[] args) {
        System.out.println("开始Web负载压力测试...");

        // 测试配置
        int concurrentUsers = 100;        // 并发用户数
        int requestsPerUser = 50;          // 每个用户的请求数
        int totalRequests = concurrentUsers * requestsPerUser;

        System.out.printf("测试配置：%d个并发用户，每个用户发送%d个请求，总计%d个请求%n",
                concurrentUsers, requestsPerUser, totalRequests);

        // 1. 首页访问压力测试
        testHomePageLoad(concurrentUsers, requestsPerUser);

        // 2. 任务列表API压力测试
        testTaskListAPI(concurrentUsers, requestsPerUser);

        // 3. 统计API压力测试
        testStatisticsAPI(concurrentUsers / 2, requestsPerUser);

        // 4. 混合场景压力测试
        testMixedScenario(concurrentUsers, requestsPerUser);

        System.out.println("Web负载压力测试完成！");
    }

    /**
     * 测试首页负载
     */
    public static void testHomePageLoad(int users, int requests) {
        System.out.println("\n=== 首页负载测试 ===");

        resetCounters();
        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(users);

        for (int i = 0; i < users; i++) {
            final int userId = i;
            executor.submit(() -> {
                for (int j = 0; j < requests; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();
                        boolean success = sendGetRequest(BASE_URL + "/index.jsp");
                        long requestEnd = System.currentTimeMillis();

                        if (success) {
                            successCount.incrementAndGet();
                            totalResponseTime += (requestEnd - requestStart);
                        } else {
                            failCount.incrementAndGet();
                        }

                        // 模拟用户操作间隔
                        Thread.sleep(50);
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("请求错误: " + e.getMessage());
                    }
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(300, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        printTestResult("首页负载测试", users * requests, endTime - startTime);
    }

    /**
     * 测试任务列表API负载
     */
    public static void testTaskListAPI(int users, int requests) {
        System.out.println("\n=== 任务列表API负载测试 ===");

        resetCounters();
        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(users);

        for (int i = 0; i < users; i++) {
            executor.submit(() -> {
                for (int j = 0; j < requests; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();
                        boolean success = sendGetRequest(BASE_URL + "/task/list");
                        long requestEnd = System.currentTimeMillis();

                        if (success) {
                            successCount.incrementAndGet();
                            totalResponseTime += (requestEnd - requestStart);
                        } else {
                            failCount.incrementAndGet();
                        }

                        Thread.sleep(100);
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(300, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        printTestResult("任务列表API测试", users * requests, endTime - startTime);
    }

    /**
     * 测试统计API负载
     */
    public static void testStatisticsAPI(int users, int requests) {
        System.out.println("\n=== 统计API负载测试 ===");

        resetCounters();
        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(users);

        for (int i = 0; i < users; i++) {
            executor.submit(() -> {
                for (int j = 0; j < requests; j++) {
                    try {
                        long requestStart = System.currentTimeMillis();
                        boolean success = sendGetRequest(BASE_URL + "/statistics/overview");
                        long requestEnd = System.currentTimeMillis();

                        if (success) {
                            successCount.incrementAndGet();
                            totalResponseTime += (requestEnd - requestStart);
                        } else {
                            failCount.incrementAndGet();
                        }

                        Thread.sleep(200);
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(300, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        printTestResult("统计API测试", users * requests, endTime - startTime);
    }

    /**
     * 混合场景压力测试
     */
    public static void testMixedScenario(int users, int requests) {
        System.out.println("\n=== 混合场景压力测试 ===");

        resetCounters();
        long startTime = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(users);

        String[] urls = {
            BASE_URL + "/index.jsp",
            BASE_URL + "/task/list",
            BASE_URL + "/views/kanban.jsp",
            BASE_URL + "/views/statistics.jsp",
            BASE_URL + "/statistics/overview",
            BASE_URL + "/statistics/status"
        };

        for (int i = 0; i < users; i++) {
            final int userId = i;
            executor.submit(() -> {
                Random random = new Random(userId);

                for (int j = 0; j < requests; j++) {
                    try {
                        String url = urls[random.nextInt(urls.length)];
                        long requestStart = System.currentTimeMillis();
                        boolean success = sendGetRequest(url);
                        long requestEnd = System.currentTimeMillis();

                        if (success) {
                            successCount.incrementAndGet();
                            totalResponseTime += (requestEnd - requestStart);
                        } else {
                            failCount.incrementAndGet();
                        }

                        // 模拟真实用户行为，随机思考时间
                        Thread.sleep(100 + random.nextInt(500));
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(600, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        printTestResult("混合场景测试", users * requests, endTime - startTime);
    }

    /**
     * 发送GET请求
     */
    private static boolean sendGetRequest(String url) {
        try {
            URL obj = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) obj.openConnection();

            // 设置请求头
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 Load Test");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml");
            connection.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();

            // 读取响应（避免连接泄漏）
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader in = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()))) {
                    String inputLine;
                    StringBuilder response = new StringBuilder();
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    return true;
                }
            } else {
                System.err.println("HTTP错误码: " + responseCode + " URL: " + url);
                return false;
            }
        } catch (Exception e) {
            System.err.println("请求异常: " + e.getMessage() + " URL: " + url);
            return false;
        }
    }

    /**
     * 重置计数器
     */
    private static void resetCounters() {
        successCount.set(0);
        failCount.set(0);
        totalResponseTime = 0;
    }

    /**
     * 打印测试结果
     */
    private static void printTestResult(String testName, int totalRequests, long duration) {
        int success = successCount.get();
        int fail = failCount.get();
        double avgResponseTime = success > 0 ? (double) totalResponseTime / success : 0;
        double qps = totalRequests / (duration / 1000.0);

        System.out.printf("%s结果：%n", testName);
        System.out.printf("- 总请求数: %d%n", totalRequests);
        System.out.printf("- 成功数: %d%n", success);
        System.out.printf("- 失败数: %d%n", fail);
        System.out.printf("- 成功率: %.2f%%%n", (double) success / totalRequests * 100);
        System.out.printf("- 总耗时: %d ms%n", duration);
        System.out.printf("- 平均响应时间: %.2f ms%n", avgResponseTime);
        System.out.printf("- QPS: %.2f%n", qps);

        // 性能评估
        if (qps > 1000) {
            System.out.printf("- 性能评估: 优秀 (>1000 QPS)%n");
        } else if (qps > 500) {
            System.out.printf("- 性能评估: 良好 (>500 QPS)%n");
        } else if (qps > 100) {
            System.out.printf("- 性能评估: 一般 (>100 QPS)%n");
        } else {
            System.out.printf("- 性能评估: 需要优化 (<100 QPS)%n");
        }

        if (avgResponseTime < 100) {
            System.out.printf("- 响应时间: 优秀 (<100ms)%n");
        } else if (avgResponseTime < 500) {
            System.out.printf("- 响应时间: 良好 (<500ms)%n");
        } else if (avgResponseTime < 1000) {
            System.out.printf("- 响应时间: 一般 (<1000ms)%n");
        } else {
            System.out.printf("- 响应时间: 需要优化 (>1000ms)%n");
        }

        System.out.printf("- 错误率: %.2f%%%n", (double) fail / totalRequests * 100);
    }

    /**
     * 渐进式负载测试
     */
    public static void progressiveLoadTest() {
        System.out.println("\n=== 渐进式负载测试 ===");

        int[] userCounts = {10, 20, 50, 100, 200};
        int requestsPerUser = 20;

        for (int users : userCounts) {
            System.out.printf("\n测试 %d 个并发用户...%n", users);
            resetCounters();
            long startTime = System.currentTimeMillis();

            ExecutorService executor = Executors.newFixedThreadPool(users);

            for (int i = 0; i < users; i++) {
                executor.submit(() -> {
                    try {
                        sendGetRequest(BASE_URL + "/index.jsp");
                        Thread.sleep(100);
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    }
                });
            }

            executor.shutdown();
            try {
                executor.awaitTermination(60, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            long endTime = System.currentTimeMillis();
            int total = users * requestsPerUser;
            System.out.printf("结果: QPS=%.2f, 成功率=%.2f%%%n",
                    total / (endTime - startTime) * 1000,
                    (double) successCount.get() / total * 100);
        }
    }
}