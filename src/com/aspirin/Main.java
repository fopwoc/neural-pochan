package com.aspirin;

public class Main {

    public static void main(String[] args){
        String arguments = "";

        /*
            Out levels:
            -1 - без вывода в консоль
            0 - минимум информации
            1 - выводяться размеры предложений и колличество слов
            2 - выводиться как именно разбивается контент
            3 - пишуться все действия с базой данных
            4 - видно каждый запрос к базе данных
            5 - выводяться переменные внутри методов
        */
        new Out(4 );
        new DatabaseWorker("jdbc:mysql://localhost/","root","rootroot");
        new Learner("D:\\text2.txt"); //Умеет обрабатывать txt файлы в utf-8
        try {
            arguments = args[0];
        }
        catch (java.lang.ArrayIndexOutOfBoundsException ignored) {}

        switch (arguments){
            case "-help":
                System.out.println("Neural pochan v. 0.0");
                System.out.println("короче вот да");
                System.out.println("аргумент l - учиться");
                //System.out.println("аргумент f filepath - учить на файле");
                System.out.println("аргумент g - расказывать охуительные истории");
                System.out.println("аргумент r - к хуям всё стереть");

                break;
            case "-l":
                Learner.TimeToLearn();
                break;
            case "-g":
                Generate.TimeToGenerate();
                break;
            case "-r":
                DatabaseWorker.resetDatabase();
                break;
            default:
                Out.info(0,"Type -help to help");
                DatabaseWorker.resetDatabase();
                Learner.TimeToLearn();
                break;
        }
    }
}
