package com.example.pagematch_project.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pagematch_project.databinding.ActivitySurveyBinding
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class SurveyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivitySurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
        val prefs = getSharedPreferences("reading_preferences", MODE_PRIVATE)
        if (savedInstanceState == null) {
            select(binding.chipGenre, prefs.getString("genre", "fiction").orEmpty())
            select(binding.chipMood, prefs.getString("mood", "light").orEmpty())
            select(binding.chipLength, prefs.getString("length", "short").orEmpty())
        }
        binding.btnShowRecommendations.setOnClickListener {
            prefs.edit().putString("genre", selected(binding.chipGenre))
                .putString("mood", selected(binding.chipMood)).putString("length", selected(binding.chipLength)).apply()
            finish()
        }
    }

    private fun select(group: ChipGroup, key: String) {
        for (index in 0 until group.childCount) {
            val chip = group.getChildAt(index) as Chip
            if (chip.tag == key) group.check(chip.id)
        }
    }
    private fun selected(group: ChipGroup): String {
        for (index in 0 until group.childCount) {
            val chip = group.getChildAt(index) as Chip
            if (chip.isChecked) return chip.tag.toString()
        }
        return (group.getChildAt(0) as Chip).tag.toString()
    }
}
