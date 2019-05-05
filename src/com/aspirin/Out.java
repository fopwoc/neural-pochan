package com.aspirin;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;

class Out {
    private static Integer SysPriorityLevel = 0;
    public Out (Integer Level) {
        Out.SysPriorityLevel = Level;
    }

    static void info(Integer MessagePriotiry, String message) {
        if (SysPriorityLevel >= MessagePriotiry) {
            System.out.println("[info]" + CurrentTime() + ": " + message);
        }
    }
    static void alert(Integer MessagePriotiry, String message){
        if (SysPriorityLevel >= MessagePriotiry) {
            System.out.println("[ALERT]" + CurrentTime() + ": " + message);
        }
    }

    @NotNull
    private static String CurrentTime() {
        return DateTimeFormatter.ofPattern("HH:mm:ss").format(java.time.LocalTime.now());
    }
}

