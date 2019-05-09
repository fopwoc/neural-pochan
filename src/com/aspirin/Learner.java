package com.aspirin;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

class Learner {

    private static File file = null;
    Learner(String filepath) {
        if (filepath == null){
            return;
        }
        file = new File(filepath);
    }

    static void TimeToLearn() {
        Out.info(0,"Learning starts at " + Thread.currentThread().getName());
        System.out.println(" ");

        int tempSentences = 0;
        int tempWords = 0;

        String input;
        List<String> text = null;

        while (true) {
            if (file != null) {
                Out.info(0, "Чтение из файла");
                try {
                    text = Arrays.asList(new Scanner(file).useDelimiter("\\Z").next().toLowerCase().split("[\\r\\n[^\\S]]+"));
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                }
            } else {
                if (MultiThread.Threads > 1){
                    Out.info(0, "Ввод пользователем не может работать с многопотоком.");
                    Out.info(0, "Запустите программу в один поток и пишите сколько душе егодно");
                    System.exit(1);
                }
                Out.info(0, "Ввод пользователем");
                System.out.print("Напишите предложение: ");
                input = new Scanner(System.in).nextLine();
                System.out.println(" ");
                Out.info(3, "request: " + input);
                text = Arrays.asList(input.toLowerCase().split("[^\\S\\n]+"));
            }

            if (text != null && text.size() == 0) {
                Out.alert(1, "Массив пуст!");
                break;
            }

            DatabaseWorker.sqlCreateDatabase(Main.PrimaryDatabase);
            DatabaseWorker.sqlCreateDatabase(Main.SecondaryDatabase);

            DatabaseWorker.markov_chain_generateinfo("FirstWord", DropOther(false, text.get(0)));
            for (int index = 0; index < text.size(); index++){
                if (index + 1 < text.size()) {
                    switch (text.get(index).charAt(text.get(index).length() - 1)) {
                        case '.':
                        case '?':
                        case '!':
                            Out.info(2, text.get(index) + "  Конец предложения.  ");
                            tempSentences = tempSentences + 1;
                            tempWords = tempWords + 1;
                            //DatabaseWorker.markov_chain_main(DropOther(text.get(index)), DropOther(text.get(index + 1)));
                            //У нас же не должна выстраивать обычная связь между концом одного и началом другого предложения, ведь так?
                            //Так как Цепь Маркова не учитывает контекст, то и связи тут никакой нет.
                            DatabaseWorker.markov_chain_generateinfo("FirstWord", DropOther(false, text.get(index + 1)));
                            DatabaseWorker.markov_chain_generateinfo("SentenceLengthList", String.valueOf(tempWords));
                            tempWords = 0;
                            break;
                        case ',':
                            Out.info(2, text.get(index) + "  --->  " + text.get(index + 1));
                            tempWords = tempWords + 1;
                            DatabaseWorker.markov_chain_main(DropOther(true, text.get(index)), DropOther(false, text.get(index + 1)));
                            break;
                        default:
                            Out.info(2, text.get(index) + "  --->  " + text.get(index + 1));
                            tempWords = tempWords + 1;
                            DatabaseWorker.markov_chain_main(DropOther(true, text.get(index)), DropOther(false, text.get(index + 1)));
                            break;
                    }
                } else {
                    Out.info(2, DropOther(true, text.get(index)) + "  Конец массива.");
                    tempSentences = tempSentences + 1;
                    tempWords = tempWords + 1;
                    DatabaseWorker.markov_chain_generateinfo("SentenceLengthList", String.valueOf(tempWords));
                    tempWords = 0;
                }
                Out.progressbar(index, text.size());
            }
            DatabaseWorker.markov_chain_sentenceaveragelength(text.size(), tempSentences);
            DatabaseWorker.markov_chain_generateinfo("SentencesPerRequest", String.valueOf(tempSentences));
            Out.info(1,"Всего предложений: " + tempSentences + ", слов в предложении: "+ text.size());
            tempSentences = 0;
            tempWords = 0;

            Out.info(0,"Готово! Жду следующий реквест...");
            System.out.println(" ");

            if (file != null){
                break;
            }
        }
    }

    private static String DropOther(Boolean AlloyCollecting, String Input){
        String ReturnResult;
        String DropSymbolResult = Input.replaceAll( "ё", "е" ).replaceAll( "[^\\p{L}\\p{Nd}]+", "" );
        String DropNumberResult = Input.replaceAll( "[\\d]+", "" );
        Out.info(5, "Dropother -  Input: " + Input + " Symbol drop result: " + DropSymbolResult +" Number drop result: " + DropNumberResult);

        if (DropSymbolResult.length() == 0){
            if (AlloyCollecting) {
                DatabaseWorker.markov_chain_generateinfo("SomeSymbol", Input);
            }
            ReturnResult = "SomeSymbol";
        } else if (DropNumberResult.length() == 0){
            if (AlloyCollecting) {
                DatabaseWorker.markov_chain_generateinfo("SomeNumber", Input);
            }
            ReturnResult = "SomeNumber";
        } else {
            ReturnResult = DropSymbolResult;
        }
        return ReturnResult;
    }
}
