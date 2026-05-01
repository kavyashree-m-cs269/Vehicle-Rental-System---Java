package com.vrs.dao;
import com.vrs.models.Insurance;
import java.util.*;

public class InsuranceDAO {
    private static final Map<String,Insurance> store = new LinkedHashMap<>();
    public void      save(Insurance i)     { store.put(i.getPolicyId(), i); }
    public Insurance findById(String id)   { return store.get(id); }
    public Insurance findByVehicle(String vid){ return store.values().stream().filter(i->i.getVehicleId().equals(vid)).findFirst().orElse(null); }
    public List<Insurance> findAll()       { return new ArrayList<>(store.values()); }
}
