package ru.rut.democamera.ui.gallery

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ru.rut.democamera.data.model.MediaFile
import ru.rut.democamera.databinding.ItemMediaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryAdapter(
    private val mediaFiles: List<MediaFile>,
    private val onClick: (MediaFile) -> Unit
) : RecyclerView.Adapter<GalleryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemMediaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemMediaBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = mediaFiles[position]

        Glide.with(holder.itemView)
            .load(file.uri)
            .centerCrop()
            .into(holder.binding.thumbnail)

        if (file.isVideo) {
            holder.binding.playIcon.visibility = View.VISIBLE
        } else {
            holder.binding.playIcon.visibility = View.GONE
        }

        val sdf = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault())
        holder.binding.dateText.text = sdf.format(Date(file.date))

        holder.itemView.setOnClickListener { onClick(file) }
    }

    override fun getItemCount() = mediaFiles.size
}