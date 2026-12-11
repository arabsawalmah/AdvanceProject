package hotelhub.command;

/** «Command». */
public interface Command {

    void execute();

    void undo();

    String description();
}
