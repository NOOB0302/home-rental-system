package com.example.homerentalsystem;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.homerentalsystem.Adapter.RentHouseAdapter;
import com.example.homerentalsystem.model.RentHouse;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class Home_List_Activity extends AppCompatActivity {

    //widget
    private RecyclerView recyclerView;
    private TextView noAd;

    //adapter
    private RentHouseAdapter adapter;
    private List<RentHouse> houseList;


    private FirebaseAuth auth;
    private FirebaseAuth.AuthStateListener authStateListener;
    private FirebaseUser user;


    private String userId;
    private String userName;

    //firebase firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private CollectionReference collectionReference = db.collection("Users");
    private CollectionReference collectionPost = db.collection("Home Ad");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_list);

        //intent
        Intent list = getIntent();

        //action bar
        ActionBar bar;
        bar = getSupportActionBar();
        if (list.hasExtra("My_Post")){

            bar.setTitle("My home Ads");


        }else{
            bar.setTitle("Rental home Ads");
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

                                            dataShow();


                                        }
                                    }
                                }
                            });

                }else {

                    //No user yet
                    Intent loginIntent = new Intent(Home_List_Activity.this, MainActivity.class);
                    startActivity(loginIntent);
                    finish();
                    Toast.makeText(Home_List_Activity.this, "no user", Toast.LENGTH_SHORT).show();


                }

            }
        };


        //widget
        noAd = findViewById(R.id.no_Ad);
        recyclerView = findViewById(R.id.recyclerView);

        //rent house list
        houseList = new ArrayList<>();

        //recyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setItemAnimator(new DefaultItemAnimator());
        recyclerView.setHasFixedSize(true);

        

    }

    private void dataShow() {
        //intent
        Intent list = getIntent();
        if (list.hasExtra("My_Post")){

            myAds();

        }else{
            LoadAds();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();


        auth.addAuthStateListener(authStateListener);

       
    }

    private void myAds() {

        noAd.setVisibility(View.GONE);
        collectionPost.whereEqualTo("username",userName)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        createHouseList(queryDocumentSnapshots);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(Home_List_Activity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void LoadAds() {
        noAd.setVisibility(View.GONE);

        collectionPost.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null){
                    Toast.makeText(Home_List_Activity.this, "error found"+error.getMessage(), Toast.LENGTH_SHORT).show();
                }

                createHouseList(value);

            }
        });
    }

    private void createHouseList(QuerySnapshot value) {
        assert  value != null;
        houseList.clear();
        if (!value.isEmpty() && value != null ){
            for (QueryDocumentSnapshot snapshot: value){
                RentHouse house =snapshot.toObject(RentHouse.class);
                houseList.add(house);
            }
            //adapter
            adapter = new RentHouseAdapter(Home_List_Activity.this,houseList);
            recyclerView.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        }else{
            noAd.setVisibility(View.VISIBLE);
        }
    }

    //menu

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.houselist,menu);
        //search
        SearchView searchView = (SearchView) menu.findItem(R.id.menuSearch).getActionView();
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Handle search query submission if needed
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Handle search text changes
                performSearch(newText); // Call your search method here
                return true;
            }
        });



        Intent list = getIntent();
        MenuItem addNewAd = menu.findItem(R.id.addNewAd);
        MenuItem clearAll = menu.findItem(R.id.clearAllAds);
        if (list.hasExtra("My_Post")) {
            addNewAd.setEnabled(true);
            clearAll.setEnabled(true);
        }else {
            addNewAd.setEnabled(false);
            clearAll.setEnabled(false);
        }
        return true;
    }

    private void performSearch(String searchText) {

        collectionPost
                .whereEqualTo("city",searchText.toLowerCase())
                .whereEqualTo("period",searchText.toLowerCase())
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        createHouseList(queryDocumentSnapshots);
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {

        switch (item.getItemId()){

            case R.id.support:
                AlertDialog supportAlertDialog = new AlertDialog.Builder(this)
                        .setTitle("Contact Support")
                        .setMessage("We're here to assist you. Our dedicated support team will reach out to you using the contact details you've provided as swiftly as possible.\n\nYour inquiries are important to us, and we are committed to providing you with the best assistance. \n\nThank you for choosing\n"+getResources().getString(R.string.app_name)+"!")
                        .setPositiveButton("Got it", null)
                        .show();
                break;

            case R.id.addNewAd:
                Intent add = new Intent(Home_List_Activity.this,Add_post_Activity.class);
                startActivity(add);
                finish();
                break;

            case R.id.sortByPrice:
                sortByPriceAds();
                break;

            case R.id.clearAllAds:

                deleteAllAds();

                break;
            case R.id.refresh:
                dataShow();
                break;
            case android.R.id.home:
                Intent home = new Intent(Home_List_Activity.this,HomeActivity.class);
                startActivity(home);
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    private void sortByPriceAds() {

        collectionPost.orderBy("rent")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

                        createHouseList(queryDocumentSnapshots);
                    }
                });
    }

    private void deleteAllAds() {


        AlertDialog alertDialog = new AlertDialog.Builder(this)
                .setTitle("Delete All ads")
                .setMessage("Are you sure you want to delete your All Ads? This action is irreversible.")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {


                            collectionPost.whereEqualTo("username", userName)
                                    .get()
                                    .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                                        @Override
                                        public void onSuccess(QuerySnapshot querySnapshot) {
                                            for (QueryDocumentSnapshot documentSnapshot : querySnapshot) {
                                                documentSnapshot.getReference().delete();
                                            }
                                            dataShow();
                                            Toast.makeText(Home_List_Activity.this, "All ads have been deleted", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {
                                            Toast.makeText(Home_List_Activity.this, "Error deleting ads: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        }
                                    });


                    }
                }).setNegativeButton("Cancel",null)
                .show();

    }
}