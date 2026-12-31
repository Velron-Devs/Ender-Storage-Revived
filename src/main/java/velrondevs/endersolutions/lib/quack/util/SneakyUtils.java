package velrondevs.endersolutions.lib.quack.util;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.function.*;

public class SneakyUtils {

    private static final Runnable NULL_RUNNABLE = () -> { };
    private static final Callable<Object> NULL_CALLABLE = () -> null;
    private static final Supplier<Object> NULL_SUPPLIER = () -> null;
    private static final Consumer<Object> NULL_CONSUMER = e -> { };
    private static final Predicate<Object> TRUE = e -> true;
    private static final Predicate<Object> FALSE = e -> false;
    private static final BinaryOperator<Object> FIRST = (a, b) -> a;
    private static final BinaryOperator<Object> LAST = (a, b) -> b;
    private static final Supplier<NotPossibleException> NOT_POSSIBLE = () -> NotPossibleException.INSTANCE;

    public static Runnable none() {
        return NULL_RUNNABLE;
    }

    public static <T> Callable<T> nullC() {
        return unsafeCast(NULL_CALLABLE);
    }

    public static <T> Supplier<T> nullS() {
        return unsafeCast(NULL_SUPPLIER);
    }

    public static <T> Consumer<T> nullCons() {
        return unsafeCast(NULL_CONSUMER);
    }

    public static <T> Predicate<T> trueP() {
        return unsafeCast(TRUE);
    }

    public static <T> Predicate<T> falseP() {
        return unsafeCast(FALSE);
    }

    public static <T> BinaryOperator<T> first() {
        return unsafeCast(FIRST);
    }

    public static <T> BinaryOperator<T> last() {
        return unsafeCast(LAST);
    }

    public static Runnable concat(Runnable a, Runnable b) {
        return () -> {
            a.run();
            b.run();
        };
    }

    public static Supplier<NotPossibleException> notPossible() {
        return NOT_POSSIBLE;
    }

    public static void sneaky(ThrowingRunnable<Throwable> tr) {
        try {
            tr.run();
        } catch (Throwable ex) {
            throwUnchecked(ex);
        }
    }

    public static Runnable sneak(ThrowingRunnable<Throwable> tr) {
        return () -> sneaky(tr);
    }

    public static <T> Consumer<T> sneak(ThrowingConsumer<T, Throwable> cons) {
        return e -> {
            try {
                cons.accept(e);
            } catch (Throwable ex) {
                throwUnchecked(ex);
            }
        };
    }

    public static <T> T sneaky(ThrowingSupplier<T, Throwable> sup) {
        try {
            return sup.get();
        } catch (Throwable ex) {
            throwUnchecked(ex);
            return null;
        }
    }

    public static <T> Supplier<T> sneak(ThrowingSupplier<T, Throwable> sup) {
        return () -> sneaky(sup);
    }

    public static <T, R> Function<T, R> sneak(ThrowingFunction<T, R, Throwable> tf) {
        return e -> {
            try {
                return tf.apply(e);
            } catch (Throwable ex) {
                throwUnchecked(ex);
                return null;
            }
        };
    }

    @Nullable
    @Contract ("null->null;!null->!null")
    @SuppressWarnings ("unchecked")
    public static <T> T unsafeCast(@Nullable Object object) {
        return (T) object;
    }

    public static <T extends Throwable> void throwUnchecked(Throwable t) throws T {
        throw SneakyUtils.<T>unsafeCast(t);
    }

    public interface ThrowingRunnable<E extends Throwable> {

        void run() throws E;
    }

    public interface ThrowingConsumer<T, E extends Throwable> {

        void accept(T thing) throws E;
    }

    public interface ThrowingSupplier<T, E extends Throwable> {

        T get() throws E;
    }

    public interface ThrowingFunction<T, R, E extends Throwable> {

        R apply(T thing) throws E;
    }

    public static class NotPossibleException extends RuntimeException {

        public static NotPossibleException INSTANCE = new NotPossibleException();

        private NotPossibleException() {
        }

        public NotPossibleException(String message) {
            super(message);
        }
    }
}
