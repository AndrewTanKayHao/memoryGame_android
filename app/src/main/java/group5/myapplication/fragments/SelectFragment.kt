package group5.myapplication.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import group5.myapplication.R
import group5.myapplication.adapters.SelectAdapter
import group5.myapplication.databinding.FragmentSelectBinding

class SelectFragment : Fragment() {

    private var _binding: FragmentSelectBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SelectAdapter
    private val selectedImages = mutableListOf<String>()
    private var allImages = listOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSelectBinding.inflate(inflater, container, false)

        allImages = arguments?.getStringArrayList("images") ?: emptyList()

        adapter = SelectAdapter(requireContext(), allImages)
        binding.selectGridView.adapter = adapter

        binding.nextButton.visibility = View.GONE

        binding.selectGridView.setOnItemClickListener { _, _, position, _ ->
            val path = allImages[position]

            if (selectedImages.contains(path)) {
                selectedImages.remove(path)
            } else {
                if (selectedImages.size >= 6) {
                    Toast.makeText(context, "You can select only 6 images", Toast.LENGTH_SHORT).show()
                    return@setOnItemClickListener
                }
                selectedImages.add(path)
            }

            adapter.setSelectedImages(selectedImages)
            binding.selectedCountText.text = "Selected: ${selectedImages.size}/6"
            binding.nextButton.visibility = if (selectedImages.size == 6) View.VISIBLE else View.GONE

        }

        binding.nextButton.setOnClickListener {
            if (selectedImages.size != 6) {
                Toast.makeText(context, "Please select 6 images", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bundle = Bundle().apply {
                putStringArrayList("selected_images", ArrayList(selectedImages))
            }
            binding.root.findNavController()
                .navigate(R.id.action_selectFragment_to_playActivityFragment, bundle)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
