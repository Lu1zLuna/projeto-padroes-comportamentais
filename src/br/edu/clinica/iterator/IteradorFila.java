package br.edu.clinica.iterator;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class IteradorFila<T> implements Iterator<T> {
    private final List<T> itens;
    private int indice;

    IteradorFila(List<T> itens) {
        this.itens = List.copyOf(itens);
    }

    @Override public boolean hasNext() {
        return indice < itens.size();
    }

    @Override public T next() {
        if (!hasNext()) throw new NoSuchElementException("não há próximo elemento na fila");
        return itens.get(indice++);
    }

    @Override public void remove() {
        throw new UnsupportedOperationException("o iterador não altera a fila");
    }
}
