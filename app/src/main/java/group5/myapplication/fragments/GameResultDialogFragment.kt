package group5.myapplication.fragments

import android.R.interpolator.bounce
import android.app.AlertDialog
import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.fragment.app.DialogFragment
import group5.myapplication.R
import group5.myapplication.databinding.DialogGameResultBinding

class GameResultDialogFragment(): DialogFragment(){

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        isCancelable = false
        val binding = DialogGameResultBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(binding.root)
            .create()

        dialog?.window?.setWindowAnimations(R.style.GameResultDialogAnimation)

        val timeMs = arguments?.getLong("TIME_MS") ?: 0L
        val isWin = arguments?.getBoolean("IS_WIN") ?: false
        val seconds = timeMs / 1000



        binding.apply {

            //animate trophy to bounce
            fun animateBounce(view:View,times: Int) {
                if (times <= 0) return

                ivWin.animate()
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(300)
                    .withEndAction {
                        ivWin.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(150)
                            .withEndAction {
                                animateBounce(view,times - 1)
                            }
                            .start()
                    }
                    .start()
            }

            if (isWin) {
                tvTitle.text = "🎉 Congrats! You Win"
                tvTime.text = "Time: ${seconds}s"
                tvTime.visibility = View.VISIBLE
                btnScoreboard.visibility = View.VISIBLE
                ivWin.visibility = View.VISIBLE
                ivGameOver.visibility = View.GONE
                animateBounce(ivWin,5)

            } else {
                tvTitle.text = "❌ Game Over, Try Again!"
                tvTime.visibility = View.GONE
                btnScoreboard.visibility = View.GONE
                ivGameOver.visibility=View.VISIBLE
                ivWin.visibility = View.GONE
                animateBounce(ivGameOver,5)
            }

            btnScoreboard.setOnClickListener {
                parentFragmentManager.setFragmentResult(
                    "GAME_RESULT",
                    Bundle().apply { putString("ACTION", "GO_SCOREBOARD")
                                                putLong("TIME_MS", timeMs)
                                                putBoolean("IS_WIN", isWin) }
                )
                dismiss()
            }

            btnPlayAgain.setOnClickListener {
                parentFragmentManager.setFragmentResult(
                    "GAME_RESULT",
                    Bundle().apply { putString("ACTION", "GO_HOME")
                        putLong("TIME_MS", timeMs)
                        putBoolean("IS_WIN", isWin)}
                )
                dismiss()
            }


        }
        return dialog
    }
    companion object {
            fun newInstance(timeMs: Long, isWin: Boolean): GameResultDialogFragment {
                val fragment = GameResultDialogFragment()
                val args = Bundle()
                args.putLong("TIME_MS", timeMs)
                args.putBoolean("IS_WIN", isWin)
                fragment.arguments = args
                return fragment
            }
    }
}