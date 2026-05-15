package com.example.librarymanagementsystem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class AddBookActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_book)

        db = FirebaseFirestore.getInstance()

        val titleInput = findViewById<EditText>(R.id.bookTitleInput)
        val authorInput = findViewById<EditText>(R.id.bookAuthorInput)
        val genreInput = findViewById<EditText>(R.id.bookGenreInput)
        val yearInput = findViewById<EditText>(R.id.bookYearInput)
        val saveButton = findViewById<Button>(R.id.saveBookButton)

        saveButton.setOnClickListener {
            val title = titleInput.text.toString().trim()
            val author = authorInput.text.toString().trim()
            val genre = genreInput.text.toString().trim()
            val year = yearInput.text.toString().trim()

            if (title.isEmpty() || author.isEmpty() || genre.isEmpty() || year.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val book = hashMapOf(
                "title" to title,
                "author" to author,
                "genre" to genre,
                "year" to year
            )

            db.collection("books")
                .add(book)
                .addOnSuccessListener {
                    Toast.makeText(this, "Book Added Successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
