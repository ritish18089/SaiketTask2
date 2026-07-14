import re

with open('app/src/main/res/layout/layout_gallery.xml', 'r') as f:
    content = f.read()

correct_tabs = """            <com.google.android.material.button.MaterialButton
                android:id="@+id/tabAlbums"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Albums"
                app:cornerRadius="24dp"
                android:layout_marginEnd="8dp"
                style="@style/Widget.Material3.Button"/>
                
            <com.google.android.material.button.MaterialButton
                android:id="@+id/tabVideos"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Videos"
                app:cornerRadius="24dp"
                android:layout_marginEnd="8dp"
                style="@style/Widget.Material3.Button"/>"""

content = re.sub(r'<com\.google\.android\.material\.button\.MaterialButton\s+android:id="@+id/tabAlbums".*?style="@style/Widget\.Material3\.Button"/>\s*<com\.google\.android\.material\.button\.MaterialButton\s+android:id="@+id/tabVideos".*?style="@style/Widget\.Material3\.Button"/>', correct_tabs, content, flags=re.DOTALL)

with open('app/src/main/res/layout/layout_gallery.xml', 'w') as f:
    f.write(content)
