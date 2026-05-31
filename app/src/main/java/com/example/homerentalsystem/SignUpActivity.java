package com.example.homerentalsystem;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.homerentalsystem.model.AppUser;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

public class SignUpActivity extends AppCompatActivity {

    //widget
    private Button createBtn;
    private TextView signBtn;
    private EditText email_create,password_Create,rePassword_create,username_create;
    private Spinner spinnerRoles;
    private ImageView showPassword,hidePassword;
    private ProgressBar progressBar;

    //firebase Authentication
    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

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

                password_Create.setTransformationMethod(null);


            }
        });
        hidePassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showPassword.setVisibility(View.VISIBLE);
                hidePassword.setVisibility(View.GONE);
                password_Create.setTransformationMethod(new PasswordTransformationMethod());

            }
        });

        spinnerRoles = findViewById(R.id.spinnerRoles);

        //firebase auth
        auth = FirebaseAuth.getInstance();

        //Action bar
        getSupportActionBar().setTitle("Esport Platform Signup");

        createBtn = findViewById(R.id.sign_up_button);
        email_create = findViewById(R.id.email_sign);
        password_Create = findViewById(R.id.passWordText_sign);
        rePassword_create = findViewById(R.id.repassWordText_sign);
        username_create = findViewById(R.id.username_sign);
        spinnerRoles = findViewById(R.id.spinnerRoles);


        //Authentication
        authStateListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                user = auth.getCurrentUser();

                if (user != null){

                    //Already Logged in

                }else {

                    //No user yet


                }
            }
        };

        signBtn = findViewById(R.id.signIn);
        signBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent sign = new Intent(SignUpActivity.this,LoginActivity.class);
                startActivity(sign);
                finish();
            }
        });



        createBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                progressBar.setVisibility(View.VISIBLE);
                final  String email = email_create.getText().toString().trim();
                final  String password = password_Create.getText().toString().trim();
                String repassword = rePassword_create.getText().toString().trim();
                final String username = username_create.getText().toString().trim();
                final  String role = spinnerRoles.getSelectedItem().toString();


                if (!TextUtils.isEmpty(email)
                        && !TextUtils.isEmpty(password)
                        && !TextUtils.isEmpty(repassword)
                        && !TextUtils.isEmpty(username)){

                    if (password.equals(repassword)){
                        collectionReference.whereEqualTo("username", username)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                        if (task.isSuccessful()) {
                                            if (task.getResult() != null && !task.getResult().isEmpty()) {
                                                // Username already exists
                                                progressBar.setVisibility(View.GONE);
                                                AlertDialog.Builder alert = new AlertDialog.Builder(SignUpActivity.this);
                                                alert.setTitle("Username Exists");
                                                alert.setMessage("The username is already taken. Please choose a different one.");
                                                alert.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialogInterface, int i) {
                                                        dialogInterface.dismiss();
                                                    }
                                                });
                                                alert.show();
                                            } else {
                                                // Username is unique, proceed with registration
                                                CreateUser(email,password,username,role);
                                                Toast.makeText(SignUpActivity.this, "Registered successfully", Toast.LENGTH_SHORT).show();
                                            }
                                        } else {
                                            progressBar.setVisibility(View.GONE);
                                            AlertDialog.Builder alert = new AlertDialog.Builder(SignUpActivity.this);
                                            alert.setTitle("Error");
                                            alert.setMessage("An error occurred while checking username availability.");
                                            alert.show();
                                        }
                                    }
                                });

                    }else {
                        progressBar.setVisibility(View.GONE);
                        rePassword_create.setError("Password & Confirm Password not same");
                    }


                }else {

                    progressBar.setVisibility(View.GONE);
                    AlertDialog.Builder alert = new AlertDialog.Builder(SignUpActivity.this);
                    alert.setMessage("please,Fill up all the fields!");
                    alert.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    });
                    alert.show();
//                    Toast.makeText(SignUpActivity.this, "Fields can not be empty", Toast.LENGTH_SHORT).show();

                }

            }
        });




    }

    private void CreateUser(String email, String password, String username, String role) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()){

                            //we take user to next
                            user = auth.getCurrentUser();
                            assert user != null;
                            final String currentUserId = user.getUid();

                            AppUser appUser = AppUser.getInstance();
                            appUser.setRole(role);
                            appUser.setUid(currentUserId);
                            appUser.setUsername(username);



                               collectionReference.add(appUser)
                                        .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                            @Override
                                            public void onSuccess(DocumentReference documentReference) {

                                                Intent login = new Intent(SignUpActivity.this,Profile.class);
                                                login.putExtra("NEW","newUser");
                                                progressBar.setVisibility(View.GONE);
                                                startActivity(login);
                                                finish();


                                            }
                                        });





                        }

                    }
                });


    }

    @Override
    protected void onStart() {
        super.onStart();

        user = auth.getCurrentUser();
        auth.addAuthStateListener(authStateListener);
    }
}