package com.aspirin;

public class Main {

    static String PrimaryDatabase = "markov_chain";
    static String SecondaryDatabase = "markov_chain_generateinfo";

    public static void main(String[] args){
        String arguments = "";
        /*
            Out levels:
            -1 - без вывода в консоль
            0 - минимум информации
            1 - пишутся размеры предложений и колличество слов, прогрессбары только тут.
            2 - выводиться как именно разбиваются и собираеться предложения.
            3 - пишуться все действия с базой данных
            4 - видно каждый запрос к базе данных
            5 - выводяться большинство переменных внутри методов

            Рекомендую использовать только уровень 1 если у вас больше одного потока.
            Прогрессбары автоматом отключаться если у вас больше одного потока.
        */
        new Out(0);
        /*
            Database:
            Код работате с базами MySQL и MariaDB. На всякий случай укажу что:
            URL - адресс базы данных
            user - имя пользователя
            password - пароль пользователя
        */
        new DatabaseWorker("jdbc:mysql://localhost/","root","rootroot");
        /*
            Lerner filepath:
            Если указать null, то будет обучаться на воде пользователя
            Если указать путь до txt файл в utf-8, то будет учиться на нём.
        */
        new Learner(null); //"D:\\text2.txt"
        /*
            Generate:
            0 - Случаный тип
            1 - Кажрый раз случайное значение. RandomNumber не используеться.
            2 - Выбирает самое частое совпадение. RandomNumber не используеться.
            3 - Выбирает n самых частых и берт случаное. n = RandomNumber
        */
        new Generate(3,20);
        /*
            MultiThread:
            Задаться число потоков и тип работы
        */
        new MultiThread(9);


        try {
            arguments = args[0];
        }
        catch (java.lang.ArrayIndexOutOfBoundsException ignored) {}

        switch (arguments){
            case "-help":
                System.out.println("Neural pochan v. 0.1");
                System.out.println("короче вот да");
                System.out.println("аргумент l - учиться");
                //System.out.println("аргумент f filepath - учить на файле");
                System.out.println("аргумент g - расказывать охуительные истории");
                System.out.println("аргумент r - к хуям всё стереть");
                break;
            case "-l":
                new MultiThread("learn");
                break;
            case "-g":
                new MultiThread("generate");
                break;
            case "-r":
                DatabaseWorker.resetDatabase(PrimaryDatabase);
                DatabaseWorker.resetDatabase(SecondaryDatabase);
                break;
            default:
                Out.info(0,"Type -help to help");

                new MultiThread("generate");

                break;
        }
    }
}

class MultiThread extends Thread {

    private static String WorkType;
    static Integer Threads;

    private MultiThread() { }  //wtf?!

    MultiThread(Integer Threads) {
        if (Threads == null || Threads <= 0){
            throw new IllegalArgumentException();
        }
        MultiThread.Threads = Threads;
    }

    MultiThread(String WorkType) {
        if (WorkType == null || !WorkType.equals("generate") && !WorkType.equals("learn")){
            throw new IllegalArgumentException();
        }
        MultiThread.WorkType = WorkType;

        for (int index = 1; index <= Threads; index++){
            MultiThread thread = new MultiThread();
            thread.setName("Thread " + String.format("%0" + Threads.toString().length() + "d", index));
            thread.start();
        }
    }

    public void run(){
        switch (MultiThread.WorkType){
            case "learn":
                Learner.TimeToLearn();
                break;
            case "generate":
                Generate.TimeToGenerate();
                break;
        }
    }
}