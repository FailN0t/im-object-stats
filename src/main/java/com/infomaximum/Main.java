package com.infomaximum;

import com.infomaximum.stats.app.ConsoleApp;

public class Main {
    public static void main(String[] args) {
        System.out.println("im-object-stats: введите путь к файлу или 'exit'");
        new ConsoleApp().run();
    }
}