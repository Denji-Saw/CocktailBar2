package com.sakleaw2.cocktailbar

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.cocktailbar.toEntity
import com.sakleaw2.cocktailbar.DataBase.AppDatabase
import com.sakleaw2.cocktailbar.Model.Cocktail
import com.sakleaw2.cocktailbar.Network.CocktailNetwork
import com.sakleaw2.cocktailbar.databinding.ActivityDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var database: AppDatabase
    private var currentCocktail: Cocktail? = null
    private var isFavorite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = AppDatabase.getDatabase(this)
        getIntentData()
        setupClickListeners()
        checkIfFavorite()
    }

    private fun getIntentData() {
        currentCocktail = Cocktail(
            id = intent.getLongExtra("COCKTAIL_ID", 0L),
            name = intent.getStringExtra("COCKTAIL_NAME") ?: "Unknown",
            instructions = intent.getStringExtra("COCKTAIL_INSTRUCTIONS") ?: "No instructions",
            imageUrl = intent.getStringExtra("COCKTAIL_IMAGE_URL") ?: ""
        )

        displayCocktailData()
        loadImage()
    }

    private fun displayCocktailData() {
        currentCocktail?.let { cocktail ->
            binding.tvCocktailName.text = cocktail.name
            binding.tvInstructions.text = cocktail.instructions
        }
    }

    private fun loadImage() {
        currentCocktail?.let { cocktail ->
            lifecycleScope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    CocktailNetwork.downloadImage(cocktail.imageUrl)
                }
                bitmap?.let {
                    binding.ivCocktailImage.setImageBitmap(it)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnToggleFavorite.setOnClickListener {
            toggleFavorite()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun checkIfFavorite() {
        currentCocktail?.let { cocktail ->
            lifecycleScope.launch(Dispatchers.IO) {
                isFavorite = database.cocktailDao().isFavorite(cocktail.id)
                withContext(Dispatchers.Main) {
                    updateFavoriteButton()
                }
            }
        }
    }

    private fun toggleFavorite() {
        currentCocktail?.let { cocktail ->
            lifecycleScope.launch(Dispatchers.IO) {
                if (isFavorite) {
                    database.cocktailDao().deleteById(cocktail.id)
                    isFavorite = false
                } else {
                    database.cocktailDao().insert(cocktail.toEntity())
                    isFavorite = true
                }

                withContext(Dispatchers.Main) {
                    updateFavoriteButton()
                    showToast()
                }
            }
        }
    }

    private fun updateFavoriteButton() {
        if (isFavorite) {
            binding.btnToggleFavorite.text = "Удалить из избранного"
            binding.btnToggleFavorite.setIconResource(R.drawable.ic_heart)
            binding.btnToggleFavorite.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_light))
            binding.btnToggleFavorite.setTextColor(ContextCompat.getColor(this, R.color.primary_dark))
        } else {
            binding.btnToggleFavorite.text = "Добавить в избранное"
            binding.btnToggleFavorite.setIconResource(R.drawable.is_heart_yellow)
            binding.btnToggleFavorite.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_color))
            binding.btnToggleFavorite.setTextColor(ContextCompat.getColor(this, R.color.white))
        }
    }

    private fun showToast() {
        val message = if (isFavorite) "Добавлено в избранное!" else "Удалено из избранного"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}