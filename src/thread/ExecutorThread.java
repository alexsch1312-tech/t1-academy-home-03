package thread;

import java.util.LinkedList;
import java.util.List;
import java.util.ArrayList;

public class ExecutorThread {

    // Список потоков
    private final List<WorkThread> threads;
    // Список задач и монитор
    private final LinkedList<Runnable> taskList;

    // Признак остановки
    private volatile boolean isShutdown = false;

    // Создание пула потоков
    public ExecutorThread(int countThread) {
        if (countThread <= 0) {
            throw new IllegalArgumentException("Количество потоков должно быть больше 0");
        }

        this.taskList = new LinkedList<>();
        this.threads = new ArrayList<>(countThread);

        // Создание потоков
        for (int i = 0; i < countThread; i++) {
            WorkThread worker = new WorkThread();
            threads.add(worker);
            // Запускаем
            worker.start();
        }
    }

    public void addTask(Runnable task) {
        if (task == null) {
            throw new NullPointerException("Задача не может быть null");
        }

        synchronized (taskList) {
            if (isShutdown) {
                throw new IllegalStateException("Пул остановлен, новые задачи не принимаются");
            }
            // Добавляем в конец
            taskList.add(task);
            // Оповещение какого нибудь потока
            taskList.notify();
        }
    }

    public void shutdown() {
        synchronized (taskList) {
            isShutdown = true;
            // Оповещение всех потоков
            taskList.notifyAll();
        }
    }

    public void awaitTermination() throws InterruptedException {
        // Задачи закончились
        synchronized (taskList) {
            while (!taskList.isEmpty()) {
                taskList.wait();
            }
        }
        // Потоки завершили работу
        for (WorkThread thread : threads) {
            if (thread != null) {
                thread.join();
            }
        }
    }

    private class WorkThread extends Thread {

        @Override
        public void run() {
            Runnable task;

            while (true) {
                synchronized (taskList) {
                    while (taskList.isEmpty() && !isShutdown) {
                        try {
                            // Ждем
                            taskList.wait();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                    // Выходим если нет задач и признак завершения
                    if (taskList.isEmpty() && isShutdown) { break;}
                    // Берем первую задачу
                    task = taskList.poll();
                }

                try {
                    // Выполняем
                    if (task != null) { task.run();}
                } catch (RuntimeException e) {
                    System.out.println("!!!Исключение!!!: " + e);
                } finally {
                    synchronized (taskList) {
                        // Если последняя и завершение оповещаем ждущие потоки
                        if (taskList.isEmpty() && isShutdown) {
                            taskList.notifyAll();
                        }
                    }
                }
            }
        }

    }
}
