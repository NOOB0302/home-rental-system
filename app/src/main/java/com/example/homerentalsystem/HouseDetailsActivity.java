package com.example.homerentalsystem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.homerentalsystem.model.RentHouse;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;



public class HouseDetailsActivity extends AppCompatActivity {

    private ImageButton ibCall,ibMail,ibWhatsapp;
    private EditText tvPostTitle;
    private EditText tvLocation;
    private EditText tvPostHousePrice;
    private EditText tvPostPeriod;
    private EditText tvAddress;
    private EditText tvPostDescription;
    private EditText tvNumOfRooms;
    private EditText tvNumOfBaths;
    private EditText tvContact;
    private TextView tvPostBy;
    private RentHouse house;
    private Button btnLocation;
    private ImageView imageView;

    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;


    private String userId;
    private String userName;
    private String userRole;
    private String tvUserName;

    private String phone;
    private String contactMail;
    private String imageUrl;
    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    private CollectionReference collectionReference = db.collection("Users");

    private CollectionReference collectionPost = db.collection("Home Ad");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_house_details);


        //intent
        Intent houseDetails = getIntent();

        if (houseDetails != null){

            house = houseDetails.getParcelableExtra("SelectedHouse");
        }


        //action bar
        ActionBar bar;
        bar = getSupportActionBar();

        if (house != null){
            bar.setTitle(""+house.getTittle());
        }

        bar.setDisplayHomeAsUpEnabled(true);
        bar.setBackgroundDrawable(getResources().getDrawable(R.drawable.side_nav_bar));

        //firebase
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        userId = user.getUid();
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
                                            userRole = snapshot.getString("role");


                                        }
                                    }
                                }
                            });

                }else {

                    //No user yet
                    Intent loginIntent = new Intent(HouseDetailsActivity.this, MainActivity.class);
                    startActivity(loginIntent);
                    finish();
                    Toast.makeText(HouseDetailsActivity.this, "no user", Toast.LENGTH_SHORT).show();


                }

            }
        };

        //TextView
        tvPostBy = findViewById(R.id.tvPostBy);

        btnLocation = findViewById(R.id.btnLocation);

        // Initialize EditText elements
        tvPostTitle = findViewById(R.id.tvPostTitle);
        tvLocation = findViewById(R.id.tvLocation);
        tvPostHousePrice = findViewById(R.id.tvPostHousePrice);
        tvPostPeriod = findViewById(R.id.tvPostPeriod);
        tvAddress = findViewById(R.id.tvAddress);
        tvPostDescription = findViewById(R.id.tvPostDescription);
        tvNumOfRooms = findViewById(R.id.tvNumOfRooms);
        tvNumOfBaths = findViewById(R.id.tvNumOfBaths);
        tvContact = findViewById(R.id.tvContact);

        imageView = findViewById(R.id.ivPostImage);

        //imageButton
        ibCall = findViewById(R.id.ibCall);
        ibWhatsapp = findViewById(R.id.ibWhatsapp);
        ibMail = findViewById(R.id.ibMail);

        phone = house.getContact();
        contactMail = house.getEmail();
        imageUrl = house.getImageUrl();
        tvUserName = house.getUsername();

        setData();


        //click event
        btnLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String address = house.getAddress();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + address)));
            }
        });

        ibCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel: " + phone)));
            }
        });

        ibMail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + contactMail));
                startActivity(Intent.createChooser(emailIntent, "Send Email"));
            }
        });

        ibWhatsapp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String whatsappMessage = "Hello! I'm interested in your house for rent.";
                String url = "https://api.whatsapp.com/send?phone=" + phone + "&text=" + Uri.encode(whatsappMessage);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            }
        });



    }

    private void setData() {
        tvPostTitle.setText(house.getTittle());
        tvLocation.setText(house.getCity());
        tvPostHousePrice.setText(house.getRent());
        tvPostPeriod.setText(house.getPeriod());
        tvAddress.setText(house.getAddress());
        tvPostDescription.setText(house.getDescription());
        tvNumOfRooms.setText(house.getNumOfRooms());
        tvNumOfBaths.setText(house.getNumOfBaths());
        tvContact.setText(house.getName());
        tvPostBy.setText(house.getUsername());


        Glide.with(this)
                .load(imageUrl)
                .fitCenter()
                .into(imageView);


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {


            if (userName.equals(tvUserName)){
                getMenuInflater().inflate(R.menu.my_post,menu);
                return true;
            }else {
                return false;
            }

    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()){
            case android.R.id.home:
                Intent home = new Intent(HouseDetailsActivity.this,HomeActivity.class);
                startActivity(home);
                finish();
                break;

            case R.id.delete:


                break;
            case R.id.update:

                break;
        }
        return super.onOptionsItemSelected(item);
    }



    @Override
    protected void onStart() {
        super.onStart();
        auth.addAuthStateListener(authStateListener);
    }
}