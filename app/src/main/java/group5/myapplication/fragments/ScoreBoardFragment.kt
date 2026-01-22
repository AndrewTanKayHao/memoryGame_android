package group5.myapplication.fragments

import android.content.Context.MODE_PRIVATE
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import group5.myapplication.Constants
import group5.myapplication.adapters.LeaderboardAdapter
import group5.myapplication.api.ApiClient
import group5.myapplication.data.model.Score
import group5.myapplication.databinding.FragmentScoresListBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class ScoreBoardFragment : Fragment() {
    private var _binding: FragmentScoresListBinding? = null
    private val binding get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentScoresListBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val isLeaderboard = arguments?.getBoolean("is_leaderboard")?:false
        val highlightMs = arguments?.getLong("HIGHLIGHT_TIME_MS", -1L) ?: -1L
        val highlightSeconds = if (highlightMs > 0) (highlightMs / 1000).toInt() else null

        val adapter = LeaderboardAdapter(isLeaderboard).apply {
            setHighlightSeconds(highlightSeconds)
        }
        binding.rvScores.adapter = adapter
        binding.rvScores.layoutManager = LinearLayoutManager(requireContext())

        getUserScores(adapter)

//        adapter.setData(listOf(
//            Score("Me", 60),
//            Score("Me", 58),
//            Score("Me", 55),
//            Score("Me", 52),
//            Score("Me", 48),
//            Score("Me", 60),
//            Score("Me", 58),
//            Score("Me", 55),
//            Score("Me", 52),
//            Score("Me", 48)
//        ))
    }
    companion object {
        fun newInstance(isLeaderboard: Boolean): ScoreBoardFragment {
            val fragment = ScoreBoardFragment()
            val args = Bundle()
            args.putBoolean("is_leaderboard", isLeaderboard)
            fragment.arguments = args
            return fragment
        }
    }

    private fun getUserScores(adapter: LeaderboardAdapter) {
        val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE)

        val userId = prefs.getInt(Constants.USER_ID_KEY, -1)

        ApiClient.timingApi.getBestUserTimings(userId)
            .enqueue(object : Callback<List<Score>> {

                override fun onResponse(call: Call<List<Score>>, response: Response<List<Score>>) {
                    if (response.isSuccessful) {
                        val scores = response.body() ?: emptyList()
                        adapter.setData(scores)
                    } else {
                        Toast.makeText(requireContext(), "Failed to load scores", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<Score>>, t: Throwable) {
                    Toast.makeText(requireContext(), "ScoreBoard API error", Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}