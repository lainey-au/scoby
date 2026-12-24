package au.lainey.scoby;

public interface Result<T> {

    boolean isOk();

    T get();

    public static <T> Result<T> empty() {
        return new Result<T>() {
            @Override
            public boolean isOk() {
                return false;
            }

            @Override
            public T get() {
                throw new UnsupportedOperationException();
            }
        };
    }

    public static <T> Result<T> ok(T t) {
        return new OkResult<>(t);
    }

    record OkResult<T>(T t) implements Result<T> {

        @Override
        public boolean isOk() {
            return true;
        }

        @Override
        public T get() {
            return t;
        }
    }
}
