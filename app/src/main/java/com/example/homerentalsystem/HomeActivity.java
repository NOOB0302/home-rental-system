package com.example.homerentalsystem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.homerentalsystem.Adapter.RentHouseAdapter;
import com.example.homerentalsystem.model.RentHouse;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {


    private ImageView tvDisplayMaleUSer,tvDisplayFemaleUser,tvHeaderDisplayMaleUser,tvHeaderDisplayFemaleUser;
    private TextView tvWelcomeUser;
    private TextView tvHeaderUserName;
    private TextView tvHeaderEmail;

    private TextView more;

    RecyclerView latest;

    private TextView tvTotalAds;
    private TextView tvTotalUsers;
    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;


    private String userId;
    private String userName;
    private String userRole;
    private String userEmail;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");

    private CollectionReference collectionUserData = db.collection("userData");
    private CollectionReference collectionPost = db.collection("Home Ad");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        //toolbar
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolBar);
        setSupportActionBar(toolbar);


        //drawerlayout
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();



        //navigation
        NavigationView navigationView = findViewById(R.id.nav_view);
        //navigation select
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                switch (item.getItemId()){

                    case R.id.itemHome:
                        //go to home list
                        Intent homelist = new Intent(HomeActivity.this,Home_List_Activity.class);
                        startActivity(homelist);
                        break;

                    case R.id.itemAddRent:
                        //go to add home for rent
                        Intent add = new Intent(HomeActivity.this,Add_post_Activity.class);
                        startActivity(add);
                        break;

                    case R.id.itemMyPosts:
                        //go to my_post
                        Intent myPost = new Intent(HomeActivity.this,Home_List_Activity.class);
                        myPost.putExtra("My_Post",userName);
                        startActivity(myPost);
                        break;

                    case R.id.itemProfile:
                        // go to profile
                        Intent profileIntent = new Intent(HomeActivity.this, Profile.class);
                        startActivity(profileIntent);
                        break;

                    case R.id.itemSignOut:

                        //go to login Activity
                        auth.signOut();
                        Intent loginIntent = new Intent(getApplicationContext(), LoginActivity.class);
                        Toast.makeText(HomeActivity.this, "log out", Toast.LENGTH_SHORT).show();
                        startActivity(loginIntent);
                        finish();
                        break;

                }

                // Close the drawer after item selection
                drawer.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        View headerView = navigationView.getHeaderView(0);
        //imageView
        tvDisplayFemaleUser = findViewById(R.id.ivDisplayFeMaleUser);
        tvDisplayMaleUSer = findViewById(R.id.ivDisplayMaleUser);
        tvHeaderDisplayMaleUser = headerView.findViewById(R.id.ivHeaderDisplayMaleUser);
        tvHeaderDisplayFemaleUser = headerView.findViewById(R.id.ivHeaderDisplayFeMaleUser);

        //textView
        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvHeaderEmail =headerView.findViewById(R.id.tvHeaderEmail);
        tvHeaderUserName =headerView.findViewById(R.id.tvHeaderUserName);
        tvTotalAds = findViewById(R.id.tvTotalAds);
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        more = findViewById(R.id.more);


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
                                            userRole = snapshot.getString("role");

                                            tvHeaderUserName.setText(userName);
                                            tvHeaderEmail.setText(userEmail);
                                            tvWelcomeUser.setText("Welcome " + userName+" to Home Rental App Portal");
                                            userTypePhoto();
                                            retrieveLatestPosts();
                                            if (userRole.equals("Renter")){

                                                navigationView.getMenu().findItem(R.id.itemAddRent).setVisible(false);
                                                navigationView.getMenu().findItem(R.id.itemMyPosts).setVisible(false);

                                            }else if (userRole.equals("Owner")){

                                                navigationView.getMenu().findItem(R.id.itemAddRent).setVisible(true);
                                                navigationView.getMenu().findItem(R.id.itemMyPosts).setVisible(true);
                                            }


                                        }
                                    }
                                }
                            });

                }else {

                    //No user yet
                    Intent loginIntent = new Intent(HomeActivity.this, MainActivity.class);
                    startActivity(loginIntent);
                    finish();
                    Toast.makeText(HomeActivity.this, "no user", Toast.LENGTH_SHORT).show();


                }

            }
        };




        more.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(HomeActivity.this,Home_List_Activity.class));
            }
        });
        totalUser();
        toTalAds();

    }


    private void retrieveLatestPosts() {
        collectionPost.orderBy("timeAdded",Query.Direction.DESCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        //rent house list
                        List<RentHouse> houseList = new ArrayList<>();
                        houseList.clear();

                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()){

                            for (QueryDocumentSnapshot documentSnapshot : queryDocumentSnapshots) {
                                RentHouse house = documentSnapshot.toObject(RentHouse.class);

                                houseList.add(house);

                            }
                            //recyclerview
                            latest = findViewById(R.id.latest);
                            latest.setLayoutManager(new LinearLayoutManager(HomeActivity.this));
                            //adapter
                            RentHouseAdapter adapter = new RentHouseAdapter(HomeActivity.this,houseList);
                            latest.setAdapter(adapter);
                            adapter.notifyDataSetChanged();

                        }

                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle errors if needed
                        Toast.makeText(HomeActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }




    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }

    }

    //menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.dashboard, menu);
        return true;
    }

    //select menu item
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.menuAbout) {
            AlertDialog about = new AlertDialog.Builder(HomeActivity.this)
                    .setTitle("ABOUT Developer")
                    .setIcon(android.R.drawable.ic_menu_agenda)
                    .setMessage("Name: Pratham Patel\n & Rutvik Patel")
                    .show();
            return true;
        } else if (id == R.id.refresh) {
            retrieveLatestPosts();
        }
        return super.onOptionsItemSelected(item);
    }

    private void userTypePhoto() {

        collectionUserData.document(userName)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        if (task.getResult() != null && task.getResult().exists()){
                            String gender = task.getResult().getString("gender");

                            if ("Female".equals(gender)){
                                //female user
                                tvHeaderDisplayFemaleUser.setVisibility(View.VISIBLE);
                                tvHeaderDisplayMaleUser.setVisibility(View.GONE);
                                tvDisplayFemaleUser.setVisibility(View.VISIBLE);
                                tvDisplayMaleUSer.setVisibility(View.GONE);

                            } else if ("Male".equals(gender)) {

                                //male user
                                tvHeaderDisplayFemaleUser.setVisibility(View.GONE);
                                tvHeaderDisplayMaleUser.setVisibility(View.VISIBLE);
                                tvDisplayFemaleUser.setVisibility(View.GONE);
                                tvDisplayMaleUSer.setVisibility(View.VISIBLE);

                            }

                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(HomeActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void totalUser() {

        collectionReference.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                int totalUser = CountParticularDate(value,error);
                tvTotalUsers.setText(""+totalUser+"\nUsers");
            }
        });
    }

    private void toTalAds() {
        collectionPost.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                int totalAds = CountParticularDate(value,error);
                tvTotalAds.setText(""+totalAds+"\nAds");
            }
        });
    }

    private int CountParticularDate(QuerySnapshot value, FirebaseFirestoreException error) {

        if (error != null){
            Toast.makeText(HomeActivity.this, ""+error.getMessage(), Toast.LENGTH_SHORT).show();
            return 0;
        }
        assert value != null;
        if (!value.isEmpty() && value != null) {

            int Count = value.size();
            return Count;
        }
        return 0;
    }











    @Override
    protected void onStart() {
        super.onStart();

        auth.addAuthStateListener(authStateListener);
    }
}