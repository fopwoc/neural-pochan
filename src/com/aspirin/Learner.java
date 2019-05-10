package com.aspirin;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

class Learner {
    private static File file = null;
    private static List<String> text = null;
    Learner(String filepath) {
        if (filepath == null){
            return;
        }
        file = new File(filepath);
        try {
            text = Arrays.asList(new Scanner(file).useDelimiter("\\Z").next().split("[\\r\\n]+"));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static Integer CheckerIndex = 0;
    private static String TextGetNext(){
        if (CheckerIndex > text.size() - 1){
            return null;
        }
        String ReturnNext = text.get(CheckerIndex); //Очень редко даёт двум первым потокам одно и тоже предлжение.
        CheckerIndex++;
        return ReturnNext;
    }

    private static boolean TextHasNext(){
        return CheckerIndex < text.size();
    }

    static void TimeToLearn() {
        Out.info(0,"Learning starts at " + Thread.currentThread().getName());
        List<String> TargetSentence = null;
        if (file == null) {
            if (MultiThread.ThreadsNum > 1) {
                Out.info(0, "Ввод пользователем не может работать с многопотоком.");
                Out.info(0, "Запустите программу в один поток и пишите сколько душе егодно");
                System.exit(1);
            }
            Out.info(0, "Ввод пользователем");
            System.out.print("Напишите предложение: ");
            String input = new Scanner(System.in).nextLine();
            System.out.println(" ");
            text = Arrays.asList(input.toLowerCase().split("[\\r\\n]+"));
        }

        
        while (TextHasNext()) {
            int tempSentences = 0;
            int tempWords = 0;
            
            if (text != null){
                String TheSentence = TextGetNext();
                if (TheSentence == null || TheSentence.length() == 0){
                    Out.alert(0, "Массив пуст!");
                    break;
                }

                Out.info(1, "Предложение: " + TheSentence);
                TargetSentence = Arrays.asList(TheSentence.toLowerCase().split("[^\\S\\n]+"));
            } else break;

            DatabaseWorker.markov_chain_generateinfo("FirstWord", DropOther(false, TargetSentence.get(0)));
            for (int index = 0; index < TargetSentence.size(); index++){
                if (index + 1 < TargetSentence.size()) {
                    switch (TargetSentence.get(index).charAt(TargetSentence.get(index).length() - 1)) {
                        case '.':
                        case '?':
                        case '!':
                            Out.info(2, TargetSentence.get(index) + "  Конец предложения.  ");
                            tempSentences = tempSentences + 1;
                            tempWords = tempWords + 1;
                            //DatabaseWorker.markov_chain_main(DropOther(TargetSentence.get(index)), DropOther(TargetSentence.get(index + 1)));
                            //У нас же не должна выстраивать обычная связь между концом одного и началом другого предложения, ведь так?
                            //Так как Цепь Маркова не учитывает контекст, то и связи тут никакой нет.
                            DatabaseWorker.markov_chain_generateinfo("FirstWord", DropOther(false, TargetSentence.get(index + 1)));
                            DatabaseWorker.markov_chain_generateinfo("SentenceLengthList", tempWords);
                            tempWords = 0;
                            break;
                        case ',':
                            Out.info(2, TargetSentence.get(index) + "  --->  " + TargetSentence.get(index + 1));
                            tempWords = tempWords + 1;
                            DatabaseWorker.markov_chain_createchain(DropOther(true, TargetSentence.get(index)), DropOther(false, TargetSentence.get(index + 1)));
                            break;
                        default:
                            Out.info(2, TargetSentence.get(index) + "  --->  " + TargetSentence.get(index + 1));
                            tempWords = tempWords + 1;
                            DatabaseWorker.markov_chain_createchain(DropOther(true, TargetSentence.get(index)), DropOther(false, TargetSentence.get(index + 1)));
                            break;
                    }
                } else {
                    Out.info(2, DropOther(true, TargetSentence.get(index)) + "  Конец массива.");
                    tempSentences = tempSentences + 1;
                    tempWords = tempWords + 1;
                    DatabaseWorker.markov_chain_generateinfo("SentenceLengthList", tempWords);
                    tempWords = 0;
                }
                Out.progressbar(index, TargetSentence.size());
            }

            DatabaseWorker.markov_chain_sentenceaveragelength(TargetSentence.size(), tempSentences);
            DatabaseWorker.markov_chain_generateinfo("SentencesPerRequest", tempSentences);
            Out.info(1,"Всего предложений: " + tempSentences + ", слов в предложении: "+ TargetSentence.size());
            tempSentences = 0;
            tempWords = 0;

            Out.info(0,"Готово! Жду следующий реквест...");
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