package com.kiwicash.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.kiwicash.entity.User;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;

@Service
public class UserService {

    private final Firestore firestore;
    private static final String COLLECTION_NAME = "users";

    public UserService(Firestore firestore) {
        this.firestore = firestore;
    }

    public User getUserById(String uid) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
        DocumentSnapshot document = docRef.get().get();
        
        if (document.exists()) {
            User user = document.toObject(User.class);
            if (user != null) {
                user.setUid(document.getId());
            }
            return user;
        }
        return null;
    }

    public void createUser(User user) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(user.getUid());
        ApiFuture<WriteResult> result = docRef.set(user);
        result.get();
    }

    public void updateUserRole(String uid, String role) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(uid);
        docRef.update("role", role).get();
    }

    public long getUserCount() throws ExecutionException, InterruptedException {
        AggregateQuerySnapshot snapshot = firestore.collection(COLLECTION_NAME)
                .count()
                .get()
                .get();
        return snapshot.getCount();
    }
}