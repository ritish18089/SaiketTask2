with open('app/src/main/res/layout/layout_favorites.xml', 'r') as f:
    content = f.read()

import re

new_content = """<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:background="?attr/colorSurface">
    
    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Favorites"
        android:textSize="24sp"
        android:textStyle="bold"
        android:padding="16dp"
        android:textColor="?attr/colorOnSurface"/>
        
    <com.google.android.material.textfield.TextInputLayout
        android:id="@+id/searchLayoutFavorites"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginHorizontal="16dp"
        android:layout_marginBottom="16dp"
        app:boxCornerRadiusTopStart="24dp"
        app:boxCornerRadiusTopEnd="24dp"
        app:boxCornerRadiusBottomStart="24dp"
        app:boxCornerRadiusBottomEnd="24dp"
        app:startIconDrawable="@android:drawable/ic_menu_search"
        app:hintEnabled="false">
        <com.google.android.material.textfield.TextInputEditText
            android:id="@+id/etSearchFavorites"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:hint="Search favorite photos..."
            android:inputType="text"
            android:maxLines="1"/>
    </com.google.android.material.textfield.TextInputLayout>

    <HorizontalScrollView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:scrollbars="none"
        android:paddingHorizontal="16dp"
        android:paddingBottom="16dp">
        <LinearLayout
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:orientation="horizontal">
            <com.google.android.material.button.MaterialButton
                android:id="@+id/tabFavoritesRecents"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Recents"
                android:layout_marginEnd="8dp"
                app:cornerRadius="24dp"
                android:backgroundTint="#4F46E5"
                android:textColor="@android:color/white"/>
            <com.google.android.material.button.MaterialButton
                android:id="@+id/tabFavoritesViewAll"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="View All"
                app:cornerRadius="24dp"
                android:backgroundTint="#333333"
                android:textColor="@android:color/white"/>
        </LinearLayout>
    </HorizontalScrollView>

    <RelativeLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent">
        
        <GridView
            android:id="@+id/gridViewFavorites"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:numColumns="3"
            android:horizontalSpacing="4dp"
            android:verticalSpacing="4dp"
            android:padding="4dp"
            android:clipToPadding="false"/>
            
        <LinearLayout
            android:id="@+id/emptyStateFavorites"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:layout_centerInParent="true"
            android:gravity="center"
            android:visibility="gone">
            
            <ImageView
                android:layout_width="80dp"
                android:layout_height="80dp"
                android:src="@drawable/ic_favorite_empty"
                app:tint="?attr/colorOnSurfaceVariant"
                android:layout_marginBottom="16dp"/>
                
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="No Favorite Photos"
                android:textSize="20sp"
                android:textStyle="bold"
                android:textColor="?attr/colorOnSurface"
                android:layout_marginBottom="8dp"/>
                
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Tap the heart icon on any image to save it here."
                android:textSize="14sp"
                android:textColor="?attr/colorOnSurfaceVariant"
                android:layout_marginBottom="24dp"/>
                
            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnOpenGallery"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Open Gallery"
                app:cornerRadius="24dp"/>
        </LinearLayout>
    </RelativeLayout>
</LinearLayout>
"""

with open('app/src/main/res/layout/layout_favorites.xml', 'w') as f:
    f.write(new_content)
