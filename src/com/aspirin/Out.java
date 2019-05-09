package com.aspirin;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;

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
            System.out.println("[Info][" + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + message);
        }
    }
    static void alert(Integer MessagePriotiry, String message){
        if (MessegePrioiry >= MessagePriotiry) {
            System.out.println("[ALERT][" + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + message);
        }
    }

    static void progressbar(Integer Current, Integer Total){
        Current = Current + 1;
        if (MessegePrioiry == 1 && MultiThread.Threads == 1) {
            if (Current > Total){
                throw new IllegalArgumentException();
            }
            timer("start");
            System.out.print("\r" + "[prog][" + Thread.currentThread().getName() + "] " + CurrentTime() + ": " + Current + " of " + Total);
            if (Current == Total){
                System.out.print("\r" + "[prog][" + Thread.currentThread().getName() + "] " + CurrentTime() + ": Done, " + timer("stop") + "sec." + "\n");
            }
        }
    }

    private static long StartTime = 0;
    private static String timer(String Statement){
        String ReturnTime;
        switch (Statement){
            case "start":
                StartTime = System.currentTimeMillis();
                return null;
            case "stop":
                ReturnTime = String.valueOf((System.currentTimeMillis() - StartTime));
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

