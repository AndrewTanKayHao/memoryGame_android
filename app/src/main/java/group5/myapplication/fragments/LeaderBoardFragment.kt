package group5.myapplication.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import group5.myapplication.R
import group5.myapplication.adapters.LeaderboardAdapter
import group5.myapplication.api.ApiClient
import group5.myapplication.data.model.Score
import group5.myapplication.databinding.FragmentScoresListBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class LeaderBoardFragment : Fragment() {
    private var _binding: FragmentScoresListBinding?= null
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
        val isLeaderboard = arguments?.getBoolean("is_leaderboard") ?: true
        val adapter = LeaderboardAdapter(isLeaderboard)
        binding.rvScores.layoutManager = LinearLayoutManager(requireContext())
        binding.rvScores.adapter = adapter

        fetchLeaderboard(adapter)

    }

    private fun fetchLeaderboard(adapter: LeaderboardAdapter) {
        ApiClient.leaderboardApi.getLeaderboard()
            .enqueue(object : Callback<List<Score>> {

                override fun onResponse(call: Call<List<Score>>, response: Response<List<Score>>) {

                    Log.d("Leaderboard", "HTTP ${response.code()}")
                    Log.d("Leaderboard", "Body = ${response.body()}")

                    if (response.isSuccessful) {
                        val scores = response.body() ?: emptyList()
                        adapter.setData(scores)
                    } else {
                        Toast.makeText(requireContext(), "Failed to load leaderboard", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<Score>>, t: Throwable) {
                    Log.e("Leaderboard", "API error", t)
                    Toast.makeText(requireContext(), "Leaderboard API error", Toast.LENGTH_SHORT)
                        .show()
                }
            })
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}