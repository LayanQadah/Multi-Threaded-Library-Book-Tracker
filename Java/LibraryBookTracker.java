import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

// فئة الكتاب كما هي في كودك
class Book implements Comparable<Book> {
    String title, author, isbn;
    int copies;

    public Book(String t, String a, String i, int c) {
        this.title = t; this.author = a; this.isbn = i; this.copies = c;
    }

    @Override
    public int compareTo(Book other) {
        return this.title.compareToIgnoreCase(other.title);
    }
}

public class LibraryBookTracker {
    public static ArrayList<Book> list = new ArrayList<>();
    public static int validCount = 0, searchResults = 0, booksAdded = 0, errorCount = 0;

    public static void main(String[] args) {
        try {
            if (args.length < 2) {
                System.out.println("Usage: java LibraryBookTracker <filename> <operation>");
                return;
            }

            String filePath = args[0];

            // ربط المهام بالخيوط
            FileReader fileTask = new FileReader(filePath, list);
            OperationAnalyzer opTask = new OperationAnalyzer(args[1], filePath, list);

            Thread t1 = new Thread(fileTask);
            Thread t2 = new Thread(opTask);

            // تشغيل وانتظار الثريد الأول (القراءة)
            t1.start();
            t1.join(); 

            // تشغيل وانتظار الثريد الثاني (التحليل والطباعة)
            t2.start();
            t2.join(); 

        } catch (Exception e) {
            System.out.println("Main Error: " + e.getMessage());
            errorCount++;
        } finally {
            // طباعة الإحصائيات في النهاية
            System.out.println("\n--- Statistics ---");
            System.out.println("Valid records processed: " + validCount);
            System.out.println("Search results: " + searchResults);
            System.out.println("Books added: " + booksAdded);
            System.out.println("Errors encountered: " + errorCount);
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

  
    public static Book parseLine(String s) throws Exception {
        String[] p = s.split(":");
        if (p.length != 4) throw new Exception("Incomplete data");
        String t = p[0].trim();
        String a = p[1].trim();
        String i = p[2].trim();
        int c = Integer.parseInt(p[3].trim());
        return new Book(t, a, i, c);
    }

    public static void saveToFile(File f) throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter(f));
        for (Book b : list) {
            pw.println(b.title + ":" + b.author + ":" + b.isbn + ":" + b.copies);
        }
        pw.close();
    }

    public static void printHeader() {
        System.out.printf("%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
        System.out.println("---------------------------------------------------------------------------");
    }

    public static void printRow(Book b) {
        System.out.printf("%-30s %-20s %-15s %5d\n", b.title, b.author, b.isbn, b.copies);
    }

    public static void logError(String data, Exception e) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("errors.log", true))) {
            pw.println("[" + LocalDateTime.now() + "] INVALID: " + data + " | " + e.toString());
        } catch (IOException ignored) {}
    }
}