package group5.myapplication.fragments

import group5.myapplication.R
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import group5.myapplication.Constants
import group5.myapplication.activities.MainActivity
import group5.myapplication.adapters.FetchAdapter
import group5.myapplication.databinding.FragmentFetchBinding
import org.jsoup.Jsoup
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class FetchFragment : Fragment() {
    private var _binding: FragmentFetchBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: FetchAdapter
    private var fetchThread: Thread? = null
    private var isDownloadComplete = false
    private val downloadedImagePaths = mutableListOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFetchBinding.inflate(inflater, container, false)

        //removes all previous images when user comes back from Leaderboard
        deleteAllDownloadedImages()
        downloadedImagePaths.clear()

        adapter = FetchAdapter(requireContext())
        binding.gridView.adapter = adapter

            binding.fetchButton.setOnClickListener {
                val baseUrl = binding.urlInput.text.toString().trim()
                if (baseUrl.isBlank()) return@setOnClickListener

                isDownloadComplete = false
                binding.nextButton.visibility = View.GONE

                fetchThread?.interrupt()
                fetchThread = null

                adapter.clearImages()
                deleteAllDownloadedImages()
                downloadedImagePaths.clear()

                binding.progressSection.visibility = View.VISIBLE
                binding.progressBar.progress = 0
                binding.progressBar.max = 20

                fetchThread = Thread {
                    try {
                        val urls = scrapeImageUrls(baseUrl, 100)
                        var downloadedCount = 0

                        for (url in urls) {
                            if (Thread.currentThread().isInterrupted) return@Thread

                            val file = createDestFile(url)

                            try {
                                if (!downloadToFileWithUserAgent(url, file)) {
                                    file.delete()
                                    continue
                                }

                                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                                if (bitmap != null) {
                                    downloadedCount++

                                    activity?.runOnUiThread {
                                        adapter.addImage(bitmap, file.absolutePath)
                                        downloadedImagePaths.add(file.absolutePath)
                                        binding.progressBar.progress = downloadedCount
                                        binding.progressText.text =
                                            "Downloading $downloadedCount of 20 images..."
                                    }
                                } else {
                                    file.delete()
                                }

                                if (downloadedCount >= 20) {
                                    activity?.runOnUiThread {
                                        isDownloadComplete = true
                                        binding.nextButton.visibility = View.VISIBLE
                                        binding.progressSection.visibility = View.GONE
                                    }
                                    break
                                }

                            } catch (_: Exception) {
                                file.delete()
                            }
                        }
                    } catch (e: Exception) {
                        if (!Thread.currentThread().isInterrupted) {
                            Log.e("FetchFragment","Failed to download images", e)
                        }
                    }
                }
                fetchThread?.start()
            }

            binding.nextButton.setOnClickListener {
                if (!isDownloadComplete) return@setOnClickListener

                val bundle = Bundle()
                bundle.putStringArrayList("images", ArrayList(downloadedImagePaths))

                requireView()
                    .findNavController().navigate(R.id.action_fetchFragment_to_selectFragment, bundle)
            }

        return binding.root
    }

    // used for clean-up. no active continuous tasks with no loop -> no need for onPause(), onStop(), onResume().
    override fun onDestroyView() {
        fetchThread?.interrupt()
        fetchThread = null
        _binding = null
        super.onDestroyView()
    }

    private fun scrapeImageUrls(baseUrl: String, limit: Int): List<String> {
        val doc = Jsoup
            .connect(baseUrl)
            .userAgent("Mozilla/5.0")
            .timeout(15_000)
            .get()

        return doc.select("img[src]")
            .map { it.attr("abs:src").trim() }
            .filter { it.startsWith("http") }
            .take(limit)
    }

    private fun downloadToFileWithUserAgent(url: String, file: File): Boolean {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "Mozilla/5.0")
        connection.connect()

        connection.inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        connection.disconnect()
        return true
    }

    private fun createDestFile(url: String): File {
        val ext = url.substringAfterLast('.', "").takeIf { it.length <= 4 } ?: "jpg"
        val filename = UUID.randomUUID().toString() + ".$ext"
        val dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        dir?.mkdirs()
        return File(dir, filename)
    }

    private fun deleteAllDownloadedImages() {
        val dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        dir?.listFiles()?.forEach { file ->
            if (file.isFile) file.delete()
        }
    }
}