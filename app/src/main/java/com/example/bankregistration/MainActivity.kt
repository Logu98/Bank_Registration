package com.example.bankregistration

import android.content.Context
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.bankregistration.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * This is the main screen where users kick off their bank registration.
 * I'm using the MVVM pattern here to keep the code organized—Activity handles the UI, 
 * and the ViewModel handles all the heavy lifting for validation.
 */
class MainActivity : AppCompatActivity() {

    // ViewBinding is my best friend here; it keeps my view references safe and code clean 
    // without needing those old 'findViewById' calls.
    private lateinit var binding: ActivityMainBinding
    
    // I delegate the ViewModel creation to the 'viewModels()' extension. 
    // This is super helpful because it survives when the user rotates the screen!
    private val viewModel: RegistrationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // I'll inflate my layout and get everything ready to show
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setting up my UI components and starting to listen for changes
        setupUI()
        setupListeners()
        observeViewModel()
    }

    /**
     * I use this method for UI tweaks that are a bit too specific for plain XML.
     */
    private fun setupUI() {
        // I want "Learn more" in the disclaimer to stand out in the brand purple.
        val fullText = getString(R.string.disclaimer_text)
        val spannable = SpannableString(fullText)
        val learnMore = getString(R.string.learn_more)
        val startIndex = fullText.indexOf(learnMore)

        // If I find the text, I apply the color using a ForegroundColorSpan.
        if (startIndex != -1) {
            spannable.setSpan(
                ForegroundColorSpan(ContextCompat.getColor(this, R.color.primary_purple)),
                startIndex,
                startIndex + learnMore.length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        binding.disclaimerText.text = spannable

        // Explicitly hide error icons for all fields
        binding.panInputLayout.errorIconDrawable = null
        binding.dayInputLayout.errorIconDrawable = null
        binding.monthInputLayout.errorIconDrawable = null
        binding.yearInputLayout.errorIconDrawable = null
    }

    /**
     * Here I wire up all the inputs and buttons to talk to the ViewModel.
     */
    private fun setupListeners() {
        binding.apply { 
            // Every time the user types, I update the ViewModel. 
            // It will then check if the whole form is finally valid.
            panInput.doAfterTextChanged { 
                val text = it.toString()
                viewModel.onPanChanged(text)
                // Autofocus to Day when PAN is complete (10 chars)
                if (text.length == 10) dayInput.requestFocus()
            }

            panInput.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) viewModel.onPanTouched()
            }
            
            dayInput.doAfterTextChanged { 
                val text = it.toString()
                viewModel.onDayChanged(text)
                // Autofocus to Month when Day is complete (2 digits)
                if (text.length == 2) monthInput.requestFocus()
            }

            dayInput.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) viewModel.onDateTouched()
            }
            
            monthInput.doAfterTextChanged { 
                val text = it.toString()
                viewModel.onMonthChanged(text)
                // Autofocus to Year when Month is complete (2 digits)
                if (text.length == 2) yearInput.requestFocus()
            }

            monthInput.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) viewModel.onDateTouched()
            }
            
            yearInput.doAfterTextChanged { 
                val text = it.toString()
                viewModel.onYearChanged(text)
                // If Year is complete (4 digits), we hide the keyboard for a "completed" feel
                if (text.length == 4) {
                    yearInput.clearFocus()
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(yearInput.windowToken, 0)
                }
            }

            yearInput.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) viewModel.onDateTouched()
            }

            // Clicking 'NEXT' means success! I'll show a message.
            nextButton.setOnClickListener {
                Toast.makeText(this@MainActivity, getString(R.string.submission_success), Toast.LENGTH_SHORT).show()
            }

            // Simple 'Back' behavior for users without a PAN.
            noPanText.setOnClickListener {
                finish()
            }
        }
    }

    /**
     * This is the "reactive" heart of my Activity. I'm observing state changes
     * from the ViewModel and updating the UI automatically.
     */
    private fun observeViewModel() {
        // I use lifecycleScope so the coroutine gets canceled if the Activity is destroyed.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isFormValid.collect { isValid ->
                        // The "NEXT" button only wakes up once the user enters valid details.
                        binding.nextButton.isEnabled = isValid
                        binding.nextButton.backgroundTintList = ContextCompat.getColorStateList(
                            this@MainActivity,
                            if (isValid) R.color.primary_purple else R.color.disabled_purple
                        )
                    }
                }

                launch {
                    viewModel.hasPanError.collect { hasError ->
                        // Setting error to a single space " " shows the red outline without visible text.
                        binding.panInputLayout.error = if (hasError) " " else null
                        binding.panInputLayout.isErrorEnabled = hasError
                    }
                }

                launch {
                    viewModel.isDayError.collect { hasError ->
                        binding.dayInputLayout.error = if (hasError) " " else null
                        binding.dayInputLayout.isErrorEnabled = hasError
                    }
                }

                launch {
                    viewModel.isMonthError.collect { hasError ->
                        binding.monthInputLayout.error = if (hasError) " " else null
                        binding.monthInputLayout.isErrorEnabled = hasError
                    }
                }

                launch {
                    viewModel.isYearError.collect { hasError ->
                        binding.yearInputLayout.error = if (hasError) " " else null
                        binding.yearInputLayout.isErrorEnabled = hasError
                    }
                }
            }
        }
    }
}
