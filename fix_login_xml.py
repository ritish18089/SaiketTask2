with open('app/src/main/res/layout/activity_login.xml', 'r') as f:
    content = f.read()

content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n            android:layout_width="match_parent"\n            android:layout_height="wrap_content"\n            android:inputType="textEmailAddress"/>',
    '<com.google.android.material.textfield.TextInputEditText\n            android:id="@+id/etEmail"\n            android:layout_width="match_parent"\n            android:layout_height="wrap_content"\n            android:inputType="textEmailAddress"/>'
)
content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n            android:layout_width="match_parent"\n            android:layout_height="wrap_content"\n            android:inputType="textPassword"/>',
    '<com.google.android.material.textfield.TextInputEditText\n            android:id="@+id/etPassword"\n            android:layout_width="match_parent"\n            android:layout_height="wrap_content"\n            android:inputType="textPassword"/>'
)

if '<ProgressBar' not in content:
    content = content.replace(
        '<com.google.android.material.button.MaterialButton\n        android:id="@+id/btnLoginAction"',
        '<ProgressBar\n        android:id="@+id/progressLogin"\n        android:layout_width="wrap_content"\n        android:layout_height="wrap_content"\n        android:layout_gravity="center"\n        android:layout_marginTop="16dp"\n        android:visibility="gone"/>\n\n    <com.google.android.material.button.MaterialButton\n        android:id="@+id/btnLoginAction"'
    )

with open('app/src/main/res/layout/activity_login.xml', 'w') as f:
    f.write(content)
