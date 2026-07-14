sed -i '/name.setText/i \
        ImageView ivProfile = layoutProfile.findViewById(R.id.ivProfilePic);\
        String picPath = prefs.getString("profile_pic", null);\
        if (picPath != null && new java.io.File(picPath).exists()) {\
            com.bumptech.glide.Glide.with(this).load(picPath).centerCrop().into(ivProfile);\
        } else {\
            ivProfile.setImageResource(R.drawable.ic_gallery_logo);\
        }' app/src/main/java/com/example/HomeActivity.java
