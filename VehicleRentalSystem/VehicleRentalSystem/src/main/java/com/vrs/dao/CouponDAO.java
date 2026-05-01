package com.vrs.dao;
import com.vrs.models.Coupon;
import java.util.*;
import java.util.stream.Collectors;

public class CouponDAO {
    private static final Map<String,Coupon> store = new LinkedHashMap<>();
    public void   save(Coupon c)        { store.put(c.getCouponId(), c); }
    public Coupon findById(String id)   { return store.get(id); }
    public Coupon findByCode(String code){ return store.values().stream().filter(c->c.getCode().equalsIgnoreCase(code)).findFirst().orElse(null); }
    public List<Coupon> findAll()       { return new ArrayList<>(store.values()); }
}
