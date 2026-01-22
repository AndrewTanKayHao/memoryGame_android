package group5.myapplication.adapters

import android.content.Context
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import group5.myapplication.R

class PlayActivityImageGridAdapter(
    private val context: Context,
    private val images: List<String>
) : BaseAdapter()  {
    override fun getCount() = images.size
    override fun getItem(position: Int) = images[position]
    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.card_view, parent, false)

        val imageView = view.findViewById<ImageView>(R.id.img_card)

        // Initially hide the image (show back)
        imageView.setImageResource(R.drawable.card_back)

        return view
    }

    fun reveal(imageView: ImageView, imagePath: String) {
        imageView.setImageBitmap(BitmapFactory.decodeFile(imagePath))

    }
}