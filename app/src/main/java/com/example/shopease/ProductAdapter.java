package com.example.shopease;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private static final String TAG = "ProductAdapter";
    private final List<Product> productList;
    private final OnItemClickListener onItemClickListener;
    private final Context context;

    public ProductAdapter(List<Product> productList, OnItemClickListener onItemClickListener, Context context) {
        this.productList = productList;
        this.onItemClickListener = onItemClickListener;
        this.context = context;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        // Set product name and price
        holder.productName.setText(product.getName());
        holder.productPrice.setText(String.format(Locale.getDefault(), "$%.2f", product.getPrice()));

        // Style the price text dynamically
        holder.productPrice.setTextColor(Color.parseColor("#FF5722")); // Orange color for price

        // Reset the ImageView to its default state
        holder.productImage.setImageDrawable(null); // Clear any existing drawable
        holder.productImage.setImageResource(0); // Clear any set image resource

        // Load product image using Glide with error handling and URL validation
        String imageUrl = product.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty() && imageUrl.startsWith("http")) {
            RequestOptions requestOptions = new RequestOptions()
                    .placeholder(R.drawable.general)
                    .error(R.drawable.general)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .circleCrop();

            Glide.with(context)
                    .load(imageUrl)
                    .apply(requestOptions)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            Log.e(TAG, "Glide load failed for URL: " + imageUrl, e);
                            return false; // Let Glide handle the error (display the error image)
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            return false; // Let Glide handle the display
                        }
                    })
                    .into(holder.productImage);
        } else {
            Log.e(TAG, "Invalid image URL: " + imageUrl);
            Glide.with(context)
                    .load(R.drawable.general)
                    .circleCrop()
                    .into(holder.productImage);
        }

        // Handle item click
        holder.itemView.setOnClickListener(v -> onItemClickListener.onItemClick(product));
    }

    @Override
    public int getItemCount() {
        return productList != null ? productList.size() : 0; // Safety check for null list
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView productName, productPrice;
        ImageView productImage;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.productName);
            productPrice = itemView.findViewById(R.id.productPrice);
            productImage = itemView.findViewById(R.id.productImage);
        }
    }

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }
}