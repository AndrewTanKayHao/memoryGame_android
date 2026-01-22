package group5.myapplication.fragments

import android.content.Context.MODE_PRIVATE
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaPlayer
import android.util.Log
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log.e
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.get
import group5.myapplication.R
import group5.myapplication.databinding.FragmentPlayActivityBinding
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import group5.myapplication.Constants
import group5.myapplication.adapters.PlayActivityImageGridAdapter
import group5.myapplication.api.ApiClient
import group5.myapplication.data.model.UserTimingDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PlayActivityFragment : Fragment() {
    private var _binding: FragmentPlayActivityBinding? = null
    private val binding get() = _binding!!

    //Initialized inside onViewCreated() based on paid/free user
    private lateinit var gridView: GridView

    //QuoteArray for paid users
    private val quoteArray = arrayOf("\"Dreams don't work unless you do!\"", "\"Be not afraid of growing slowly; be afraid only of standing still!\"",
        "\"Only you can change your life!\"", "\"The most effective way to learn it, is to do it!\"",
        "\"It's not whether you get knocked down. It's whether you get up!\"")

    //Advertisment Image List for free users
    private val adImages = listOf(
        R.drawable.ad1,
        R.drawable.ad2,
        R.drawable.ad3,
        R.drawable.ad4,
        R.drawable.ad5,
    )
    private var adIndex = 0
    private var quoteIndex = 0
    // Check if there is an active adLoopJob
    private var adLoopJob: Job? = null
    private var quoteLoopJob: Job? = null

    /*//CountDownTimer Settings
    private lateinit var countDownTimer: CountDownTimer
    private val startTimeInMillis: Long = 60000 // 1 minutes
    private var currentTimeInMillis = startTimeInMillis*/

    //CountUp Timer
    private var elapsedTime: Long = 0L // Track elapsed time in milliseconds
    private var startTime: Long = 0L // Stores the time when the timer starts
    private var currentElapsedTime: Long = 0L // Pass this value to leaderboard
    private val handler = Handler(Looper.getMainLooper()) // Handler to post tasks on the main thread
    private var isTimerRunning = false // Flag to check if the timer is running

    // MediaPlayer instance
    private var mediaPlayer: MediaPlayer? = null
    //ImageGrid Settings
    private var firstSelectedPosition: Int? = null
    private var secondSelectedPosition: Int? = null
    private var isBusy = false // False means the cards can be flipped

    private var isGameActive = true // True means the cards can be flipped
    private val matchedPositions = mutableSetOf<Int>() // Tracks the indexes of cards that have been matched

    private var isPaidUser = false
    private lateinit var images: List<String>
    private lateinit var gameImages: List<String>

    // Inflate the Binded view FragmentPlayActivityBinding (fragment_play_activity.xml))
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlayActivityBinding.inflate(inflater, container, false)
        return binding.root
    }

    // Decides whether to display the paid or free version of fragment_play_activity
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isPaidUser = isPaidUser()

        if (isPaidUser) {
            binding.paidContainer.visibility = View.VISIBLE
            binding.freeContainer.visibility = View.GONE
            //binding.tvQuote.visibility = View.GONE
            gridView = binding.tvPaidActivity
        } else {
            binding.freeContainer.visibility = View.VISIBLE
            binding.paidContainer.visibility = View.GONE
            gridView = binding.tvFreeActivity
        }

        startBackgroundMusic()

        //add images
        images = arguments?.getStringArrayList("selected_images") ?: emptyList()
        gameImages = (images + images).shuffled()

        val adapter = PlayActivityImageGridAdapter(requireContext(), gameImages)

        gridView.adapter = adapter
        setupClickListener()

        parentFragmentManager.setFragmentResultListener(
            "GAME_RESULT",
            viewLifecycleOwner
        ) { _, bundle ->
            val timeMs = bundle.getLong("TIME_MS", -1L)

            when (bundle.getString("ACTION")) {
                "GO_SCOREBOARD" -> {
                    view.post {
                        val navOptions = NavOptions.Builder()
                            .setPopUpTo(R.id.playActivityFragment, true)
                            .build()

                        val args = Bundle().apply {
                            putLong("HIGHLIGHT_TIME_MS", timeMs)
                        }
                        findNavController()
                            .navigate(R.id.action_playActivityFragment_to_scoreBoardFragment, args, navOptions)
                    }
                }

                "GO_HOME" -> {
                    view.post {
                        val navOptions = NavOptions.Builder()
                            .setPopUpTo(R.id.playActivityFragment, true)
                            .build()
                        findNavController()
                            .navigate(R.id.action_playActivityFragment_to_homeFragment, null, navOptions)
                    }
                }
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun startBackgroundMusic() {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.background_music) // Replace with your music file in res/raw
            mediaPlayer?.isLooping = true // Loop the music
            mediaPlayer?.start() // Start the music
        }
    }

    /*//CountDownTimer Implementation, interval of 1000 = ticks every second
    fun startTimer(remainingTime:Long) {
        countDownTimer = object : CountDownTimer(remainingTime, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                // Convert milliseconds to hours, minutes, seconds
                currentTimeInMillis = millisUntilFinished
                val totalSeconds = millisUntilFinished / 1000
                val hours = totalSeconds / 3600
                val minutes = (totalSeconds % 3600) / 60
                val seconds = totalSeconds % 60
                val timeFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                // Update the TextView with the remaining time
                binding.tvTimer.text = timeFormatted
            }

            override fun onFinish() {
                // Actions to perform when the timer finishes
                binding.tvTimer.text = "00:00:00"
                isGameActive = false
                Toast.makeText(requireContext(), "Time's up!", Toast.LENGTH_SHORT).show()
                disableGridView()
                //proceed to leaderboard
                leaderboardNav()
            }
        }.start()
    }*/

    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            // Calculate the elapsed time by subtracting the startTime from the current time
            currentElapsedTime = SystemClock.elapsedRealtime() - startTime + elapsedTime

            // Convert elapsed time to seconds, minutes, hours
            val totalSeconds = currentElapsedTime / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60

            // Format the time as HH:MM:SS
            val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)

            // Update the UI with the formatted time
            binding.tvTimer.text = formattedTime

            if (totalSeconds >= 120) { // 2 minutes = 120 seconds
                // Stops the timer
                handler.removeCallbacks(this)
                // Actions to perform when the timer finishes
                binding.tvTimer.text = "00:02:00"
                isGameActive = false
                //Toast.makeText(requireContext(), "Time's up!", Toast.LENGTH_SHORT).show()
                disableGridView()
                adLoopJob?.cancel()
                quoteLoopJob?.cancel()
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                //proceed to leaderboard
                showGameDialog(totalSeconds,false)
            }
            else {
                if(totalSeconds >= 90){
                    binding.tvTimer.setTextColor(Color.parseColor("#FF0000"))
                }
                // Continue updating every second if time has not reached the stop limit
                handler.postDelayed(this, 1000)
            }
        }
    }

    fun startTimer() {
        if (!isTimerRunning) {
            // Store the current system time when the timer starts
            startTime = SystemClock.elapsedRealtime()
            handler.post(updateTimeRunnable)  // Start updating every second
            isTimerRunning = true
        }
    }

    fun pauseTimer() {
        if (isTimerRunning) {
            // Remove the runnable from the handler (stops the updates)
            handler.removeCallbacks(updateTimeRunnable)
            elapsedTime += SystemClock.elapsedRealtime() - startTime  // Add the time that has passed
            isTimerRunning = false
        }
    }

    fun resetTimer() {
        // Reset elapsedTime and stop the updates
        elapsedTime = 0L
        handler.removeCallbacks(updateTimeRunnable)
        binding.tvTimer.text = "00:00:00"
        isTimerRunning = false
    }

    //Advertisement Implementation
    private fun startAdLoop() {
        adLoopJob?.cancel()
        adLoopJob = viewLifecycleOwner.lifecycleScope.launch {
            while (!isPaidUser) { // Infinite loop
                // Update UI on the main thread using lifecycleScope
                binding.tvFreeAdvert.setImageResource(adImages[adIndex])
                // Move to the next text
                adIndex = (adIndex + 1) % adImages.size

                // Wait for 30 seconds
                delay(30000L)
            }
        }
    }

    private fun startQuoteLoop() {
        quoteLoopJob?.cancel()
        quoteLoopJob = viewLifecycleOwner.lifecycleScope.launch {
            while (true) { // Infinite loop
                // Update UI on the main thread using lifecycleScope
                binding.tvQuote.text = (quoteArray[quoteIndex])
                // Move to the next text
                quoteIndex = (quoteIndex + 1) % adImages.size

                // Wait for 7 seconds
                delay(7000L)
            }
        }
    }

    private fun setupClickListener() {

        //_	The parent (GridView) – unused
        //view	The actual item view that was clicked
        //position	Index of the clicked item (0–11 for 12 cards)
        //_	Row ID – unused
        gridView.setOnItemClickListener { _, view, position, _ ->
            if (!isGameActive) return@setOnItemClickListener
            // 1) Ignore clicks if busy, matched, or already flipped
            if (isBusy || matchedPositions.contains(position) || position == firstSelectedPosition) return@setOnItemClickListener
            val imageView = view.findViewById<ImageView>(R.id.img_card)
//            flipCard(imageView, gameImages[position])   // Animate card flip

            // 2) Reveal the card
//            imageView.setImageResource(gameImages[position])
            flipCard(imageView) {
                imageView.setImageBitmap(
                    BitmapFactory.decodeFile(gameImages[position])
                )
            }

            // 3) First card selection
            if (firstSelectedPosition == null) {
                firstSelectedPosition = position
                return@setOnItemClickListener
            }

            // 4️) Second card selection
            secondSelectedPosition = position
            isBusy = true   // lock input prevent further clicking
            checkForMatch()
        }
    }

    //Check for Matching Cards Handler Function
    private fun checkForMatch() {
        val firstPosition = firstSelectedPosition!!
        val secondPosition = secondSelectedPosition!!

        if (gameImages[firstPosition] == gameImages[secondPosition]) {
            // Card Match handling
            matchedPositions.add(firstPosition)
            matchedPositions.add(secondPosition)
            val card1 = gridView.get(firstPosition)
            val card2 = gridView.get(firstPosition)
            card1.findViewById<ImageView>(R.id.img_card)?.let { animateMatched(it) }
            card2.findViewById<ImageView>(R.id.img_card)?.let { animateMatched(it) }
            val mediaPlayer = MediaPlayer.create(requireContext(), R.raw.cash_2)

            // Play the sound
            mediaPlayer.start()

            resetSelection()
            verifyScore()
        } else {
            // Card Not Matching handling
            flipCardsBack(firstPosition, secondPosition)
        }
    }
    //Initial Card Flip Handler
