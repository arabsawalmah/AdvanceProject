package hotelhub.command;

import hotelhub.exception.HotelException;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.notification.AuditLog;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * «Invoker»: runs commands and keeps multi-level undo / redo stacks.
 * Every execute, undo, redo (and refused undo) is written to the audit log.
 */
public class CommandHistory {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog audit;

    public CommandHistory(AuditLog audit) {
        this.audit = audit;
    }

    public void run(Command c) {
        c.execute();
        undoStack.push(c);
        redoStack.clear();
        audit.record("EXECUTE " + c.description());
    }

    /** @return what was undone. A command whose undo is refused stays on the undo stack. */
    public String undo() {
        if (undoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to undo");
        }
        Command c = undoStack.peek();
        try {
            c.undo();
        } catch (HotelException e) {
            audit.record("UNDO REFUSED " + c.description() + " - " + e.getMessage());
            throw e;
        }
        undoStack.pop();
        redoStack.push(c);
        audit.record("UNDO " + c.description());
        return c.description();
    }

    /** @return what was redone. */
    public String redo() {
        if (redoStack.isEmpty()) {
            throw new UndoNotAllowedException("Nothing to redo");
        }
        Command c = redoStack.peek();
        c.execute();
        redoStack.pop();
        undoStack.push(c);
        audit.record("REDO " + c.description());
        return c.description();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}
