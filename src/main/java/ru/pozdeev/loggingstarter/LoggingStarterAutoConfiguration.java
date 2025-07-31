package ru.pozdeev.loggingstarter;

import java.time.LocalDateTime;

public class LoggingStarterAutoConfiguration {

    public static void println (String string) {
        var output = String.format("%s [ %s ] %s", LocalDateTime.now(), Thread.currentThread().getName(), string);
        System.out.println(output);
    }
}
