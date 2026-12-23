package simplemath.math.games.subtractiongames.mathgames.page.home.dialog

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.widget.AppCompatTextView
import com.example.forkmathgame.R
import com.example.forkmathgame.base.BaseBottomSheetDialog
import com.example.forkmathgame.data.enumrate.AgeType
import com.example.forkmathgame.databinding.LayoutBottomDialogSelectAgeBinding
import com.example.forkmathgame.view.AnimImageView

class SelectAgeBottomDialog(context: Context, private val listener: OnAgeSelectedListener) : BaseBottomSheetDialog(context) {
    private var animDogIV: AnimImageView? = null

    val binding get() = _binding!!

    private var _binding: LayoutBottomDialogSelectAgeBinding? = null
    fun setView() {
        _binding = LayoutBottomDialogSelectAgeBinding.inflate(LayoutInflater.from(context))
        setCancelable(false)
        setContentView(binding.root)

        val optionOneTV = binding.tvBtOption1
        val optionTwoTV = binding.tvBtOption2
        val optionThreeTV = binding.tvBtOption3

        optionOneTV.text = context.getString(R.string.age_x_and_below, "6")
        optionTwoTV.text = context.getString(R.string.age_between_x_to_x, "6", "18")
        optionThreeTV.text = context.getString(R.string.age_x_and_above, "18")

        optionOneTV.setOnClickListener {
            listener.onAgeSelected(AgeType.UNDER_6)
            dismissMe()
        }
        optionTwoTV.setOnClickListener {
            listener.onAgeSelected(AgeType.BETWEEN_6_18)
            dismissMe()
        }
        optionThreeTV.setOnClickListener {
            listener.onAgeSelected(AgeType.OVER_18)
            dismissMe()
        }

        animDogIV = findViewById(R.id.aiv_top)
        animDogIV?.setAnimResources(arrayListOf(R.drawable.pic_anim_bottom_dialog_dog_open_eyes, R.drawable.pic_anim_bottom_dialog_dog_close_eyes, R.drawable.pic_anim_bottom_dialog_dog_open_eyes), arrayListOf(1500, 200, 1500))
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        animDogIV?.destroy()
    }

    interface OnAgeSelectedListener {
        fun onAgeSelected(ageType: AgeType)
    }

    companion object {
        fun getInstance(context: Context, listener: OnAgeSelectedListener): SelectAgeBottomDialog {
            val instance = SelectAgeBottomDialog(context, listener)
            instance.setView()
            return instance
        }
    }
}