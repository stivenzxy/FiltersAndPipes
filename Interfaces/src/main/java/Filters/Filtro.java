package Filters;

public interface Filtro<I, R> {
    R execute(I input);
}
