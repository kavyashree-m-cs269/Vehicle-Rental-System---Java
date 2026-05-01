package com.vrs.dao;
import com.vrs.models.Payment;
import java.util.*;
import java.util.stream.Collectors;

public class PaymentDAO {
    private static final Map<String,Payment> store = new LinkedHashMap<>();
    public void   save(Payment p)       { store.put(p.getPaymentId(), p); }
    public Payment findById(String id)  { return store.get(id); }
    public Payment findByBookingId(String bid) { return store.values().stream().filter(p->p.getBookingId().equals(bid)).findFirst().orElse(null); }
    public List<Payment> findAll()      { return new ArrayList<>(store.values()); }
}
