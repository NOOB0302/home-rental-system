package com.example.homerentalsystem;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.homerentalsystem.model.UserData;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;



public class Profile extends AppCompatActivity {


    private TextView tvUserRole,tvUserName,tvEmail,tvGender,tvDateOfBirth;
    private EditText tvFullName,tvContact,tvAddress;
    private Button btnUpdate,btnChange,btnDeleteAccount,btnEnableChange;
    private ImageView tvMale,tvFemale;

    private ScrollView scrollView;

    private String userId;
    private String userName;
    private String userRole;
    private String userEmail;

    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");

    private CollectionReference collectionUserData = db.collection("userData");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        //action bar
        ActionBar bar;
        bar = getSupportActionBar();
        bar.setBackgroundDrawable(getResources().getDrawable(R.drawable.side_nav_bar));
        bar.setTitle("My\t\tProfile");

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        userId = user.getUid();
        userEmail = user.getEmail();
        authStateListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {




                if (user != null){

                    //Already Logged in
                    collectionReference.whereEqualTo("uid",userId)
                            .addSnapshotListener(new EventListener<QuerySnapshot>() {
                                @Override
                                public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {


                                    if (error != null){

                                    }
                                    assert value != null;
                                    if (!value.isEmpty()){
                                        for (QueryDocumentSnapshot snapshot : value){

                                            userName = snapshot.getString("username");
                                            userRole = snapshot.getString("role");


                                            tvEmail.setText(userEmail);
                                            tvUserName.setText(userName);
                                            tvUserRole.setText(userRole);
                                            Initalization();

                                        }
                                    }
                                }
                            });

                }else {

                    //No user yet
                    Intent loginIntent = new Intent(Profile.this, MainActivity.class);
                    startActivity(loginIntent);
                    finish();
                    Toast.makeText(Profile.this, "no user", Toast.LENGTH_SHORT).show();


                }

            }
        };



        scrollView = findViewById(R.id.scroollView);

        //ImageView
        tvMale = findViewById(R.id.tvMale);
        tvFemale = findViewById(R.id.tvFemale);

        //TextView
        tvUserName = findViewById(R.id.tvUserName);
        tvUserRole = findViewById(R.id.tvuserRole);
        tvEmail = findViewById(R.id.tvEmail);
        tvGender = findViewById(R.id.tvGender);
        tvDateOfBirth = findViewById(R.id.tvDateOfBirth);

        //EditText
        tvFullName = findViewById(R.id.tvFullName);
        tvContact = findViewById(R.id.tvContact);
        tvAddress = findViewById(R.id.tvAddress);

        //button
        btnUpdate = findViewById(R.id.btnUpdate);
        btnChange = findViewById(R.id.btnChange);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        btnEnableChange = findViewById(R.id.btnEnableChange);



        Intent login = getIntent();

        if (!login.hasExtra("NEW")){

            DisableEdit();

        }else{

            EnableEdit();

        }






    }

    private void Initalization() {

        UserData userData = UserData.getInstance();
        userData.setName(tvFullName.getText().toString().trim());
        userData.setGender(tvGender.getText().toString().trim());
        userData.setAddress(tvAddress.getText().toString().trim());
        userData.setContact(tvContact.getText().toString().trim());
        userData.setUsername(userName);
        userData.setDateOfBirth(tvDateOfBirth.getText().toString().trim());

        collectionUserData.document(userName)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.isSuccessful()){

                            if (task.getResult() != null && task.getResult().exists()){

                               String address = task.getResult().getString("address");
                               String contact = task.getResult().getString("contact");
                               String dateOfBirth = task.getResult().getString("dateOfBirth");
                               String gender = task.getResult().getString("gender");
                               String name = task.getResult().getString("name");

                               tvAddress.setText(address);
                               tvContact.setText(contact);
                               tvDateOfBirth.setText(dateOfBirth);
                               tvFullName.setText(name);
                               tvGender.setText(gender);

                            }else {
                                collectionUserData.document(userName)
                                        .set(userData)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {

                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Toast.makeText(Profile.this, ""+e, Toast.LENGTH_SHORT).show();
                                            }
                                        });
                            }
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });


    }

    private void EnableEdit() {

        btnUpdate.setVisibility(View.VISIBLE);
        btnEnableChange.setVisibility(View.GONE);
        tvContact.setFocusable(true);
        tvContact.setFocusableInTouchMode(true);
        tvAddress.setFocusable(true);
        tvAddress.setFocusableInTouchMode(true);
        tvFullName.setFocusable(true);
        tvFullName.setFocusableInTouchMode(true);
        tvGender.setFocusable(true);
        tvGender.setFocusableInTouchMode(true);
        tvDateOfBirth.setFocusable(true);
        tvDateOfBirth.setFocusableInTouchMode(true);
        btnChange.setVisibility(View.VISIBLE);
        btnDeleteAccount.setVisibility(View.VISIBLE);



        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (!TextUtils.isEmpty(tvGender.getText().toString())
                        &&!TextUtils.isEmpty(tvDateOfBirth.getText().toString())
                        &&!TextUtils.isEmpty(tvFullName.getText().toString())
                        &&!TextUtils.isEmpty(tvContact.getText().toString())
                        &&!TextUtils.isEmpty(tvAddress.getText().toString())){

                    Initalization();
                    DisableEdit();
                    Toast.makeText(Profile.this, "Update Successfully", Toast.LENGTH_SHORT).show();

                }else{
                    Toast.makeText(Profile.this, "Please fill up all the fields", Toast.LENGTH_SHORT).show();
                }





            }
        });


        tvGender.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                View genderView = View.inflate(Profile.this, R.layout.gender, null);
                RadioGroup radioGroup = genderView.findViewById(R.id.radioGroup);

                AlertDialog.Builder alert = new AlertDialog.Builder(Profile.this);
                alert.setTitle("Select Gender")
                        .setView(genderView)
                        .setPositiveButton("Set", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {

                                int selectedId = radioGroup.getCheckedRadioButtonId();
                                RadioButton selectedRadioButton = genderView.findViewById(selectedId);

                                if (selectedRadioButton != null) {
                                    String selectedGender = selectedRadioButton.getText().toString().trim();


                                    tvGender.setText(selectedGender);
                                    // Update visibility based on selected gender, as you did previously
                                    if (selectedGender.equals("Male")) {
                                        tvMale.setVisibility(View.VISIBLE);
                                        tvFemale.setVisibility(View.GONE);
                                    } else if (selectedGender.equals("Female")) {
                                        tvFemale.setVisibility(View.VISIBLE);
                                        tvMale.setVisibility(View.GONE);
                                    }
                                }
                            }
                        })
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        })
                        .show();
            }



        });
        tvDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                 View dateOfBirthView = View.inflate(Profile.this, R.layout.bithdate, null);
                 DatePicker datePicker = dateOfBirthView.findViewById(R.id.dataPicker);

                AlertDialog.Builder alert = new AlertDialog.Builder(Profile.this);
                alert.setView(dateOfBirthView)
                        .setPositiveButton("Set Date", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                // Get selected date from the DatePicker
                                int year = datePicker.getYear();
                                int month = datePicker.getMonth();
                                int day = datePicker.getDayOfMonth();

                                // Update the tvDateOfBirth with the selected date
                                String formattedDate = String.format("%04d-%02d-%02d", year, month + 1, day);
                                tvDateOfBirth.setText(formattedDate);
                            }
                        })
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        })
                        .show();



            }
        });
        btnChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                auth.sendPasswordResetEmail(userEmail)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    // Password reset email sent successfully
                                    AlertDialog.Builder builder = new AlertDialog.Builder(Profile.this);
                                    builder.setTitle("Change Password");
                                    builder.setMessage("A password reset email has been sent to your email address. Please check your inbox.");

                                    // Add a button to go to the email app
                                    builder.setPositiveButton("Go to Email", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            // Open the email app
                                            Intent emailAppIntent = new Intent(Intent.ACTION_MAIN);
                                            emailAppIntent.addCategory(Intent.CATEGORY_APP_EMAIL);
                                            startActivity(emailAppIntent);
                                        }
                                    });

                                    // Add a button to close the dialog
                                    builder.setNegativeButton("OK", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialogInterface, int i) {
                                            // Close the dialog
                                            dialogInterface.dismiss();
                                        }
                                    });

                                    // Create and show the dialog
                                    AlertDialog dialog = builder.create();
                                    dialog.show();
                                } else {
                                    // Password reset email sending failed
                                    Toast.makeText(Profile.this, "Failed to send password reset email", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

            }
        });

        btnDeleteAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                View checkBoxView = View.inflate(Profile.this, R.layout.checkbox_layout, null);
                CheckBox checkBox = checkBoxView.findViewById(R.id.checkbox);

                AlertDialog.Builder builder = new AlertDialog.Builder(Profile.this);
                builder.setTitle("Delete Account");
                builder.setMessage("Are you sure you want to delete your account? This action is irreversible.");
                builder.setView(checkBoxView);

                // Add a positive button for confirmation
                builder.setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        if (checkBox.isChecked()) {
                            // Delete the user's account
                            if (user != null) {
                                user.delete()
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                if (task.isSuccessful()) {
                                                    // Account deleted successfully
                                                    Toast.makeText(Profile.this, "Account deleted", Toast.LENGTH_SHORT).show();

                                                    Intent loginpage  = new Intent(Profile.this,LoginActivity.class);
                                                    startActivity(loginpage);
                                                } else {
                                                    // Account deletion failed
                                                    Toast.makeText(Profile.this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                            }
                        } else {
                            Toast.makeText(Profile.this, "Please confirm by checking the checkbox", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                // Add a negative button to cancel the deletion
                builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        // Close the dialog
                        dialogInterface.dismiss();
                    }
                });

                // Create and show the confirmation dialog
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        });

    }

    private void DisableEdit() {

        btnUpdate.setVisibility(View.GONE);
        btnEnableChange.setVisibility(View.VISIBLE);
        tvContact.setFocusable(false);
        tvContact.setFocusableInTouchMode(false);
        tvAddress.setFocusable(false);
        tvAddress.setFocusableInTouchMode(false);
        tvFullName.setFocusable(false);
        tvFullName.setFocusableInTouchMode(false);
        tvGender.setFocusable(false);
        tvGender.setFocusableInTouchMode(false);
        tvDateOfBirth.setFocusable(false);
        tvDateOfBirth.setFocusableInTouchMode(false);
        tvGender.setOnClickListener(null);
        tvDateOfBirth.setOnClickListener(null);
        btnChange.setVisibility(View.GONE);
        btnDeleteAccount.setVisibility(View.GONE);

        btnEnableChange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                EnableEdit();
                AlertDialog.Builder alert = new AlertDialog.Builder(Profile.this);
                alert.setMessage("Now, you can update Your Profile");
                alert.setPositiveButton("ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.dismiss();
                    }
                });
                alert.show();

            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        auth.addAuthStateListener(authStateListener);
    }
}