
package kz.iitu.carrental.repository;

import kz.iitu.carrental.model.Identifiable;
import java.util.*;

public class Repository<T extends Identifiable> {
    private final Map<String, T> items = new LinkedHashMap<>();

    public void add(T item) { items.put(item.getId(), item); }
    public Optional<T> findById(String id) { return Optional.ofNullable(items.get(id)); }
    public List<T> findAll() { return new ArrayList<>(items.values()); }
    public boolean remove(String id) { return items.remove(id) != null; }
    public int size() { return items.size(); }
}
