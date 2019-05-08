package com.aspirin;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;

class Out {
    private static Integer MessegePrioiry = 2;
    Out(Integer MessegePrioiry) {
        if (MessegePrioiry < -1 || MessegePrioiry == null){
            throw new IllegalArgumentException();
        }
        Out.MessegePrioiry = MessegePrioiry;
    }

    static void info(Integer MessagePriotiry, String message) {
        if (MessegePrioiry >= MessagePriotiry) {
            System.out.println("[info]" + CurrentTime() + ": " + message);
        }
    }
    static void alert(Integer MessagePriotiry, String message){
        if (MessegePrioiry >= MessagePriotiry) {
            System.out.println("[ALERT]" + CurrentTime() + ": " + message);
        }
    }

    static void progressbar(Integer Current, Integer Total){
        Current = Current + 1;
        if (MessegePrioiry == 1) {
            if (Current > Total){
                throw new IllegalArgumentException();
            }
            timer("start");
            System.out.print("\r" + "[prog]" + CurrentTime() + ": " + Current + " of " + Total);
            if (Current == Total){
                System.out.print("\r" + "[prog]" + CurrentTime() + ": Done, " + timer("stop") + "sec." + "\n");
            }
        }
    }


    private static long StartTime = 0;
    private static long EndTime = 0;
    private static String timer(String Statement){
        String ReturnTime;
        switch (Statement){
            case "start":
                return null;
            case "stop":
                EndTime = System.currentTimeMillis();
                ReturnTime = String.valueOf((EndTime - StartTime)/1000);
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

