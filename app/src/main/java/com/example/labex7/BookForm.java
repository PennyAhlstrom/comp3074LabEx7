package com.example.labex7;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BookForm extends AppCompatActivity {

    private EditText titleInput, authorInput, genreInput, yearInput;
    private Button saveButton;
    private DBHelper dbHelper;
    private long bookId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_form);

        titleInput = findViewById(R.id.editTitle);
        authorInput = findViewById(R.id.editAuthor);
        genreInput = findViewById(R.id.editGenre);
        yearInput = findViewById(R.id.editYear);
        saveButton = findViewById(R.id.saveButton);

        dbHelper = new DBHelper(this);

        if (getIntent().hasExtra("BOOK_ID")) {
            bookId = getIntent().getLongExtra("BOOK_ID", -1);
            loadBookDetails(bookId);
        }

        saveButton.setOnClickListener(v -> saveBook());
    }

    private void loadBookDetails(long id) {
        Book book = dbHelper.getBookById(id);
        if (book != null) {
            titleInput.setText(book.getTitle());
            authorInput.setText(book.getAuthor());
            genreInput.setText(book.getGenre());
            yearInput.setText(String.valueOf(book.getYear()));
        }
    }

    private void saveBook() {
        String title = titleInput.getText().toString().trim();
        String author = authorInput.getText().toString().trim();
        String genre = genreInput.getText().toString().trim();
        String yearText = yearInput.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty()) {
            Toast.makeText(this, "Title and Author are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        int year = 0;
        if (!yearText.isEmpty()) {
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Year must be a number", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        if (bookId == -1) {
            dbHelper.addBook(title, author, genre, year);
            Toast.makeText(this, "Book added!", Toast.LENGTH_SHORT).show();
        } else {
            dbHelper.updateBook(bookId, title, author, genre, year);
            Toast.makeText(this, "Book updated!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
