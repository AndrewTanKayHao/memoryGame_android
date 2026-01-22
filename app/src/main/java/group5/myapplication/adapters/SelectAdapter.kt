package group5.myapplication.adapters

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView

class SelectAdapter(
    private val context: Context,
    private val imagePaths: List<String>
) : BaseAdapter() {

    private val selectedPaths = mutableListOf<String>()

    fun setSelectedImages(selected: List<String>) {
        selectedPaths.clear()
        selectedPaths.addAll(selected)
        notifyDataSetChanged()
    }

    override fun getCount(): Int = imagePaths.size
    override fun getItem(position: Int): Any = imagePaths[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val imageView = (convertView as? ImageView) ?: ImageView(context).apply {
            layoutParams = ViewGroup.LayoutParams(250, 250)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setPadding(4,4,4,4)
        }

        //highlight selected images
        val path = imagePaths[position]
        imageView.setImageBitmap(BitmapFactory.decodeFile(path))

        val isSelected = selectedPaths.contains(path)

        imageView.alpha = if (isSelected) 0.55f else 1f
        imageView.setBackgroundColor(
            if (isSelected) Color.parseColor("#AAFF9800") else Color.TRANSPARENT
        )

        val pad = if (isSelected) 8 else 0
        imageView.setPadding(pad, pad, pad, pad)

        return imageView
    }
}