package com.demo.service;

import com.demo.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class UserService {
    private final Map<Integer, User> store = new ConcurrentHashMap<>();
    private final AtomicInteger idGen = new AtomicInteger(1);


    public UserService() {
// seed with a couple of users
        create(new User(0, "Alice", "alice@example.com"));
        create(new User(0, "Bob", "bob@example.com"));
    }


    public List<User> listAll() {
        return new ArrayList<>(store.values());
    }


    public User find(int id) {
        return store.get(id);
    }


    public User create(User u) {
        int id = idGen.getAndIncrement();
        u.setId(id);
        store.put(id, u);
        return u;
    }


    public User update(int id, User u) {
        if (!store.containsKey(id)) return null;
        u.setId(id);
        store.put(id, u);
        return u;
    }


    public boolean delete(int id) {
        return store.remove(id) != null;
    }
}