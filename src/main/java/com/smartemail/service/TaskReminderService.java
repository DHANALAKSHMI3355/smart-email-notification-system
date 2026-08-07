package com.smartemail.service;

import com.smartemail.dao.TaskDao;
import com.smartemail.model.TaskItem;
import com.smartemail.utility.AppLogger;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TaskReminderService {

    private final TaskDao taskDao = new TaskDao();
    private ScheduledExecutorService scheduler;
    private boolean isRunning = false;

    public void startScheduler(int userId, Runnable onReminderCallback) {
        if (isRunning) return;

        isRunning = true;
        scheduler = Executors.newSingleThreadScheduledExecutor();

        AppLogger.info("Task Reminder Service started...");

        scheduler.scheduleAtFixedRate(() -> {
            try {
                List<TaskItem> tasks = taskDao.getTasksByUserId(userId);
                long now = System.currentTimeMillis();

                for (TaskItem task : tasks) {
                    if ("PENDING".equalsIgnoreCase(task.getStatus()) && task.getDueDate() != null) {
                        long dueMillis = task.getDueDate().getTime();
                        long diffMinutes = (dueMillis - now) / (1000 * 60);

                        // If due within 60 minutes or overdue
                        if (diffMinutes >= -15 && diffMinutes <= 60) {
                            SystemTrayManager.displayNotification(
                                    "Task Reminder: " + task.getTitle(),
                                    "Due in " + (diffMinutes <= 0 ? "overdue!" : diffMinutes + " mins") + "\nPriority: " + task.getPriority(),
                                    "Task Manager",
                                    task.getPriority(),
                                    onReminderCallback
                            );
                        }
                    }
                }
            } catch (Exception e) {
                AppLogger.error("Error in task reminder check: " + e.getMessage(), e);
            }
        }, 30, 300, TimeUnit.SECONDS); // Check every 5 minutes
    }

    public void stopScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        isRunning = false;
        AppLogger.info("Task Reminder Service stopped.");
    }
}
