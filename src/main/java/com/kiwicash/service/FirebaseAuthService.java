package com.kiwicash.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.google.firebase.auth.UserRecord;
import com.kiwicash.entity.User;
import org.springframework.stereotype.Service;

@Service
public class FirebaseAuthService {

    private final FirebaseAuth firebaseAuth;

    public FirebaseAuthService(FirebaseAuth firebaseAuth) {
        this.firebaseAuth = firebaseAuth;
    }

    public User registerUser(String email, String password, String firstName, String lastName, String phone, String role) 
            throws FirebaseAuthException {
        
        // Crear usuario en Firebase Authentication
        UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                .setEmail(email)
                .setPassword(password)
                .setDisplayName(firstName + " " + lastName)
                .setDisabled(false);

        UserRecord userRecord = firebaseAuth.createUser(request);
        
        // Crear objeto User personalizado
        User user = new User();
        user.setUid(userRecord.getUid());
        user.setEmail(userRecord.getEmail());
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setRole(role);

        return user;
    }

    public User loginUser(String email, String password) throws Exception {
        try {
            // En una aplicación real, aquí manejarías la autenticación con email/password
            // Por ahora, usamos getUserByEmail para demostración
            UserRecord userRecord = firebaseAuth.getUserByEmail(email);
            
            // Extraer nombre y apellido del displayName
            String displayName = userRecord.getDisplayName();
            String firstName = "";
            String lastName = "";
            
            if (displayName != null && displayName.contains(" ")) {
                String[] names = displayName.split(" ", 2);
                firstName = names[0];
                lastName = names.length > 1 ? names[1] : "";
            }
            
            User user = new User();
            user.setUid(userRecord.getUid());
            user.setEmail(userRecord.getEmail());
            user.setFirstName(firstName);
            user.setLastName(lastName);
            
            return user;
        } catch (FirebaseAuthException e) {
            throw new Exception("Usuario no encontrado o credenciales inválidas");
        }
    }

    public boolean verifyToken(String idToken) {
        try {
            FirebaseToken decodedToken = firebaseAuth.verifyIdToken(idToken);
            return decodedToken != null;
        } catch (FirebaseAuthException e) {
            return false;
        }
    }

    public User getUserById(String uid) throws FirebaseAuthException {
        UserRecord userRecord = firebaseAuth.getUser(uid);
        
        // Extraer nombre y apellido del displayName
        String displayName = userRecord.getDisplayName();
        String firstName = "";
        String lastName = "";
        
        if (displayName != null && displayName.contains(" ")) {
            String[] names = displayName.split(" ", 2);
            firstName = names[0];
            lastName = names.length > 1 ? names[1] : "";
        }
        
        User user = new User();
        user.setUid(userRecord.getUid());
        user.setEmail(userRecord.getEmail());
        user.setFirstName(firstName);
        user.setLastName(lastName);
        
        return user;
    }
}