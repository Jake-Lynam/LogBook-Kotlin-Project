package com.example.logbook.network

data class OpenLibraryBook(
    val title: String?,
    val authors: List<OpenLibraryAuthor>?,
    val number_of_pages: Int?
)

data class OpenLibraryAuthor(
    val name: String
)