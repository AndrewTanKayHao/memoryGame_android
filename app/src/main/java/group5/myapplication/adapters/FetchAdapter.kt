package group5.myapplication.adapters

import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.content.Context
import android.widget.AbsListView

class FetchAdapter (
    private val context: Context
) : BaseAdapter() {
    data class ImageItem(val bitmap: Bitmap, val filePath: String)
    private val images = mutableListOf<ImageItem>()

    override fun getCount(): Int = images.size
    override fun getItem(position: Int): Any = images[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val imageView = convertView as? ImageView ?: ImageView(context)
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        imageView.layoutParams = AbsListView.LayoutParams(300, 300)
        imageView.setImageBitmap(images[position].bitmap)

        return imageView
    }

    fun addImage(bitmap: Bitmap, filePath: String) {
        images.add(ImageItem(bitmap, filePath))
        notifyDataSetChanged()
    }

    fun clearImages() {
        images.clear()
        notifyDataSetChanged()
    }
}