import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import src.* ;

import static src.Print.println;

public class Test {
    public static void main(String[] args) {

//        PrintStream originalOut = System.out;
//        String filePath = "output.txt";
//        PrintStream fileOut = new PrintStream(new FileOutputStream(filePath, true));
//        System.setOut(fileOut);

        Scanner scanner = new Scanner(System.in);
        //String[] temp = new String[500];
        String s ;
        int num = 0;
        while(scanner.hasNext()) {
            s = scanner.nextLine();
            if(s.isBlank()) continue;
            //temp[num++] = s;
            String[] words = s.split("\\s+");
            Command command = new Command(words);
            command.function();
        }
        //println(num-2 + " " + temp[num-2]);
        //println(num-1 + " " + temp[num-1]);
//        System.setOut(originalOut);
    }
}
