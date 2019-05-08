package com.aspirin;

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

    static boolean hack = true;

    static void TimeToGenerate() {
        Out.info(0,"Generate");

        while (hack){
            StringBuilder Sentence = new StringBuilder(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "firstword",GenerateType,RandomLimit));
            String NextWord = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, Sentence.toString(),GenerateType,RandomLimit);

            Integer SentencesLength;
            SentencesLength = Integer.valueOf(DatabaseWorker.markov_chain_getdata(Main.SecondaryDatabase, "sentencelengthlist",GenerateType,RandomLimit));
            Out.info(3, "Length: " + SentencesLength + " Firstword: " + Sentence );

            for (int index = 1; index < SentencesLength; index++) {
                Sentence.append(" ").append(NextWord);
                String WordBuffer;

                do {
                    WordBuffer = DatabaseWorker.markov_chain_getdata(Main.PrimaryDatabase, NextWord, GenerateType, RandomLimit);
                    //тут бесконечный цикл, исправь!
                } while (WordBuffer == null);

                NextWord = WordBuffer;
                Out.info(2, "+ " + NextWord);
                Out.progressbar(index, SentencesLength);
            }

            Sentence.append(".");
            Out.info(0,"Result: " + Sentence);

            hack = false;
        }
    }

}
