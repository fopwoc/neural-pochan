package com.aspirin;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

class Out {
    private static Integer MessegePrioiry = 2;
    Out(Integer MessegePrioiry) {
        if (MessegePrioiry < -1){
            throw new IllegalArgumentException();
        }
        Out.MessegePrioiry = MessegePrioiry;
    }

    static void info(Integer MessagePriotiry, String message) {
        if (MessegePrioiry >= MessagePriotiry) {
            System.out.println("[Info][Thread " + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + message);
        }
    }

    static void alert(Integer MessagePriotiry, String message){
        if (MessegePrioiry >= MessagePriotiry) {
            System.out.println("[ALERT][Thread " + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + message);
        }
    }

    static void progressbar(Integer Current, Integer Total){
        Current = Current + 1;
        if (MessegePrioiry == 1 && MultiThread.ThreadsNum == 1) {
            if (Current > Total){
                throw new IllegalArgumentException();
            }

            timer("start");
            System.out.print("\r" + "[prog][Thread " + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + Current + " of " + Total);
            if (Objects.equals(Current, Total)){
                System.out.print("\r" + "[prog][Thread " + Thread.currentThread().getName() + "] " + CurrentTime() + ": Done, " + timer("stop") + " sec." + "\n");
            }
        }
    }

    private static long StartTime = 0;
    private static String timer(String Statement){
        String ReturnTime;
        switch (Statement){
            case "start":
                if (StartTime == 0) StartTime = System.currentTimeMillis();
                return null;
            case "stop":
                ReturnTime = String.valueOf((double) (System.currentTimeMillis() - StartTime)/1000);
                StartTime = 0;
                return ReturnTime;
        }
        return null;
    }

    @NotNull
    private static String CurrentTime() {
        return DateTimeFormatter.ofPattern("HH:mm:ss").format(java.time.LocalTime.now());
    }
}

