package com.example.homerentalsystem.Adapter;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.homerentalsystem.HouseDetailsActivity;
import com.example.homerentalsystem.R;
import com.example.homerentalsystem.model.RentHouse;

import java.util.List;

public class RentHouseAdapter extends RecyclerView.Adapter<RentHouseAdapter.RentListViewHOlder> {

    private Context context;
    private List<RentHouse> houseList;

    public RentHouseAdapter() {
    }


    public RentHouseAdapter(Context context, List<RentHouse> houseList) {
        this.context = context;
        this.houseList = houseList;
    }

    //ViewHolder
    public class RentListViewHOlder extends RecyclerView.ViewHolder{

        public TextView rent,period,username,city,dateAdded,tittle;
        public ImageView imageView;


        public RentListViewHOlder(@NonNull View itemView) {
            super(itemView);
            rent = itemView.findViewById(R.id.tvRent);
            period = itemView.findViewById(R.id.tvPeriod);
            username = itemView.findViewById(R.id.tvUserName);
            city = itemView.findViewById(R.id.tvCity);
            dateAdded = itemView.findViewById(R.id.tvDate);
            imageView = itemView.findViewById(R.id.ivHouse);
            tittle = itemView.findViewById(R.id.tvTittle);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {


                    int clickedAd = getAdapterPosition();
                    if (clickedAd != RecyclerView.NO_POSITION){


                        RentHouse selectHouse = houseList.get(clickedAd);

                        Intent houseDetails = new Intent(context, HouseDetailsActivity.class);
                        houseDetails.putExtra("SelectedHouse",selectHouse);
                        context.startActivity(houseDetails);
                    }
                }
            });
        }
    }

    @NonNull
    @Override
    public RentListViewHOlder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context.getApplicationContext()).inflate(R.layout.house_ad,parent,false);
        return new RentListViewHOlder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RentListViewHOlder holder, int position) {

        RentHouse house = houseList.get(position);
        String imageUrl;

        holder.rent.setText(house.getRent());
        holder.period.setText(house.getPeriod());
        holder.city.setText(house.getCity());
        holder.username.setText(house.getUsername());
        holder.tittle.setText(house.getTittle());

        imageUrl = house.getImageUrl();

        String timeAgo =(String) DateUtils.getRelativeTimeSpanString(house.getTimeAdded().getSeconds()*1000);
        holder.dateAdded.setText(timeAgo);

        Glide.with(context.getApplicationContext())
                .load(imageUrl)
                .fitCenter()
                .into(holder.imageView);


    }

    @Override
    public int getItemCount() {
        return houseList.size();
    }

}
