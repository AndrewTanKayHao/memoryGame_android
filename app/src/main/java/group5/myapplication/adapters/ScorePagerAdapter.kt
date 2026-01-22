package group5.myapplication.adapters

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import group5.myapplication.fragments.LeaderBoardFragment
import group5.myapplication.fragments.ScoreBoardFragment

class ScorePagerAdapter(fragment: Fragment,private val highlightTimeMs: Long): FragmentStateAdapter(fragment) {
    override fun getItemCount() = 2
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ScoreBoardFragment().apply {
                arguments = Bundle().apply {
                    putBoolean("is_leaderboard", false)
                    putLong("HIGHLIGHT_TIME_MS", highlightTimeMs)
                }
            }

            else -> LeaderBoardFragment().apply {
                arguments = Bundle().apply {
                    putBoolean("is_leaderboard", true)
                }
            }
        }
    }
    }