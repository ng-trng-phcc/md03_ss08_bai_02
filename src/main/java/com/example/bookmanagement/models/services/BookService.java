package com.example.bookmanagement.models.services;

import com.example.bookmanagement.models.dto.BookCreateDTO;
import com.example.bookmanagement.models.dto.BookUpdateStockDTO;
import com.example.bookmanagement.models.entities.Book;
import com.example.bookmanagement.exceptions.ResourceNotFoundException;
import com.example.bookmanagement.models.repositories.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public Book createBook(BookCreateDTO dto) {
        MultipartFile file = dto.getCoverImage();
        String coverUrl = null;

        if (file != null && !file.isEmpty()) {
            try {
                String uploadDir = System.getProperty("user.dir") + "/src/main/resources/uploads";
                Path uploadPath = Paths.get(uploadDir);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String storedFilename = UUID.randomUUID() + extension;

                Path filePath = uploadPath.resolve(storedFilename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

                coverUrl = "uploads/" + storedFilename;
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload cover image", e);
            }
        }

        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setStock(dto.getStock());
        book.setCoverUrl(coverUrl);

        return bookRepository.save(book);
    }

    public Book updateStock(Long id, BookUpdateStockDTO dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        book.setStock(dto.getStock());
        return bookRepository.save(book);
    }
}
