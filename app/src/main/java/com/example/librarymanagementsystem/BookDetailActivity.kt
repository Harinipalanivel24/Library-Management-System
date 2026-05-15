package com.example.librarymanagementsystem

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class BookDetailActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var titleText: TextView
    private lateinit var authorText: TextView
    private lateinit var genreText: TextView
    private lateinit var descriptionText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_detail)

        db = FirebaseFirestore.getInstance()

        titleText = findViewById(R.id.bookDetailTitle)
        authorText = findViewById(R.id.bookDetailAuthor)
        genreText = findViewById(R.id.bookDetailGenre)
        descriptionText = findViewById(R.id.bookDetailDescription)

        val bookId = intent.getStringExtra("bookId")
        if (bookId != null) {
            loadBookDetails(bookId)
        } else {
            Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadBookDetails(bookId: String) {
        db.collection("books").document(bookId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc != null && doc.exists()) {
                    // ✅ Fix: explicitly specify type parameter
                    val title = doc.getString("title") ?: "Unknown Title"
                    val author = doc.getString("author") ?: "Unknown Author"
                    val genre = doc.getString("genre") ?: "Unknown Genre"
                    val description = doc.getString("description") ?: "No description available"

                    titleText.text = title
                    authorText.text = "Author: $author"
                    genreText.text = "Genre: $genre"
                    descriptionText.text = description

                } else {
                    Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}
