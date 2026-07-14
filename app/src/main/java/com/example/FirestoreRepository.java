package com.example;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;

import java.util.List;

public class FirestoreRepository {
    private static final String TAG = "FirestoreRepository";
    private static final String COLLECTION_RECENT_EDITS = "recent_edits";
    
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    public FirestoreRepository() {
        this.db = FirebaseFirestore.getInstance();
        this.auth = FirebaseAuth.getInstance();
    }

    public void saveRecentEdit(RecentEdit edit) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        edit.setUserId(user.getUid());
        
        // Sanitize document ID: userId + mediaId (cleaned of illegal chars)
        String safeMediaId = edit.getMediaId().replaceAll("[^a-zA-Z0-9]", "_");
        String docId = user.getUid() + "_" + safeMediaId;
        
        db.collection(COLLECTION_RECENT_EDITS)
                .document(docId)
                .set(edit, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Recent edit saved: " + docId))
                .addOnFailureListener(e -> Log.e(TAG, "Error saving recent edit", e));
    }

    public void getRecentEdits(OnRecentEditsLoadedListener listener) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            listener.onFailed("User not logged in");
            return;
        }

        // Fetch user's recent edits and sort in Java to avoid mandatory Firestore Index setup
        db.collection(COLLECTION_RECENT_EDITS)
                .whereEqualTo("userId", user.getUid())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<RecentEdit> edits = queryDocumentSnapshots.toObjects(RecentEdit.class);
                    
                    // Sort descending by editedAt timestamp
                    edits.sort((a, b) -> {
                        if (a.getEditedAt() == null || b.getEditedAt() == null) return 0;
                        return b.getEditedAt().compareTo(a.getEditedAt());
                    });

                    // Limit to 10
                    if (edits.size() > 10) {
                        edits = edits.subList(0, 10);
                    }

                    listener.onSuccess(edits);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching recent edits", e);
                    listener.onFailed(e.getMessage());
                });
    }

    public interface OnRecentEditsLoadedListener {
        void onSuccess(List<RecentEdit> edits);
        void onFailed(String error);
    }
}
