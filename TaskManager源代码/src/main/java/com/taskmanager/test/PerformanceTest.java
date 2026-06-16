package com.taskmanager.test;

import com.taskmanager.dao.TaskDAO;
import com.taskmanager.dao.UserDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 性能测试类
 * 用于测试系统在高负载下的性能表现
 */
public class PerformanceTest {

    private static TaskDAO taskDAO = new TaskDAO();
    private static UserDAO userDAO = new UserDAO();
    private static Random random = new Random();

    public static void main(String[] args) {
        System.out.println("开始性能测试...");

        // 测试配置
        int threadCount = 50;          // 并发线程数
        int tasksPerThread = 100;       // 每个线程创建的任务数
        int totalTasks = threadCount * tasksPerThread;

        System.out.printf("测试配置：%d个并发线程，每个线程创建%d个任务，总计%d个任务%n",
                threadCount, tasksPerThread, totalTasks);

        // 1. 数据库连接池测试
        testDatabaseConnectionPool();

        // 2. 任务创建性能测试
        long createTasksTime = testTaskCreationPerformance(threadCount, tasksPerThread);

        // 3. 任务查询性能测试
        long queryTasksTime = testTaskQueryPerformance();

        // 4. 批量操作性能测试
        long batchOperationTime = testBatchOperationPerformance();

        // 5. 内存使用情况测试
        testMemoryUsage();

        // 6. 生成测试报告
        generatePerformanceReport(createTasksTime, queryTasksTime, batchOperationTime, totalTasks);

        System.out.println("性能测试完成！");
    }

