package com.example.librarymanagementsystem

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val genre: String = "",
    val description: String = "",
    val isAvailable: Boolean = true,
    val coverUrl: String = ""
)
