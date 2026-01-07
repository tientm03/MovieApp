package com.example.movieapp.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.movieapp.R
import com.example.movieapp.model.SlideItem

class SlideAdapter(
    private val slideItems: MutableList<SlideItem>,
    private val viewPager2: ViewPager2
) : RecyclerView.Adapter<SlideAdapter.SlideViewHolder>() {

    private lateinit var context: Context

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlideViewHolder {
        context = parent.context
        val view = LayoutInflater.from(context)
            .inflate(R.layout.slide_item_container, parent, false)
        return SlideViewHolder(view)
    }

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        holder.setImage(slideItems[position])

//        // auto infinite scroll
//        if (position == slideItems.size - 2) {
//            viewPager2.post(runnable)
//        }
    }

    override fun getItemCount(): Int = slideItems.size

    inner class SlideViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val imageView: ImageView = itemView.findViewById(R.id.slideImage)

        fun setImage(slideItem: SlideItem) {
            val requestOptions = RequestOptions()
                .transform(CenterCrop(), RoundedCorners(60))

            Glide.with(context)
                .load(slideItem.image)
                .apply(requestOptions)
                .into(imageView)
        }
    }

    private val runnable = Runnable {
        slideItems.addAll(slideItems)
        notifyDataSetChanged()
    }
}
