package com.vrs.dao;
import com.vrs.models.User;
import java.util.*;
import java.util.stream.Collectors;

public class UserDAO {
    private static final Map<String,User> store = new LinkedHashMap<>();
    public void   save(User u)          { store.put(u.getUserId(), u); }
    public User   findById(String id)   { return store.get(id); }
    public User   findByEmail(String e) { return store.values().stream().filter(u->u.getEmail().equalsIgnoreCase(e)).findFirst().orElse(null); }
    public List<User> findAll()         { return new ArrayList<>(store.values()); }
    public void   delete(String id)     { store.remove(id); }
}
