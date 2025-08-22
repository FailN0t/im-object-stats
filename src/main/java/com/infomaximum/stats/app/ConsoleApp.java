package com.infomaximum.stats.app;

import com.infomaximum.stats.output.ConsoleRenderer;
import com.infomaximum.stats.processing.FileProcessor;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Scanner;

public final class ConsoleApp {
    public void run() {
        try (Scanner scanner = new Scanner(System.in)) {
            FileProcessor processor = new FileProcessor();
            ConsoleRenderer renderer = new ConsoleRenderer();
            printHelp();
            while (true) {
                System.out.print("> ");
                String line = scanner.nextLine();
                if (line == null) break;
                line = line.trim();
                if (line.equalsIgnoreCase("exit")) {
                    System.out.println("Выход");
                    break;
                }
                if (line.equalsIgnoreCase("help") || line.equals("?")) {
                    printHelp();
                    continue;
                }
                if (line.isEmpty()) continue;
                Path path;
                try {
                    path = Path.of(line);
                } catch (InvalidPathException ex) {
                    System.out.println("Некорректный путь: " + ex.getInput());
                    continue;
                }
                FileProcessor.Result result = processor.process(path);
                if (!result.ok) {
                    System.out.println(result.error);
                    continue;
                }
                renderer.render(result.total, result.errors, result.minWeight, result.maxWeight,
                        result.groupSums, result.duplicates);
            }
        }
    }

    private void printHelp() {
        System.out.println("im-object-stats — обработка больших CSV/JSON файлов (стриминг)\n" +
                "Команды:\n" +
                "  help или ?  - показать эту подсказку\n" +
                "  exit        - выйти из программы\n" +
                "\n" +
                "Как использовать:\n" +
                "  Введите полный путь к файлу CSV или JSON и нажмите Enter.\n" +
                "  Пример (Windows): C:\\data\\objects.csv\n" +
                "  Пример (Windows): D:\\logs\\objects.json\n" +
                "\n" +
                "Требуемый формат данных:\n" +
                "  CSV: заголовок group,type,number,weight\n" +
                "  JSON: массив объектов с полями group,type,number,weight\n");
    }
}


