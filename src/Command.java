package src;
import static src.Print.*;

public class Command {
    private String[] words ;
    CommandFunction commandFunction = null;

    public Command ( String[] words ) {
        this.words = words;
        commandFunction = new CommandFunction(words);
    }
    public void function() {
        commandFunction.handleCommand();
    }

}
