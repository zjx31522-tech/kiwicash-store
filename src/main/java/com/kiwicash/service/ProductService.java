package com.kiwicash.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.kiwicash.entity.Product;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ExecutionException;

@Service
public class ProductService {

    private final Firestore firestore;
    private static final String COLLECTION_NAME = "products";

    public ProductService(Firestore firestore) {
        this.firestore = firestore;
    }

    public List<Product> getAllProducts() throws ExecutionException, InterruptedException {
        return getProductsByQuery(firestore.collection(COLLECTION_NAME)
                .whereEqualTo("active", true)
                .orderBy("createdAt", Query.Direction.DESCENDING));
    }

    public List<Product> getProductsByCategory(String category) throws ExecutionException, InterruptedException {
        return getProductsByQuery(firestore.collection(COLLECTION_NAME)
                .whereEqualTo("active", true)
                .whereEqualTo("category", category));
    }

    private List<Product> getProductsByQuery(Query query) throws ExecutionException, InterruptedException {
        ApiFuture<QuerySnapshot> querySnapshot = query.get();
        List<Product> productList = new ArrayList<>();
        
        for (DocumentSnapshot document : querySnapshot.get().getDocuments()) {
            Product product = document.toObject(Product.class);
            if (product != null) {
                product.setId(document.getId());
                productList.add(product);
            }
        }
        
        return productList;
    }

    public Product getProductById(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        DocumentSnapshot document = docRef.get().get();
        
        if (document.exists()) {
            Product product = document.toObject(Product.class);
            if (product != null) {
                product.setId(document.getId());
            }
            return product;
        }
        return null;
    }

    public String createProduct(Product product) throws ExecutionException, InterruptedException {
        product.setUpdatedAt(LocalDateTime.now());
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document();
        ApiFuture<WriteResult> result = docRef.set(product);
        result.get();
        return docRef.getId();
    }

    public void updateProduct(String id, Product product) throws ExecutionException, InterruptedException {
        product.setUpdatedAt(LocalDateTime.now());
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        ApiFuture<WriteResult> result = docRef.set(product, SetOptions.merge());
        result.get();
    }

    public void deleteProduct(String id) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(id);
        Map<String, Object> updates = new HashMap<>();
        updates.put("active", false);
        updates.put("updatedAt", LocalDateTime.now());
        docRef.update(updates).get();
    }

    public void updateStock(String productId, Integer newStock) throws ExecutionException, InterruptedException {
        DocumentReference docRef = firestore.collection(COLLECTION_NAME).document(productId);
        Map<String, Object> updates = new HashMap<>();
        updates.put("stock", newStock);
        updates.put("updatedAt", LocalDateTime.now());
        docRef.update(updates).get();
    }

    public List<String> getCategories() {
        return Arrays.asList("Smartphones", "Laptops", "Tablets", "Audífonos", "Accesorios");
    }
}