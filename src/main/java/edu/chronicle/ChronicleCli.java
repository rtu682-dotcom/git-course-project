package edu.chronicle;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;

public final class ChronicleCli {
    private ChronicleCli() {}

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IOException | IllegalArgumentException | java.time.DateTimeException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(String[] args) throws IOException {
        if (args.length == 0) {
            throw new IllegalArgumentException("Usage: add <text> | list | search <YYYY-MM-DD>");
        }
        Path path = Path.of(System.getProperty("chronicle.file", "journal.txt"));
        Journal journal = new Journal(path, Clock.systemUTC());
        switch (args[0])
        {
            case "add":
                if (args.length < 2)
                {
                    throw new IllegalArgumentException("add requires text.");
                }
                journal.add(String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length)));
                System.out.println("Entry added.");
                break;
            case "list":
                if (args.length != 1 && args.length != 3)
                {
                    throw new IllegalArgumentException("list takes two or no arguments.");
                }
                if (args.length == 1)
                {
                    journal.list().forEach(System.out::println);
                    break;
                }
                String command = args[1].trim();
                if (!command.equals("--limit"))
                {
                    throw new IllegalArgumentException("Unknown command: " + command);
                }
                int n;
                try
                {
                    n = Integer.parseInt(args[2].trim());
                    if (n<1)
                    {
                        throw new IllegalArgumentException("Limit must be a positive integer.");
                    }
                }
                catch (IllegalArgumentException e)
                {
                    throw new IllegalArgumentException("list requires integer.");
                }

                journal.list(n).forEach(System.out::println);
                break;

            case "search":
                if (args.length != 2)
                {
                    throw new IllegalArgumentException("search requires one ISO date.");
                }
                journal.search(LocalDate.parse(args[1])).forEach(System.out::println);
                break;


            default:
                throw new IllegalArgumentException("Unknown command: " + args[0]);
        }
    }
}