//    private fun flipCard(imageView: ImageView, newImageRes: Int) {
    private fun flipCard(imageView: ImageView, onHalfFlip: () -> Unit) {

        // First half rotation (0° → 90°)
        imageView.animate()
            .rotationY(90f)
            .setDuration(150)
            .withEndAction {
//                // Change image at halfway
//                imageView.setImageResource(newImageRes)
                onHalfFlip()
                // Second half rotation (90° → 0°)
                imageView.rotationY = -90f
                imageView.animate()
                    .rotationY(0f)
                    .setDuration(150)
                    .start()
            }
            .start()
    }

    //Flip Back Non-Matching Cards Handler Function
    private fun flipCardsBack(position1: Int, position2: Int) {
        gridView.postDelayed({
            val view1 = gridView.getChildAt(position1)
            val view2 = gridView.getChildAt(position2)

            view1?.findViewById<ImageView>(R.id.img_card)
                ?.setImageResource(R.drawable.card_back)

            view2?.findViewById<ImageView>(R.id.img_card)
                ?.setImageResource(R.drawable.card_back)

            resetSelection()
        }, 1000)
    }

    // Animation for Matching Pair of Cards
    private fun animateMatched(imageView: ImageView) {
        imageView.animate()
            .scaleX(1.2f)
            .scaleY(1.2f)
            .setDuration(150)
            .withEndAction {
                imageView.animate().scaleX(1f).scaleY(1f).duration = 150
            }
            .start()
    }

    private fun resetSelection() {
        firstSelectedPosition = null
        secondSelectedPosition = null
        isBusy = false
    }

    //Win/Loss Condition & Current Score Handling
    private fun verifyScore(){
        //Update score
        binding.tvCounter.text = getString(R.string.play_activity_score, ((matchedPositions.size)/2).toString())
        if (matchedPositions.size == gameImages.size) {
            disableGridView()
            handler.removeCallbacks(updateTimeRunnable)
            val timeTakenMillis = currentElapsedTime
            val timeTakenFormatted = formatTime(timeTakenMillis)
            //Toast.makeText(requireContext(), "You win! Time taken: $timeTakenFormatted", Toast.LENGTH_LONG).show()
            adLoopJob?.cancel()
            quoteLoopJob?.cancel()
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            //proceed to leaderboard
            callUpdateTimingApi(timeTakenMillis)
            showGameDialog(timeTakenMillis,true)
        }
    }

    private fun formatTime(ms: Long): String {
        val seconds = ms / 1000
        return "$seconds seconds"
    }

    // Call the PlayActivityTiming API to pass data through the UserTimingDto to dotNet server
    private fun callUpdateTimingApi(timeTakenMillis: Long){
        val tag = "callUpdateTimingApi-Tag"
        Log.d(tag, "Initializing callUpdateTimingApi");

        val userId = getUserId()

        ApiClient.timingApi.addTiming(UserTimingDto(userId,timeTakenMillis))
            .enqueue(object:Callback<Unit> {
                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if(response.isSuccessful) {
                        Log.d(tag, "Timing saved successfully")
                    } else {
                        val errorMsg = response.errorBody()?.string()
                        Toast.makeText(requireContext(), "Failed to save timing", Toast.LENGTH_SHORT)
                        Log.e(tag, "Failed to save: ${response.code()} , Error=$errorMsg")
                    }
                }
                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    Toast.makeText(requireContext(), "Failed to save timing", Toast.LENGTH_SHORT)
                }
            })
    }

    private fun disableGridView(){
        isGameActive=false
        gridView.alpha = 0.5f   // make it semi-transparent
        gridView.isEnabled = false // prevents scrolling/clicks
    }

    private fun showGameDialog(timeTakenMillis: Long, isWin: Boolean) {
        val dialog = GameResultDialogFragment.newInstance(timeTakenMillis, isWin)
        dialog.show(parentFragmentManager, "GameResultDialog")
    }

    override fun onStart(){
        super.onStart()
        if (!isPaidUser) {
            startAdLoop()
        } else {
            startQuoteLoop()
        }
        startTimer()
    }

    override fun onResume() {
        super.onResume()
        // Start the Advertisement loop
        if (!isPaidUser) {
            if (adLoopJob == null || adLoopJob?.isActive == false) {
                startAdLoop()
            }
        } else {
            startQuoteLoop()
        }
        // Resume the timer from the last saved time (only if the timer is not running)
        if (isTimerRunning) {
            startTimer()
        }

        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(requireContext(), R.raw.background_music)
            mediaPlayer?.isLooping = true
        }

        mediaPlayer?.start()
    }

    override fun onPause() {
        super.onPause()
        // Stop loop to avoid unnecessary work
        if (isTimerRunning) {
            pauseTimer()
        }
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
        }
    }

    override fun onStop() {
        super.onStop()
        adLoopJob?.cancel()
        quoteLoopJob?.cancel()
        adLoopJob = null
        handler.removeCallbacks(updateTimeRunnable)
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun getUserId(): Int {
        val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE)

        return prefs.getInt(Constants.USER_ID_KEY, -1)
    }

    private fun isPaidUser(): Boolean {
        val prefs = requireContext().getSharedPreferences(Constants.USER_SESSION, MODE_PRIVATE)

        return prefs.getBoolean(Constants.IS_PAID_USER_KEY, false)
    }

}