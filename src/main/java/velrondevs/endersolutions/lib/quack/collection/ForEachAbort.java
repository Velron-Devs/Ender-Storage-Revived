package velrondevs.endersolutions.lib.quack.collection;

class ForEachAbort extends RuntimeException {

    @Override
    public Throwable fillInStackTrace() {
        return this;
    }
}
