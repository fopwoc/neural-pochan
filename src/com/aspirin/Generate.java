package com.aspirin;

import java.util.ArrayList;
import java.util.Objects;

class Generate {
    private static Integer GenerateType = 1;
    private static Integer RandomLimit = 1;
    private static boolean FirstWordsFullRandom = false;
    Generate(Integer GenerateType, Integer RandomLimit, boolean FirstWordsFullRandom){
        if (GenerateType == null || RandomLimit == null || GenerateType > 5 || GenerateType < 0 || RandomLimit <= 0){
            throw new IllegalArgumentException();
        }
        Generate.GenerateType = GenerateType;
        Generate.RandomLimit = RandomLimit;
        Generate.FirstWordsFullRandom = FirstWordsFullRandom;
    }

    static void TimeToGenerate() {
        Out.info(0,"Generating starts at Thread " + Thread.currentThread().getName());

        while (true){
            ArrayList<String> Sentence = new ArrayList<>();
            if (FirstWordsFullRandom) {
                Sentence.add(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "firstword", 1, 1));
            } else {
                Sentence.add(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "firstword", GenerateType, RandomLimit));
            }

            String NextWord = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, Sentence.get(0), GenerateType, RandomLimit);
            if (NextWord == null) {
                Out.alert(2,"Firstword ведёт вникуда, презапускаю цикл...");
                continue;
            }

            Integer SentencesLength = Integer.valueOf(Objects.requireNonNull(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "sentencelengthlist", GenerateType, RandomLimit)));
            Out.info(3, "Length: " + SentencesLength + " Firstword: " + Sentence.get(0) );
            Out.info(2, "+ " + NextWord);

            int infloop = 0;
            for (int index = 1; index < SentencesLength; index++) {
                Sentence.add(NextWord);

                NextWord = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, NextWord, GenerateType, RandomLimit);

                if (NextWord == null){
                    Out.alert(2, "Null в " + index + " шаге цикла, делаю откат на слово назад.");
                    Sentence.remove(index);
                    NextWord = Sentence.get(index - 1);
                    index = index - 1;
                    infloop++;

                    if (index < 1){
                        Out.alert(2, "Firstword вывел массив в минус. Запускаю цикл заново");
                        Sentence.clear();
                        break;
                    }

                    if (infloop >= RandomLimit){
                        Out.alert(2, "Бесконечный цикл! Запускаю заново...");
                        Sentence.clear();
                        break;
                    }
                    continue;
                }

                infloop = 0;
                Out.info(2, "+ " + NextWord);
                Out.progressbar(index, SentencesLength);
            }

            if (Sentence.size() == 0) continue;

            StringBuilder result = new StringBuilder();
            for (String s : Sentence) {
                if (s.equals("SomeSymbol")){
                    s = DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "SomeSymbol", GenerateType, RandomLimit);
                } else if (s.equals("SomeNumber")){
                    s = DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "SomeNumber", GenerateType, RandomLimit);
                }
                result.append(" ").append(s);
            }

            result.append(".");
            Out.info(0,"Result:" + result);
        }
    }

}
