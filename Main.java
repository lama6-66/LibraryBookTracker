import java.io.File;
import java.util.Scanner;
import java.io.FileWriter;
import java.time.LocalDateTime;

class Main {
    public static void logError(String path, String text, Exception e) {
        try {
            FileWriter fw = new FileWriter(new File(new File(path).getParent(), "errors.log"), true);
            fw.write("(" + LocalDateTime.now() + ") INVALID: \"" + text + "\" - " + e.toString() + "\n");
            fw.close();
        } catch (Exception ex) {
            System.out.println("Log error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {

        for (int i = 0; i < args.length; i++) {
            System.out.println((i + 1) + "argument: " + args[i]);

        }

        int validRecords = 0;
        int searchResults = 0;
        int errorCount = 0;
        int booksAdded = 0;

        try {

            if (args.length < 2) {
                throw new InsufficientArgumentsException(
                        "Please provide at least two arguments: the file name and the book entry.");
            }

            String FirstInput = args[0];
            String SecondInput = args[1];

            if (!FirstInput.endsWith(".txt")) {
                throw new InvalidFileNameException("The File must end with .txt ");

            }

            File file = new File(FirstInput);

            File parant = file.getParentFile();
            if (parant != null && !parant.exists()) {
                parant.mkdirs();
                System.out.println("The directory is created successfully");
            }

            if (!file.exists()) {
                file.createNewFile();
                System.out.println("The File is created successfully");
            }

            String newISBN = SecondInput.contains(":") ? SecondInput.split(":")[2].trim() : SecondInput.trim();
            if (!SecondInput.contains(":") &&
                    (newISBN.length() != 13 || !newISBN.matches("[0-9]+"))) {

                throw new InvalidISBNException(
                        "ISBN must be exactly 13 digits and numeric.");
            }
            boolean isbnExists = false;

            Scanner s = new Scanner(file);
            String Title;
            String Author;
            String ISBN;
            String Copies;

            System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN",
                    "Copies");
            System.out.println("-----------------------------------------------------------------------");
            while (s.hasNextLine()) {
                boolean empty = false;
                String line = s.nextLine();
                String[] part = line.split(":");

                if (part.length == 4) {
                    for (int i = 0; i < part.length; i++) {
                        if (part[i].trim().isEmpty() || part[i].trim().equals("null")) {
                            empty = true;
                            break;
                        }
                    }
                    if (empty == true) {
                        System.out.println("This Line can not be empty or null ");
                    } else {
                        validRecords++;
                        Title = part[0];
                        Author = part[1];
                        ISBN = part[2];
                        Copies = part[3];
                        System.out.printf("%-30s %-20s %-15s %5s%n", Title, Author, ISBN, Integer.parseInt(Copies));

                    }
                } else {

                    logError(FirstInput, line, new MalformedBookEntryException(
                            "Each line must have exactly 4 parts separated by colons."));
                    errorCount++;
                }

                if (part.length >= 3) {

                    if (part[2].trim().equals(newISBN)) {
                        searchResults++;
                        isbnExists = true;
                        System.out.println("Found existing ISBN: " + line);
                    }
                } else if (SecondInput.contains(":") && SecondInput.length() != 13) {
                    System.out.println("Fund by Title" + line);
                }
            }

            s.close();

            if (isbnExists) {
                System.out.println("This ISBN already exists.");
            } else if (SecondInput.contains(":")) {
                FileWriter r = new FileWriter(file, true);
                r.write(SecondInput + "\n");
                r.close();
                booksAdded++;
                System.out.println("The book was added successfully!");
            }

            // FileWriter r = new FileWriter(file, true);
            // if (SecondInput.trim().contains(":")) {
            // r.write(SecondInput + "\n");

            // }
            // r.close();
        } catch (InvalidFileNameException e) {
            errorCount++;
            System.out.println("Error: " + e);

        } catch (InsufficientArgumentsException e) {
            errorCount++;
            System.out.println("Error: " + e);
        } catch (InvalidISBNException e) {
            errorCount++;
            System.out.println("Error: " + e);
        } catch (Exception e) {
            errorCount++;
            System.out.println("Error: " + e);
        }

        System.out.println("\n***********************************");
        System.out.println("Valid records processed: " + validRecords);
        System.out.println("Search results found: " + searchResults);
        System.out.println("Books added: " + booksAdded);
        System.out.println("Errors encountered: " + errorCount);
        System.out.println("***********************************");
    }

}
