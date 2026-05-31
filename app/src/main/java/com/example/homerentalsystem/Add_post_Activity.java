package com.example.homerentalsystem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.homerentalsystem.model.RentHouse;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.Date;

public class Add_post_Activity extends AppCompatActivity {


    private static final int GALLERY_CODE = 1;
    private TextView currentUser;
    private Button Post;
    private EditText etTitle,etCity,etAddress,etRent,etDescription,etNumOfRooms,etNumOfBaths,etContactName,etContactNumber,etContactEmail;

    private ProgressBar progressBar;

    private Spinner spinnerPeriod;
    private ImageView addPhotoBtn,imageView;
    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;


    private String userId;
    private String userName;
    private String userEmail;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");

    private CollectionReference collectionUserData = db.collection("userData");
    private StorageReference storageReference;
    private CollectionReference collectionPost = db.collection("Home Ad");
    private Uri imageuri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);

        storageReference = FirebaseStorage.getInstance().getReference();

        //progressbar
        progressBar = findViewById(R.id.post_progressBar);
        progressBar.setVisibility(View.GONE);

        //ImageView
        addPhotoBtn = findViewById(R.id.postCameraButton);
        imageView = findViewById(R.id.post_Image);

        //TextView
        currentUser = findViewById(R.id.post_tittle_username);

        //editText
        etTitle= findViewById(R.id.etTitle);
        etCity = findViewById(R.id.etLocation);
        etAddress = findViewById(R.id.etAddress);
        etRent= findViewById(R.id.etRentFee);
        etDescription = findViewById(R.id.etDescription);
        etNumOfRooms = findViewById(R.id.etNumOfRooms);
        etNumOfBaths = findViewById(R.id.etNumOfBaths);
        etContactEmail = findViewById(R.id.etContactEmail);
        etContactName = findViewById(R.id.etContactName);
        etContactNumber = findViewById(R.id.etContactNumber);

        //spinner
        spinnerPeriod = findViewById(R.id.spinnerPeriod);

        //button
        Post = findViewById(R.id.btnPost);


        //firebase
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
                                    if (!value.isEmpty() && value != null){
                                        for (QueryDocumentSnapshot snapshot : value){

                                            userName = snapshot.getString("username");

                                            currentUser.setText(userName);
                                            etContactEmail.setText(userEmail);

                                            // other data
                                            collectionUserData.document(userName)
                                                    .get()
                                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                                            if (task.getResult() != null && task.getResult().exists()){

                                                                etContactNumber.setText(task.getResult().getString("contact"));
                                                                etContactName.setText(task.getResult().getString("name"));
                                                                etAddress.setText(task.getResult().getString("address"));




                                                            }
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {
                                                            Toast.makeText(Add_post_Activity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                                                        }
                                                    });

                                        }
                                    }
                                }
                            });

                }else {

                    //No user yet
                    Intent loginIntent = new Intent(Add_post_Activity.this, MainActivity.class);
                    startActivity(loginIntent);
                    finish();
                    Toast.makeText(Add_post_Activity.this, "no user", Toast.LENGTH_SHORT).show();


                }

            }
        };


        //click event
        addPhotoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                //getting image from gallery
                Intent gallery = new Intent(Intent.ACTION_GET_CONTENT);
                gallery.setType("image/*");
                startActivityForResult(gallery,GALLERY_CODE);

            }
        });
        Post.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressBar.setVisibility(View.VISIBLE);
                SaveHomeAd();
            }
        });




    }

    private void SaveHomeAd() {

        final String tittle = etTitle.getText().toString().trim();
        final String city = etCity.getText().toString().trim();
        final String rent = etRent.getText().toString().trim();
        final String periodOfTime;
        if (spinnerPeriod.getSelectedItem().toString().equals("Monthly")) {
            periodOfTime = "month";
        } else {
            periodOfTime = "year";
        }
        final String address = etAddress.getText().toString().trim();
        final String description = etDescription.getText().toString().trim();
        final String rooms = etNumOfRooms.getText().toString().trim();
        final String baths = etNumOfBaths.getText().toString().trim();
        final String contactName = etContactName.getText().toString().trim();
        String contactNumber = etContactNumber.getText().toString().trim();
        String contactEmail = etContactEmail.getText().toString().trim();

        if (!TextUtils.isEmpty(rent)
                &&!TextUtils.isEmpty(city)
                &&!TextUtils.isEmpty(periodOfTime)
                &&!TextUtils.isEmpty(address)
                &&!TextUtils.isEmpty(rooms)
                &&!TextUtils.isEmpty(baths)
                &&!TextUtils.isEmpty(contactEmail)
                &&!TextUtils.isEmpty(contactName)
                &&!TextUtils.isEmpty(contactNumber)
                &&!TextUtils.isEmpty(tittle)
                &&!TextUtils.isEmpty(description)&& imageuri != null){




            final StorageReference filePath = storageReference
                    .child("Home_image")
                    .child("my_image_"+ Timestamp.now().getSeconds());

            //uploading the image
            filePath.putFile(imageuri)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            filePath.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    String imageUrl = uri.toString();

                                    //Creating the object for journal
                                    RentHouse rentHouse = new RentHouse();
                                    rentHouse.setAddress(address);
                                    rentHouse.setCity(city);
                                    rentHouse.setRent(rent);
                                    rentHouse.setTittle(tittle);
                                    rentHouse.setPeriod(periodOfTime);
                                    rentHouse.setNumOfRooms(rooms);
                                    rentHouse.setNumOfBaths(baths);
                                    rentHouse.setDescription(description);
                                    rentHouse.setName(contactName);
                                    rentHouse.setEmail(contactEmail);
                                    rentHouse.setContact(contactNumber);
                                    rentHouse.setImageUrl(imageUrl);
                                    rentHouse.setUsername(userName);
                                    rentHouse.setTimeAdded(new Timestamp(new Date()));


                                    //invoke collection reference
                                    collectionPost.add(rentHouse)
                                            .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                                                @Override
                                                public void onComplete(@NonNull Task<DocumentReference> task) {

                                                    if (task.isSuccessful()) {
                                                        progressBar.setVisibility(View.GONE);
                                                        startActivity(new Intent(Add_post_Activity.this, HomeActivity.class));
                                                        finish();
                                                    }
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {
                                                    progressBar.setVisibility(View.GONE);
                                                    Toast.makeText(Add_post_Activity.this, "Failed"+e.getMessage(), Toast.LENGTH_SHORT).show();
                                                }
                                            });

                                }
                            });
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            progressBar.setVisibility(View.GONE);
                        }
                    });




        }else {
            progressBar.setVisibility(View.GONE);
            AlertDialog alert = new AlertDialog.Builder(this)
                    .setMessage("Please, fill up all fields to help find renter")
                    .setPositiveButton("ok", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    }).show();
        }

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GALLERY_CODE && resultCode == RESULT_OK) {
            if (data != null) {
                imageuri = data.getData();
                imageView.setImageURI(imageuri);
                Toast.makeText(this, "Photo added", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Image not selected", Toast.LENGTH_SHORT).show();
            }
        }
    }
    @Override
    protected void onStart() {
        super.onStart();
        AlertDialog alert = new AlertDialog.Builder(this)
                .setMessage("Some fields by default fill up through your profile data you can also change as per your home details and it will not affect your Profile data")
                        .setPositiveButton("Got it", null).show();
        auth.addAuthStateListener(authStateListener);
    }
    @Override
    protected void onStop() {
        super.onStop();

        if (auth != null){
            auth.removeAuthStateListener(authStateListener);
        }
    }
}