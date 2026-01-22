package group5.myapplication.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import group5.myapplication.R
import group5.myapplication.data.model.Score
import group5.myapplication.databinding.ItemLeaderboardBinding

class LeaderboardAdapter(private val isLeaderboard: Boolean) : RecyclerView.Adapter<LeaderboardAdapter.VH>() {
    //This list holds the data shown on screen
    private val items = mutableListOf<Score>()
    private var highlightSeconds: Int? = null
    fun setData(newItems: List<Score>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding =
            ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = items[position]
        val rank = position + 1
        holder.binding.tvRank.text = rank.toString()
        holder.binding.tvUsername.text = s.username
        holder.binding.tvTime.text = "${s.timeSeconds}s"
        val shouldHighlight =
            (!isLeaderboard) && (highlightSeconds != null) && (s.timeSeconds == highlightSeconds)
        holder.binding.root.setBackgroundColor(
            if (shouldHighlight) Color.parseColor("#FFF3CD") else Color.TRANSPARENT
        )
        if (isLeaderboard) {
            when (rank) {
                1 -> {
                    holder.binding.ivTrophy.visibility = View.VISIBLE
                    holder.binding.ivTrophy.setColorFilter(Color.parseColor("#FFD700"))
                }

                2 -> {
                    holder.binding.ivTrophy.visibility = View.VISIBLE
                    holder.binding.ivTrophy.setColorFilter(Color.parseColor("#C0C0C0"))
                }

                3 -> {
                    holder.binding.ivTrophy.visibility = View.VISIBLE
                    holder.binding.ivTrophy.setColorFilter(Color.parseColor("#CD7F32"))
                }

                else -> {
                    holder.binding.ivTrophy.visibility = View.INVISIBLE
                }
            }
        } else {
            holder.binding.ivTrophy.visibility = View.GONE
        }
    }


    override fun getItemCount(): Int = items.size

    fun setHighlightSeconds(seconds: Int?) {
        highlightSeconds = seconds
    }
}
