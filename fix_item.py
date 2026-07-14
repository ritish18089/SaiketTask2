with open('app/src/main/res/layout/item_image.xml', 'r') as f:
    content = f.read()

new_content = content.replace('</androidx.constraintlayout.widget.ConstraintLayout>', """
        <ImageView
            android:id="@+id/ivVideoIcon"
            android:layout_width="32dp"
            android:layout_height="32dp"
            android:src="@android:drawable/ic_media_play"
            android:background="@drawable/bg_circle"
            android:backgroundTint="#80000000"
            app:tint="@android:color/white"
            android:visibility="gone"
            app:layout_constraintTop_toTopOf="parent"
            app:layout_constraintBottom_toBottomOf="parent"
            app:layout_constraintStart_toStartOf="parent"
            app:layout_constraintEnd_toEndOf="parent" />
    </androidx.constraintlayout.widget.ConstraintLayout>""")

with open('app/src/main/res/layout/item_image.xml', 'w') as f:
    f.write(new_content)
