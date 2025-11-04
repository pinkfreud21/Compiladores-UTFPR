import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;


public class FileScan {
    // BufferedReader aparentemente e bom pq usa matriz nos esquemas (Fonte?: achei na deepweeb)
    private BufferedReader bReader;

    public FileScan(String filename) {
        try{
            this.bReader = new BufferedReader(new FileReader(filename)); // ta lendo o arquivo
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }
    // bagulho pra ler as proximas linhas do arquivo
    public String nextLine() {
        String line = null;

        try {
            line = bReader.readLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return line;
    }

}
