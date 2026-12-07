package com.example.travellog.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioGroup
import androidx.fragment.app.Fragment
import com.example.travellog.R
import com.example.travellog.utils.AppPreferences

class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val themeGroup = view.findViewById<RadioGroup>(R.id.theme_group)
        val languageGroup = view.findViewById<RadioGroup>(R.id.language_group)

        themeGroup.check(
            when (AppPreferences.theme(requireContext())) {
                "light" -> R.id.theme_light
                "dark" -> R.id.theme_dark
                else -> R.id.theme_system
            }
        )
        languageGroup.check(
            if (AppPreferences.language(requireContext()) == "en") R.id.language_en else R.id.language_ru
        )

        themeGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = when (checkedId) {
                R.id.theme_light -> "light"
                R.id.theme_dark -> "dark"
                else -> "system"
            }
            AppPreferences.saveTheme(requireContext(), value)
        }

        languageGroup.setOnCheckedChangeListener { _, checkedId ->
            val value = if (checkedId == R.id.language_en) "en" else "ru"
            AppPreferences.saveLanguage(requireContext(), value)
        }
    }
}
