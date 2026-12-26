/*
 * Copyright 2019 Google Inc. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package com.google.mlkit.samples.nl.translate.kotlin

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.mlkit.samples.nl.translate.R
import java.util.Locale

/***
 * Fragment view for handling translations
 */
class TranslateFragment : Fragment(), TextToSpeech.OnInitListener {

  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  private lateinit var speechLauncher: ActivityResultLauncher<Intent>

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setHasOptionsMenu(false)

    // Speech-to-Text result launcher
    speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK && result.data != null) {
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        if (!matches.isNullOrEmpty()) {
          val recognizedText = matches[0]
          val view = view ?: return@registerForActivityResult
          val srcTextView: TextInputEditText = view.findViewById(R.id.sourceText)
          srcTextView.setText(recognizedText)
          srcTextView.setSelection(recognizedText.length)
        }
      }
    }
  }

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?,
  ): View? {
    return inflater.inflate(R.layout.translate_fragment, container, false)
  }

  @SuppressLint("ClickableViewAccessibility")
  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)

    tts = TextToSpeech(requireContext(), this)

    val switchButton = view.findViewById<Button>(R.id.buttonSwitchLang)
    val sourceSyncButton = view.findViewById<ToggleButton>(R.id.buttonSyncSource)
    val targetSyncButton = view.findViewById<ToggleButton>(R.id.buttonSyncTarget)
    val srcTextView: TextInputEditText = view.findViewById(R.id.sourceText)
    val targetTextView = view.findViewById<TextView>(R.id.targetText)
    val downloadedModelsTextView = view.findViewById<TextView>(R.id.downloadedModels)
    val sourceLangSelector = view.findViewById<Spinner>(R.id.sourceLangSelector)
    val targetLangSelector = view.findViewById<Spinner>(R.id.targetLangSelector)

    val voiceInputBtn = view.findViewById<MaterialButton>(R.id.buttonVoiceInput)
    val clearTextBtn = view.findViewById<MaterialButton>(R.id.buttonClearText)
    val speakTargetBtn = view.findViewById<MaterialButton>(R.id.buttonSpeakTarget)
    val copyTargetBtn = view.findViewById<MaterialButton>(R.id.buttonCopyTarget)

    val viewModel = ViewModelProvider(this)[TranslateViewModel::class.java]

    // Set up source and target language spinners with default selections
    val adapter = ArrayAdapter(
      requireContext(),
      android.R.layout.simple_spinner_dropdown_item,
      viewModel.availableLanguages
    )
    sourceLangSelector.adapter = adapter
    targetLangSelector.adapter = adapter

    // Set default selections: Source = Traditional Chinese (zh), Target = English (en)
    val zhLang = viewModel.availableLanguages.find { it.code == "zh" }
    val enLang = viewModel.availableLanguages.find { it.code == "en" }
    if (zhLang != null) sourceLangSelector.setSelection(adapter.getPosition(zhLang))
    if (enLang != null) targetLangSelector.setSelection(adapter.getPosition(enLang))

    sourceLangSelector.onItemSelectedListener = object : OnItemSelectedListener {
      override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        setProgressText(targetTextView)
        viewModel.sourceLang.value = adapter.getItem(position)
      }

      override fun onNothingSelected(parent: AdapterView<*>?) {
        targetTextView.text = ""
      }
    }

    targetLangSelector.onItemSelectedListener = object : OnItemSelectedListener {
      override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        setProgressText(targetTextView)
        viewModel.targetLang.value = adapter.getItem(position)
      }

      override fun onNothingSelected(parent: AdapterView<*>?) {
        targetTextView.text = ""
      }
    }

    switchButton.setOnClickListener {
      val targetText = targetTextView.text.toString()
      setProgressText(targetTextView)
      val sourceLangPosition = sourceLangSelector.selectedItemPosition
      sourceLangSelector.setSelection(targetLangSelector.selectedItemPosition)
      targetLangSelector.setSelection(sourceLangPosition)

      srcTextView.setText(targetText)
      viewModel.sourceText.value = targetText
    }

    // Toggle buttons to download/delete models
    sourceSyncButton.setOnCheckedChangeListener { _, isChecked ->
      val language = adapter.getItem(sourceLangSelector.selectedItemPosition)
      if (language != null) {
        if (isChecked) {
          viewModel.downloadLanguage(language)
        } else {
          viewModel.deleteLanguage(language)
        }
      }
    }

    targetSyncButton.setOnCheckedChangeListener { _, isChecked ->
      val language = adapter.getItem(targetLangSelector.selectedItemPosition)
      if (language != null) {
        if (isChecked) {
          viewModel.downloadLanguage(language)
        } else {
          viewModel.deleteLanguage(language)
        }
      }
    }

    // Voice Input Button (Speech-to-Text)
    voiceInputBtn.setOnClickListener {
      val currentSourceLang = adapter.getItem(sourceLangSelector.selectedItemPosition)?.code ?: "zh"
      val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        val speechLocale = when (currentSourceLang) {
          "zh" -> "zh-TW"
          "en" -> "en-US"
          "ja" -> "ja-JP"
          "ko" -> "ko-KR"
          else -> currentSourceLang
        }
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocale)
        putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.source_text_hint))
      }
      try {
        speechLauncher.launch(speechIntent)
      } catch (_: Exception) {
        Toast.makeText(requireContext(), R.string.speech_not_supported, Toast.LENGTH_SHORT).show()
      }
    }

    // Clear Button
    clearTextBtn.setOnClickListener {
      srcTextView.setText("")
      targetTextView.text = ""
      viewModel.sourceText.value = ""
    }

    // TTS Speak Target Text Button
    speakTargetBtn.setOnClickListener {
      val textToSpeak = targetTextView.text.toString()
      if (textToSpeak.isNotEmpty() && textToSpeak != getString(R.string.translate_progress)) {
        if (isTtsReady && tts != null) {
          val targetLangCode = adapter.getItem(targetLangSelector.selectedItemPosition)?.code ?: "en"
          val ttsLocale = when (targetLangCode) {
            "zh" -> Locale.TRADITIONAL_CHINESE
            "en" -> Locale.US
            "ja" -> Locale.JAPAN
            "ko" -> Locale.KOREA
            "fr" -> Locale.FRANCE
            "de" -> Locale.GERMANY
            else -> Locale(targetLangCode)
          }
          val result = tts?.setLanguage(ttsLocale)
          if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(requireContext(), R.string.tts_not_supported, Toast.LENGTH_SHORT).show()
          } else {
            tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "TRANSLATION_TTS")
          }
        }
      }
    }

    // Copy Target Text Button
    copyTargetBtn.setOnClickListener {
      val textToCopy = targetTextView.text.toString()
      if (textToCopy.isNotEmpty() && textToCopy != getString(R.string.translate_progress)) {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Translated Text", textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(requireContext(), R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show()
      }
    }

    // Translate input text as it is typed
    srcTextView.addTextChangedListener(object : TextWatcher {
      override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
      override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
      override fun afterTextChanged(s: Editable) {
        setProgressText(targetTextView)
        viewModel.sourceText.postValue(s.toString())
      }
    })

    viewModel.translatedText.observe(viewLifecycleOwner) { resultOrError ->
      if (resultOrError.error != null) {
        srcTextView.error = resultOrError.error!!.localizedMessage
      } else {
        targetTextView.text = resultOrError.result
      }
    }

    // Update downloaded models & button sync states
    viewModel.availableModels.observe(viewLifecycleOwner) { translateRemoteModels ->
      val formattedModels = translateRemoteModels.map { TranslateViewModel.Language(it).displayName }
      val output = requireContext().getString(
        R.string.downloaded_models_label,
        if (formattedModels.isEmpty()) "無" else formattedModels.joinToString(", ")
      )
      downloadedModelsTextView.text = output

      val sourceLang = adapter.getItem(sourceLangSelector.selectedItemPosition)
      val targetLang = adapter.getItem(targetLangSelector.selectedItemPosition)
      if (sourceLang != null) {
        sourceSyncButton.isChecked = !viewModel.requiresModelDownload(sourceLang, translateRemoteModels)
      }
      if (targetLang != null) {
        targetSyncButton.isChecked = !viewModel.requiresModelDownload(targetLang, translateRemoteModels)
      }
    }
  }

  override fun onInit(status: Int) {
    if (status == TextToSpeech.SUCCESS) {
      isTtsReady = true
    }
  }

  override fun onDestroy() {
    tts?.stop()
    tts?.shutdown()
    super.onDestroy()
  }

  private fun setProgressText(tv: TextView) {
    tv.text = requireContext().getString(R.string.translate_progress)
  }

  companion object {
    fun newInstance(): TranslateFragment {
      return TranslateFragment()
    }
  }
}
