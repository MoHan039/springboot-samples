package top.jxma.springbootsamples.task;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class ScheduledJobs {

    /**
     * 实验说明：
     * 
     * 1. 单线程调度（如果没有配置 SchedulerConfig）：
     *    - Spring @Scheduled 默认是单线程串行执行
     *    - 所有任务都在同一个线程中执行
     *    - 可以看到所有任务的线程名都是同一个
     *    - 任务会按顺序执行，不会并行
     * 
     * 2. 多线程调度（配置 SchedulerConfig 后）：
     *    - 使用 ThreadPoolTaskScheduler，线程池大小为 5
     *    - 可以看到不同的线程名：scheduled-task-1、scheduled-task-2、scheduled-task-3...
     *    - 多个任务可以并行执行
     * 
     * 3. 每个任务 sleep 10 秒，模拟耗时操作
     *    - 观察任务启动时间和结束时间
     *    - 对比单线程和多线程的执行效率
     */

    @Scheduled(fixedRate = 15000)
    public void task1() {
        executeTask("任务1");
    }

    @Scheduled(fixedRate = 15000)
    public void task2() {
        executeTask("任务2");
    }

    @Scheduled(fixedRate = 15000)
    public void task3() {
        executeTask("任务3");
    }

    private void executeTask(String taskName) {
        String threadName = Thread.currentThread().getName();
        Date startTime = new Date();
        
        System.out.println("----------------------------------------");
        System.out.println(taskName + " 启动");
        System.out.println("启动时间: " + startTime);
        System.out.println("执行线程: " + threadName);
        
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        Date endTime = new Date();
        System.out.println(taskName + " 结束");
        System.out.println("结束时间: " + endTime);
        System.out.println("执行线程: " + threadName);
        System.out.println("----------------------------------------");
    }
}
