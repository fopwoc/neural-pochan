package com.aspirin;

import java.util.ArrayList;
import java.util.Objects;

class Generate {

    private static Integer GenerateType = 1;
    private static Integer RandomLimit = 1;

    Generate(Integer GenerateType, Integer RandomLimit){
        if (GenerateType == null || RandomLimit == null || GenerateType > 5 || GenerateType < 0 || RandomLimit <= 0){
            throw new IllegalArgumentException();
        }
        Generate.GenerateType = GenerateType;
        Generate.RandomLimit = RandomLimit;
    }

    static void TimeToGenerate() {
        Out.info(0,"Generating starts at " + Thread.currentThread().getName());

        while (true){
            ArrayList<String> Sentence = new ArrayList<>();
            Sentence.add(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "firstword", GenerateType, RandomLimit));
            String NextWord = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, Sentence.get(0), GenerateType, RandomLimit);

            Integer SentencesLength;
            SentencesLength = Integer.valueOf(Objects.requireNonNull(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "sentencelengthlist", GenerateType, RandomLimit)));
            Out.info(3, "Length: " + SentencesLength + " Firstword: " + Sentence.get(0) );
            Out.info(2, "+ " + NextWord);

            for (int index = 1; index < SentencesLength; index++) {
                Sentence.add(NextWord);

                NextWord = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, NextWord, GenerateType, RandomLimit);

                if (NextWord == null){
                    Out.alert(2, "Null в " + index + " шаге цикла, делаю откат на слово назад.");
                    NextWord = Sentence.get(index - 1);
                    index = index - 1;
                    continue;
                }
                Out.info(2, "+ " + NextWord);
                Out.progressbar(index, SentencesLength);
            }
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
