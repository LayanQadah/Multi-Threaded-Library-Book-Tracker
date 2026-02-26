import java.io.*;
import java.util.*;

public class FileReader implements Runnable {
    String path;
    ArrayList<Book> myList;

    public FileReader(String path, ArrayList<Book> myList) {
        this.path = path;
        this.myList = myList;
    }

    public void run() {
        // رسالة بداية الثريد الأول
        System.out.println("Thread 1: FileReader starting..."); 
        try {
            File f = new File(path);
            if (!f.exists()) {
                f.createNewFile();
            }

            Scanner reader = new Scanner(f);
            while (reader.hasNextLine()) {
                String line = reader.nextLine();
                if (line.isEmpty()) continue;

                try {
                    // مناداة الميثود من الكلاس الأساسي
                    Book b = LibraryBookTracker.parseLine(line);
                    myList.add(b);
                    LibraryBookTracker.validCount++;
                } catch (Exception e) {
                    LibraryBookTracker.logError(line, e);
                    LibraryBookTracker.errorCount++;
                }
            }
            reader.close();
        } catch (Exception e) {
            System.out.println("File Error: " + e.getMessage());
        }
        // رسالة نهاية الثريد الأول
        System.out.println("Thread 1: FileReader finished completely."); 
    }
}