package group5.myapplication.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import group5.myapplication.Constants
import group5.myapplication.R
import group5.myapplication.activities.MainActivity
import group5.myapplication.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding?= null
    private val binding get() = _binding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding!!.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)
        val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, 0)
        val isPaidUser = prefs.getBoolean(Constants.IS_PAID_USER_KEY, false)

        if (isPaidUser) {
            binding!!.upgradeButton.visibility = View.GONE
            binding!!.tvVipBadge.visibility = View.VISIBLE
        } else {
            binding!!.upgradeButton.visibility = View.VISIBLE
            binding!!.tvVipBadge.visibility = View.GONE
        }

        binding!!.fetchActivityButton.setOnClickListener {
            view.findNavController()
                .navigate(R.id.action_homeFragment_to_fetchFragment)
        }

        binding!!.scoreBoardButton.setOnClickListener {
            view.findNavController()
                .navigate(R.id.action_homeFragment_to_scoreBoardFragment)
        }

        binding!!.upgradeButton.setOnClickListener {
            view.findNavController()
                .navigate(R.id.action_homeFragment_to_checkoutFragment)
        }

        binding!!.logoutButton.setOnClickListener {
            val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, 0).edit()
            prefs.putBoolean(Constants.IS_LOGGED_IN_KEY, false)
            prefs.apply()

            startActivity(Intent(requireContext(), MainActivity::class.java))
            requireActivity().finish()
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}