package com.example;

import com.google.firebase.Timestamp;

public class RecentEdit {
    private String mediaId;
    private String userId;
    private String mediaUri;
    private String mediaType;
    private Timestamp editedAt;
    private String fileName;
    private String thumbnailUri;

    public RecentEdit() {}

    public RecentEdit(String mediaId, String userId, String mediaUri, String mediaType, Timestamp editedAt, String fileName, String thumbnailUri) {
        this.mediaId = mediaId;
        this.userId = userId;
        this.mediaUri = mediaUri;
        this.mediaType = mediaType;
        this.editedAt = editedAt;
        this.fileName = fileName;
        this.thumbnailUri = thumbnailUri;
    }

    public String getMediaId() { return mediaId; }
    public void setMediaId(String mediaId) { this.mediaId = mediaId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getMediaUri() { return mediaUri; }
    public void setMediaUri(String mediaUri) { this.mediaUri = mediaUri; }

    public String getMediaType() { return mediaType; }
    public void setMediaType(String mediaType) { this.mediaType = mediaType; }

    public Timestamp getEditedAt() { return editedAt; }
    public void setEditedAt(Timestamp editedAt) { this.editedAt = editedAt; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getThumbnailUri() { return thumbnailUri; }
    public void setThumbnailUri(String thumbnailUri) { this.thumbnailUri = thumbnailUri; }
}
