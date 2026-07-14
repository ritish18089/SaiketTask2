with open('app/src/main/res/layout/activity_signup.xml', 'r') as f:
    content = f.read()

content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPersonName"/>',
    '<com.google.android.material.textfield.TextInputEditText\n                android:id="@+id/etUsername"\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPersonName"/>'
)
content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textEmailAddress"/>',
    '<com.google.android.material.textfield.TextInputEditText\n                android:id="@+id/etEmail"\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textEmailAddress"/>'
)
content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="phone"/>',
    '<com.google.android.material.textfield.TextInputEditText\n                android:id="@+id/etMobile"\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="phone"/>'
)
content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPassword"/>',
    '<com.google.android.material.textfield.TextInputEditText\n                android:id="@+id/etPassword"\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPassword"/>', 1
)
content = content.replace(
    '<com.google.android.material.textfield.TextInputEditText\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPassword"/>',
    '<com.google.android.material.textfield.TextInputEditText\n                android:id="@+id/etConfirmPassword"\n                android:layout_width="match_parent"\n                android:layout_height="wrap_content"\n                android:inputType="textPassword"/>', 1
)

if '<ProgressBar' not in content:
    content = content.replace(
        '<com.google.android.material.button.MaterialButton\n            android:id="@+id/btnSignUpAction"',
        '<ProgressBar\n            android:id="@+id/progressSignUp"\n            android:layout_width="wrap_content"\n            android:layout_height="wrap_content"\n            android:layout_gravity="center"\n            android:visibility="gone"/>\n\n        <com.google.android.material.button.MaterialButton\n            android:id="@+id/btnSignUpAction"'
    )

with open('app/src/main/res/layout/activity_signup.xml', 'w') as f:
    f.write(content)
