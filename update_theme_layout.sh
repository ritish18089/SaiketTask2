sed -i '/<!-- Theme -->/,/<!-- Change Password -->/{
  /<!-- Change Password -->/!d
  /<!-- Change Password -->/i \
                <!-- Theme -->\
                <LinearLayout\
                    android:id="@+id/menuTheme"\
                    android:layout_width="match_parent"\
                    android:layout_height="wrap_content"\
                    android:orientation="vertical"\
                    android:padding="16dp"\
                    android:background="?attr/selectableItemBackground">\
                    <LinearLayout\
                        android:layout_width="match_parent"\
                        android:layout_height="wrap_content"\
                        android:orientation="horizontal"\
                        android:gravity="center_vertical">\
                        <ImageView\
                            android:layout_width="24dp"\
                            android:layout_height="24dp"\
                            android:src="@android:drawable/ic_menu_manage"\
                            app:tint="?attr/colorPrimary"/>\
                        <LinearLayout\
                            android:layout_width="0dp"\
                            android:layout_height="wrap_content"\
                            android:layout_weight="1"\
                            android:orientation="vertical"\
                            android:layout_marginStart="16dp">\
                            <TextView\
                                android:layout_width="wrap_content"\
                                android:layout_height="wrap_content"\
                                android:text="Theme"\
                                android:textSize="16sp"\
                                android:textStyle="bold"\
                                android:textColor="?attr/colorOnSurface"/>\
                            <TextView\
                                android:layout_width="wrap_content"\
                                android:layout_height="wrap_content"\
                                android:text="Current Theme"\
                                android:textSize="12sp"\
                                android:textColor="?attr/colorOnSurfaceVariant"/>\
                        </LinearLayout>\
                    </LinearLayout>\
                    <com.google.android.material.button.MaterialButtonToggleGroup\
                        android:id="@+id/toggleGroupTheme"\
                        android:layout_width="match_parent"\
                        android:layout_height="wrap_content"\
                        android:layout_marginTop="16dp"\
                        app:singleSelection="true"\
                        app:selectionRequired="true"\
                        android:gravity="center_horizontal">\
                        <com.google.android.material.button.MaterialButton\
                            style="?attr/materialButtonOutlinedStyle"\
                            android:id="@+id/btnThemeSystem"\
                            android:layout_width="0dp"\
                            android:layout_height="wrap_content"\
                            android:layout_weight="1"\
                            android:text="System"/>\
                        <com.google.android.material.button.MaterialButton\
                            style="?attr/materialButtonOutlinedStyle"\
                            android:id="@+id/btnThemeLight"\
                            android:layout_width="0dp"\
                            android:layout_height="wrap_content"\
                            android:layout_weight="1"\
                            android:text="Light"/>\
                        <com.google.android.material.button.MaterialButton\
                            style="?attr/materialButtonOutlinedStyle"\
                            android:id="@+id/btnThemeDark"\
                            android:layout_width="0dp"\
                            android:layout_height="wrap_content"\
                            android:layout_weight="1"\
                            android:text="Dark"/>\
                    </com.google.android.material.button.MaterialButtonToggleGroup>\
                </LinearLayout>\
                <View android:layout_width="match_parent" android:layout_height="1dp" android:background="?attr/dividerVertical" android:layout_marginStart="56dp"/>\

}' app/src/main/res/layout/layout_profile.xml
