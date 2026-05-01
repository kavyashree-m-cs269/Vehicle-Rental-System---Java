package com.vrs.dao;
import com.vrs.models.Booking;
import java.util.*;
import java.util.stream.Collectors;

public class BookingDAO {
    private static final Map<String,Booking> store = new LinkedHashMap<>();
    public void   save(Booking b)       { store.put(b.getBookingId(), b); }
    public Booking findById(String id)  { return store.get(id); }
    public List<Booking> findByCustomer(String cid) { return store.values().stream().filter(b->b.getCustomerId().equals(cid)).collect(Collectors.toList()); }
    public List<Booking> findAll()      { return new ArrayList<>(store.values()); }
}
