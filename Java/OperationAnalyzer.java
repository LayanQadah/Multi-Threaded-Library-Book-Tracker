import java.io.*;
import java.util.*;

public class OperationAnalyzer implements Runnable {
    String op;
    String path;
    ArrayList<Book> myList;

    public OperationAnalyzer(String op, String path, ArrayList<Book> myList) {
        this.op = op;
        this.path = path;
        this.myList = myList;
    }

    public void run() {
        // رسالة بداية الخيط الثاني
        System.out.println("Thread 2: OperationAnalyzer starting..."); 
        try {
            if (op.contains(":")) {
                // إضافة كتاب جديد
                Book newBook = LibraryBookTracker.parseLine(op);
                myList.add(newBook);
                Collections.sort(myList);
                LibraryBookTracker.saveToFile(new File(path));
                LibraryBookTracker.printHeader();
                LibraryBookTracker.printRow(newBook);
                LibraryBookTracker.booksAdded = 1;
            } else if (op.length() == 13 && op.matches("\\d+")) {
                // بحث بـ ISBN
                LibraryBookTracker.printHeader();
                int found = 0;
                for (Book b : myList) {
                    if (b.isbn.equals(op)) {
                        LibraryBookTracker.printRow(b);
                        found++;
                    }
                }
                LibraryBookTracker.searchResults = found;
            } else {
                // بحث بالعنوان
                LibraryBookTracker.printHeader();
                for (Book b : myList) {
                    if (b.title.toLowerCase().contains(op.toLowerCase())) {
                        LibraryBookTracker.printRow(b);
                        LibraryBookTracker.searchResults++;
                    }
                }
            }
        } catch (Exception e) {
            LibraryBookTracker.logError(op, e);
            LibraryBookTracker.errorCount++;
        }
        // رسالة نهاية الثريد الثاني تظهر بعد الجدول
        System.out.println("\nThread 2: OperationAnalyzer finished."); 
    }
}