import thread.ExecutorThread;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        System.out.println("Проверка не верного количества потоков");
        try {
            new ExecutorThread(-3);
        }
        catch (Exception e) {
            System.out.println("!!!Исключение!!!: " + e);
        }

        System.out.println("Создание пула потоков");

        ExecutorThread executorThread = new ExecutorThread(3);
        int i;
        for (i = 1; i <= 30; i++) {
            final int taskId = i;
            executorThread.addTask(() -> {
                String threadName = Thread.currentThread().getName();
                System.out.println("Задача " + taskId + " поток " + threadName);
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    System.out.println("Поток " + threadName + " был прерван");
                }
                System.out.println("Задача " + taskId + " выполнена");
            });
        }

        final int taskId = i;
        executorThread.addTask(() -> {
            String threadName = Thread.currentThread().getName();
            System.out.println("Задача с ошибкой " + taskId + " поток " + threadName);
            throw new RuntimeException("Ошибка!");
        });
        // Что бы потоки успели часть задач выполнилась, когда еще нет команды остановки
        Thread.sleep(1000);

        System.out.println("Вызываем остановку.");
        executorThread.shutdown();

        try {
            executorThread.addTask(() ->
                System.out.println("Не добавится!")
            );
        } catch (IllegalStateException e) {
            System.out.println("!!!Исключение!!!: " + e);
        }

        try {
            System.out.println("Ожидаем завершения всех задач");
            executorThread.awaitTermination();
            System.out.println("Все потоки успешно завершили работу.");
        } catch (InterruptedException e) {
            System.out.println("!!!Исключение!!!: Ожидание завершения выполнено с ошибкой "+e);
        }


    }
}
