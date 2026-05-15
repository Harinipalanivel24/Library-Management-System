package com.example.librarymanagementsystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class DashboardActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        auth = FirebaseAuth.getInstance()

        val addBookButton      = findViewById<Button>(R.id.addBookButton)
        val viewBooksButton    = findViewById<Button>(R.id.viewBooksButton)
        val logoutButton       = findViewById<Button>(R.id.logoutButton)
        val searchBookButton   = findViewById<Button>(R.id.searchBookButton)
        val borrowBookButton   = findViewById<Button>(R.id.borrowBookButton)
        val readingProgButton  = findViewById<Button>(R.id.readingProgressButton)

        addBookButton.setOnClickListener {
            startActivity(Intent(this, AddBookActivity::class.java))
        }

        viewBooksButton.setOnClickListener {
            startActivity(Intent(this, BookListActivity::class.java))
        }

        searchBookButton.setOnClickListener {
            startActivity(Intent(this, BookSearchActivity::class.java))
        }

        borrowBookButton.setOnClickListener {
            startActivity(Intent(this, BorrowActivity::class.java))
        }

        readingProgButton.setOnClickListener {
            startActivity(Intent(this, ReadingProgressActivity::class.java))
        }

        logoutButton.setOnClickListener {
            auth.signOut()
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
