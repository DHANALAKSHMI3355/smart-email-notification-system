package com.smartemail.service;

import com.smartemail.dao.StudySessionDao;
import com.smartemail.model.StudySession;
import com.smartemail.utility.AppLogger;

import javax.swing.Timer;
import java.sql.Date;

public class FocusTimerService {

    public enum TimerState { STOPPED, WORK, BREAK, PAUSED }

    private TimerState state = TimerState.STOPPED;
    private int workDurationSeconds = 25 * 60; // 25 minutes default
    private int breakDurationSeconds = 5 * 60;  // 5 minutes default
    private int remainingSeconds = workDurationSeconds;

    private Timer timer;
    private final StudySessionDao sessionDao = new StudySessionDao();
    private TimerListener listener;
    private int currentUserId;

    public interface TimerListener {
        void onTick(int remainingSeconds, double progressPercent, TimerState currentState);
        void onTimerComplete(TimerState completedState);
    }

    public FocusTimerService(int userId, TimerListener listener) {
        this.currentUserId = userId;
        this.listener = listener;

        timer = new Timer(1000, e -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                double total = (state == TimerState.WORK) ? workDurationSeconds : breakDurationSeconds;
                double progress = 1.0 - ((double) remainingSeconds / total);
                if (listener != null) {
                    listener.onTick(remainingSeconds, progress, state);
                }
            } else {
                completeSession();
            }
        });
    }

    public void startWorkSession() {
        state = TimerState.WORK;
        remainingSeconds = workDurationSeconds;
        timer.start();
        AppLogger.info("Focus Timer: Work session started (" + (workDurationSeconds / 60) + " mins)");
    }

    public void startBreakSession() {
        state = TimerState.BREAK;
        remainingSeconds = breakDurationSeconds;
        timer.start();
        AppLogger.info("Focus Timer: Break session started (" + (breakDurationSeconds / 60) + " mins)");
    }

    public void pauseTimer() {
        if (timer.isRunning()) {
            timer.stop();
            state = TimerState.PAUSED;
            AppLogger.info("Focus Timer: Paused.");
        }
    }

    public void resumeTimer() {
        if (state == TimerState.PAUSED) {
            state = TimerState.WORK;
            timer.start();
            AppLogger.info("Focus Timer: Resumed.");
        }
    }

    public void stopTimer() {
        timer.stop();
        state = TimerState.STOPPED;
        remainingSeconds = workDurationSeconds;
        if (listener != null) {
            listener.onTick(workDurationSeconds, 0.0, TimerState.STOPPED);
        }
        AppLogger.info("Focus Timer: Reset/Stopped.");
    }

    private void completeSession() {
        timer.stop();
        TimerState completed = state;
        state = TimerState.STOPPED;

        if (completed == TimerState.WORK) {
            int durationMins = workDurationSeconds / 60;
            StudySession session = new StudySession(0, currentUserId, new Date(System.currentTimeMillis()), durationMins, true);
            sessionDao.logSession(session);

            SystemTrayManager.displayNotification(
                    "Pomodoro Focus Session Completed!",
                    "Great job! You studied for " + durationMins + " minutes. Take a well-deserved break now.",
                    "Focus Assistant",
                    "HIGH",
                    null
            );
        } else if (completed == TimerState.BREAK) {
            SystemTrayManager.displayNotification(
                    "Break Time Over!",
                    "Your break is finished. Ready to focus again?",
                    "Focus Assistant",
                    "MEDIUM",
                    null
            );
        }

        if (listener != null) {
            listener.onTimerComplete(completed);
        }
    }

    public void setDurations(int workMins, int breakMins) {
        this.workDurationSeconds = workMins * 60;
        this.breakDurationSeconds = breakMins * 60;
        if (state == TimerState.STOPPED) {
            this.remainingSeconds = workDurationSeconds;
        }
    }

    public TimerState getState() { return state; }
    public int getRemainingSeconds() { return remainingSeconds; }
}
