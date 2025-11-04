package com.example.labex7;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView bookListView;
    private Button btnAddBook;
    private DBHelper dbHelper;
    private ArrayAdapter<String> adapter;
    private List<Book> bookList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        bookListView = findViewById(R.id.bookListView);
        btnAddBook = findViewById(R.id.btnAddBook);

        btnAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BookForm.class);
            startActivity(intent);
        });

        bookListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Book selectedBook = bookList.get(position);
                showOptionsDialog(selectedBook);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBooks();
    }

    private void loadBooks() {
        bookList = dbHelper.getAllBooks();

        if (bookList.isEmpty()) {
            Toast.makeText(this, "No books found. Add some!", Toast.LENGTH_SHORT).show();
        }

        String[] displayData = new String[bookList.size()];
        for (int i = 0; i < bookList.size(); i++) {
            Book b = bookList.get(i);
            displayData[i] = b.getTitle() + " — " + b.getAuthor() + "\n" +
                    "Genre: " + b.getGenre() + " | Year: " + b.getYear();
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayData);
        bookListView.setAdapter(adapter);
    }


    private void showOptionsDialog(Book book) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(book.getTitle())
                .setItems(new CharSequence[]{"Edit", "Delete"}, (dialog, which) -> {
                    if (which == 0) {
                        // Edit
                        Intent intent = new Intent(MainActivity.this, BookForm.class);
                        intent.putExtra("BOOK_ID", book.getId());
                        startActivity(intent);

                    } else if (which == 1) {
                        // Delete with confirmation
                        showDeleteConfirmationDialog(book);
                    }
                });
        builder.show();
    }

    private void showDeleteConfirmationDialog(Book book) {
        AlertDialog.Builder confirmDialog = new AlertDialog.Builder(this);
        confirmDialog.setTitle("Delete Book")
                .setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBook(book.getId());
                    Toast.makeText(MainActivity.this, "Book deleted", Toast.LENGTH_SHORT).show();
                    loadBooks();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

}
