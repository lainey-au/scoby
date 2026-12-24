package au.lainey.scoby;

public interface ThrowableRunnable<T extends Throwable> {

    void run() throws T;

    public static <T extends Exception> void wrap(ThrowableRunnable<T> runnable) {
        try {
            runnable.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
