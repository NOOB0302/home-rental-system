package com.example.homerentalsystem;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {

    //widget
    private EditText email,password;
    private Button loginBtn;
    private TextView createAccBtn;

    private ProgressBar progressBar;

    private ImageView showPassword,hidePassword;

    //firebase Authentication
    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;

    SharedPreferences sp;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        //password
        showPassword = findViewById(R.id.show);
        hidePassword = findViewById(R.id.hide);

        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.GONE);

        showPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPassword.setVisibility(View.GONE);
                hidePassword.setVisibility(View.VISIBLE);

                password.setTransformationMethod(null);


            }
        });
        hidePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPassword.setVisibility(View.VISIBLE);
                hidePassword.setVisibility(View.GONE);

                password.setTransformationMethod(new PasswordTransformationMethod());

            }
        });


        //Action bar
        getSupportActionBar().setTitle("Home Rental System Login");

        auth = FirebaseAuth.getInstance();

        email = findViewById(R.id.email);
        password = findViewById(R.id.passWordText);
        loginBtn = findViewById(R.id.email_sign_in_button);
        createAccBtn = findViewById(R.id.signUp);

        createAccBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent create = new Intent(LoginActivity.this,SignUpActivity.class);
                startActivity(create);
                finish();

            }
        });

        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressBar.setVisibility(View.VISIBLE);
                if (!TextUtils.isEmpty(email.getText().toString())
                        &&!TextUtils.isEmpty(password.getText().toString())){

                    LoginUser(email.getText().toString().trim(),password.getText().toString().trim());


                }else {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LoginActivity.this, "Please Fill email and password both", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    private void LoginUser(String email, String password) {

        if (!TextUtils.isEmpty(email)&&!TextUtils.isEmpty(password)){

            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()){

                                Toast.makeText(LoginActivity.this, "login Successfully", Toast.LENGTH_SHORT).show();
                                progressBar.setVisibility(View.GONE);
                                //go to list activity after successfully login
                                startActivity(new Intent(LoginActivity.this,HomeActivity.class));
                                finish();




                            }


                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progressBar.setVisibility(View.GONE);
                            AlertDialog.Builder alert = new AlertDialog.Builder(LoginActivity.this);
                            alert.setTitle("Problem");
                            alert.setMessage("inValid:"+e.getMessage());
                            alert.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                    dialogInterface.dismiss();
                                }
                            });
                            alert.show();
//                            Toast.makeText(LoginActivity.this, "invalid"+e, Toast.LENGTH_SHORT).show();
                        }
                    });

        }else {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(LoginActivity.this, "Invalid Credential", Toast.LENGTH_SHORT).show();
        }
    }
}