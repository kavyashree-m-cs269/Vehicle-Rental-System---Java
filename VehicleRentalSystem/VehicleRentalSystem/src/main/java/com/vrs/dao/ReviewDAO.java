package com.vrs.dao;
import com.vrs.models.Review;
import java.util.*;
import java.util.stream.Collectors;

public class ReviewDAO {
    private static final Map<String,Review> store = new LinkedHashMap<>();
    public void   save(Review r)        { store.put(r.getReviewId(), r); }
    public Review findById(String id)   { return store.get(id); }
    public List<Review> findByVehicle(String vid){ return store.values().stream().filter(r->r.getVehicleId().equals(vid)).collect(Collectors.toList()); }
    public List<Review> findAll()       { return new ArrayList<>(store.values()); }
}
