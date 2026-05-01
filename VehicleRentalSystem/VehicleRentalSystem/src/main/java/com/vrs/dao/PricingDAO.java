package com.vrs.dao;
import com.vrs.models.Pricing;
import java.util.*;
import java.util.stream.Collectors;

public class PricingDAO {
    private static final Map<String,Pricing> store = new LinkedHashMap<>();
    public void    save(Pricing p)      { store.put(p.getPricingId(), p); }
    public Pricing findById(String id)  { return store.get(id); }
    public Pricing findByType(String t) { return store.values().stream().filter(p->p.getVehicleType().equalsIgnoreCase(t)).findFirst().orElse(null); }
    public List<Pricing> findAll()      { return new ArrayList<>(store.values()); }
}
