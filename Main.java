import java.io.File;
import java.util.Scanner;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.lang.Thread;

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

       
        Thread TH1=new Thread(new FileReader(args));
        Thread TH2=new Thread(new operationAnalyzer()); 
      try{
          TH1.start();
        TH1.join(); 
       
        TH2.start();
        TH2.join();
      }catch(Exception e){
            System.out.println("Thread error: " + e.getMessage());
      }

    
      

    }

}
