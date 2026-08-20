package utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * A small generic, reusable in-memory store.
 * Demonstrates a user-defined generic class (as opposed to
 * simply using built-in generics like List<T>).
 *
 * @param <T> the type of item stored in this repository
 */
public class Repository<T> {
    private final List<T> items;

    public Repository() {
        this.items = new ArrayList<>();
    }

    public void add(T item) {
        items.add(item);
    }

    public boolean remove(T item) {
        return items.remove(item);
    }

    public List<T> getAll() {
        return new ArrayList<>(items);
    }

    public int size() {
        return items.size();
    }

    /**
     * Generic search: returns the first item matching the given
     * predicate, or null if none match.
     */
    public T findFirst(Predicate<T> condition) {
        for (T item : items) {
            if (condition.test(item)) {
                return item;
            }
        }
        return null;
    }

    /**
     * Generic filter: returns all items matching the given predicate.
     */
    public List<T> findAll(Predicate<T> condition) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            if (condition.test(item)) {
                result.add(item);
            }
        }
        return result;
    }
}