    /**
     * 测试数据库连接池性能
     */
    public static void testDatabaseConnectionPool() {
        System.out.println("\n=== 数据库连接池测试 ===");

        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(100);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < 1000; i++) {
            executor.submit(() -> {
                try {
                    User user = userDAO.getUserById(1);
                    if (user != null) {
                        successCount.incrementAndGet();
                    } else {
                        failCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    failCount.incrementAndGet();
                    System.err.println("数据库连接错误: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.printf("连接池测试结果：%n");
        System.out.printf("- 总请求数: 1000%n");
        System.out.printf("- 成功数: %d%n", successCount.get());
        System.out.printf("- 失败数: %d%n", failCount.get());
        System.out.printf("- 总耗时: %d ms%n", duration);
        System.out.printf("- 平均响应时间: %.2f ms%n", (double) duration / 1000);
        System.out.printf("- QPS: %.2f%n", 1000.0 / (duration / 1000.0));
    }

    /**
     * 测试任务创建性能
     */
    public static long testTaskCreationPerformance(int threadCount, int tasksPerThread) {
        System.out.println("\n=== 任务创建性能测试 ===");

        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        AtomicInteger createdCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            executor.submit(() -> {
                for (int i = 0; i < tasksPerThread; i++) {
                    try {
                        Task task = generateRandomTask(threadId, i);
                        boolean success = taskDAO.createTask(task);
                        if (success) {
                            createdCount.incrementAndGet();
                        } else {
                            failCount.incrementAndGet();
                        }
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        System.err.println("任务创建失败: " + e.getMessage());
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
        long duration = endTime - startTime;
        int totalTasks = threadCount * tasksPerThread;

        System.out.printf("任务创建测试结果：%n");
        System.out.printf("- 总任务数: %d%n", totalTasks);
        System.out.printf("- 成功创建: %d%n", createdCount.get());
        System.out.printf("- 创建失败: %d%n", failCount.get());
        System.out.printf("- 总耗时: %d ms%n", duration);
        System.out.printf("- 平均创建时间: %.2f ms%n", (double) duration / totalTasks);
        System.out.printf("- 创建速度: %.2f tasks/s%n", totalTasks / (duration / 1000.0));

        return duration;
    }

    /**
     * 测试任务查询性能
     */
    public static long testTaskQueryPerformance() {
        System.out.println("\n=== 任务查询性能测试 ===");

        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(20);
        AtomicInteger queryCount = new AtomicInteger(0);

        // 模拟不同类型的查询
        String[] queries = {"", "status=pending", "priority=high", "status=in_progress", "creator=1"};

        for (int i = 0; i < 2000; i++) {
            final int queryIndex = i % queries.length;
            executor.submit(() -> {
                try {
                    List<Task> tasks = taskDAO.getAllTasks(queries[queryIndex]);
                    queryCount.incrementAndGet();
                } catch (Exception e) {
                    System.err.println("查询错误: " + e.getMessage());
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
        long duration = endTime - startTime;

        System.out.printf("任务查询测试结果：%n");
        System.out.printf("- 总查询数: 2000%n");
        System.out.printf("- 成功查询: %d%n", queryCount.get());
        System.out.printf("- 总耗时: %d ms%n", duration);
        System.out.printf("- 平均查询时间: %.2f ms%n", (double) duration / 2000);
        System.out.printf("- QPS: %.2f%n", 2000.0 / (duration / 1000.0));

        return duration;
    }

    /**
     * 测试批量操作性能
     */
    public static long testBatchOperationPerformance() {
        System.out.println("\n=== 批量操作性能测试 ===");

        // 测试批量状态更新
        long startTime = System.currentTimeMillis();

        List<Integer> taskIds = taskDAO.getAllTasks("").stream()
                .limit(100)
                .map(Task::getTaskId)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

        if (taskIds.isEmpty()) {
            System.out.println("没有可用的任务进行批量操作测试");
            return 0;
        }

        String newStatus = "completed";
        boolean success = taskDAO.batchUpdateTaskStatus(taskIds, newStatus);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.printf("批量操作测试结果：%n");
        System.out.printf("- 更新任务数: %d%n", taskIds.size());
        System.out.printf("- 操作结果: %s%n", success ? "成功" : "失败");
        System.out.printf("- 总耗时: %d ms%n", duration);
        System.out.printf("- 平均每任务耗时: %.2f ms%n", (double) duration / taskIds.size());

        return duration;
    }

    /**
     * 测试内存使用情况
     */
    public static void testMemoryUsage() {
        System.out.println("\n=== 内存使用情况测试 ===");

        Runtime runtime = Runtime.getRuntime();

        // 获取内存信息
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();

        System.out.printf("内存使用情况：%n");
        System.out.printf("- 最大内存: %.2f MB%n", maxMemory / 1024.0 / 1024.0);
        System.out.printf("- 已分配内存: %.2f MB%n", totalMemory / 1024.0 / 1024.0);
        System.out.printf("- 已使用内存: %.2f MB%n", usedMemory / 1024.0 / 1024.0);
        System.out.printf("- 可用内存: %.2f MB%n", freeMemory / 1024.0 / 1024.0);
        System.out.printf("- 内存使用率: %.2f%%%n", (double) usedMemory / maxMemory * 100);

        // 强制垃圾回收
        System.gc();

        // 再次获取内存信息
        totalMemory = runtime.totalMemory();
        freeMemory = runtime.freeMemory();
        usedMemory = totalMemory - freeMemory;

        System.out.printf("%n垃圾回收后内存使用情况：%n");
        System.out.printf("- 已分配内存: %.2f MB%n", totalMemory / 1024.0 / 1024.0);
        System.out.printf("- 已使用内存: %.2f MB%n", usedMemory / 1024.0 / 1024.0);
        System.out.printf("- 可用内存: %.2f MB%n", freeMemory / 1024.0 / 1024.0);
    }

    /**
     * 生成性能测试报告
     */
    public static void generatePerformanceReport(long createTime, long queryTime,
                                                long batchTime, int totalTasks) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("性能测试报告");
        System.out.println("=".repeat(50));

        System.out.printf("%n总体性能指标：%n");
        System.out.printf("- 任务创建速度: %.2f tasks/s%n", totalTasks / (createTime / 1000.0));
        System.out.printf("- 查询QPS: %.2f queries/s%n", 2000.0 / (queryTime / 1000.0));

        System.out.printf("%n性能评估：");
        if (totalTasks / (createTime / 1000.0) > 1000) {
            System.out.printf("%n- 任务创建性能: 优秀 (>1000 tasks/s)");
        } else if (totalTasks / (createTime / 1000.0) > 500) {
            System.out.printf("%n- 任务创建性能: 良好 (>500 tasks/s)");
        } else {
            System.out.printf("%n- 任务创建性能: 需要优化 (<500 tasks/s)");
        }

        if (2000.0 / (queryTime / 1000.0) > 1000) {
            System.out.printf("%n- 查询性能: 优秀 (>1000 QPS)");
        } else if (2000.0 / (queryTime / 1000.0) > 500) {
            System.out.printf("%n- 查询性能: 良好 (>500 QPS)");
        } else {
            System.out.printf("%n- 查询性能: 需要优化 (<500 QPS)");
        }

        System.out.printf("%n优化建议：");
        System.out.printf("%n1. 建议配置数据库连接池大小为: %d", Runtime.getRuntime().availableProcessors() * 2);
        System.out.printf("%n2. 建议启用数据库查询缓存");
        System.out.printf("%n3. 建议对频繁查询的数据添加索引");
        System.out.printf("%n4. 建议使用Redis缓存热点数据");
        System.out.printf("%n5. 建议启用Gzip压缩减少网络传输");

        System.out.println("\n" + "=".repeat(50));
        System.out.println("报告生成时间: " + new Date());
        System.out.println("=".repeat(50));
    }

    /**
     * 生成随机任务数据
     */
    private static Task generateRandomTask(int threadId, int taskId) {
        Task task = new Task();
        task.setTitle("性能测试任务_" + threadId + "_" + taskId);
        task.setDescription("这是线程" + threadId + "创建的第" + taskId + "个测试任务");
        task.setStatus(getRandomStatus());
        task.setPriority(getRandomPriority());
        task.setCreatorId(1);
        task.setCreatedAt(new Date());

        // 随机设置截止时间（未来1-30天内）
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1 + random.nextInt(30));
        task.setDeadline(calendar.getTime());

        return task;
    }

    private static String getRandomStatus() {
        String[] statuses = {"pending", "in_progress", "completed"};
        return statuses[random.nextInt(statuses.length)];
    }

    private static String getRandomPriority() {
        String[] priorities = {"low", "medium", "high"};
        return priorities[random.nextInt(priorities.length)];
    }
}