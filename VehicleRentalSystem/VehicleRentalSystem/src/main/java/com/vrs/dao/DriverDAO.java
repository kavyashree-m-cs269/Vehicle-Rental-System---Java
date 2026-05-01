package com.vrs.dao;
import com.vrs.models.Driver;
import java.util.*;
import java.util.stream.Collectors;

public class DriverDAO {
    private static final Map<String,Driver> store = new LinkedHashMap<>();
    public void   save(Driver d)        { store.put(d.getDriverId(), d); }
    public Driver findById(String id)   { return store.get(id); }
    public List<Driver> findApproved()  { return store.values().stream().filter(d->d.getApprovalStatus()==Driver.ApprovalStatus.APPROVED).collect(Collectors.toList()); }
    public List<Driver> findAll()       { return new ArrayList<>(store.values()); }
}
