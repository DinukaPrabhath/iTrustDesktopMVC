package ui;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.SwingWorker;

/** Runs blocking work (database calls) off the Event Dispatch Thread. */
public final class Async {

    private Async() { }

    /** Runs {@code work} on a background thread, then {@code done} on the EDT. */
    public static <T> void run(Supplier<T> work, Consumer<T> done) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() {
                return work.get();
            }

            @Override
            protected void done() {
                try {
                    done.accept(get());
                } catch (Exception e) {
                    java.util.logging.Logger.getLogger(Async.class.getName())
                            .log(java.util.logging.Level.SEVERE, "Background task failed", e);
                }
            }
        }.execute();
    }
}
