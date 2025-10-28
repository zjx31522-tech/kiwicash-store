package com.kiwicash.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.kiwicash.entity.Order;
import com.kiwicash.entity.OrderItem;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class OrderService {

    private final Firestore firestore;
    private static final String COLLECTION_NAME = "orders";

    public OrderService(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Order> getAllOrders() throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
        
        List<Order> orders = new ArrayList<>();
        for (DocumentSnapshot document : future.get().getDocuments()) {
            Order order = document.toObject(Order.class);
            if (order != null) {
                order.setId(document.getId());
                orders.add(order);
            }
        }
        return orders;
    }

    public List<Order> getOrdersByUser(String userId) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> future = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get();
        
        List<Order> orders = new ArrayList<>();
        for (DocumentSnapshot document : future.get().getDocuments()) {
            Order order = document.toObject(Order.class);
            if (order != null) {
                order.setId(document.getId());
                orders.add(order);
            }
        }
        return orders;
    }

    public String createOrder(Order order) throws ExecutionException, InterruptedException {
        order.setCreatedAt(LocalDateTime.now());
        order.calculateTotal();
        
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document();
        ApiFuture<WriteResult> result = docRef.set(order);
        result.get();
        return docRef.getId();
    }

    public void updateOrderStatus(String orderId, String status) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(orderId);
        docRef.update("status", status).get();
    }

    public Order getOrderById(String orderId) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(orderId);
        DocumentSnapshot document = docRef.get().get();
        
        if (document.exists()) {
            Order order = document.toObject(Order.class);
            if (order != null) {
                order.setId(document.getId());
            }
            return order;
        }
        return null;
    }
}